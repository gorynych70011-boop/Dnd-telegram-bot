package ru.dndbot.game;

import ru.dndbot.core.BattleListener;
import ru.dndbot.core.BattleOutcome;
import ru.dndbot.core.Enemy;
import ru.dndbot.core.EnemyFactory;
import ru.dndbot.core.Fight;
import ru.dndbot.core.Player;
import ru.dndbot.core.PlayerRepository;

import java.util.List;
import java.util.Optional;

public class GameEngine implements BattleListener {
    private final Campaign campaign;
    private final PlayerRepository players;
    private final Dice dice;
    private final Fight fight;   // null — бои в сценах отключены

    public GameEngine(Campaign campaign, PlayerRepository players, Dice dice) {
        this(campaign, players, dice, null);
    }

    public GameEngine(Campaign campaign, PlayerRepository players, Dice dice, Fight fight) {
        this.campaign = campaign;
        this.players = players;
        this.dice = dice;
        this.fight = fight;
        if (fight != null) {
            fight.setListener(this);
        }
    }

    public String play(long userId) {
        Optional<Player> found = playerWithCharacter(userId);
        if (found.isEmpty()) {
            return "Сначала создайте персонажа: /character";
        }
        Player player = found.get();
        if (player.progress == null || !campaign.getId().equals(player.progress.getCampaignId())) {
            return startNew(player);
        }
        String pending = pendingFightReply(player);
        if (pending != null) {
            return pending;
        }
        return render(campaign.scene(player.progress.getSceneId()), player.progress);
    }


    public String restart(long userId) {
        if (fight != null) {
            fight.abort(userId);
        }
        return playerWithCharacter(userId)
                .map(this::startNew)
                .orElse("Сначала создайте персонажа: /character");
    }

    public String choose(long userId, int number) {
        Optional<Player> found = playerWithCharacter(userId);
        if (found.isEmpty()) {
            return "Сначала создайте персонажа: /character";
        }
        Player player = found.get();
        Progress progress = player.progress;
        if (progress == null || !campaign.getId().equals(progress.getCampaignId())) {
            return "Игра ещё не начата. Наберите /play";
        }

        String pending = pendingFightReply(player);
        if (pending != null) {
            return pending;
        }

        Scene scene = campaign.scene(progress.getSceneId());
        List<Choice> options = scene.availableChoices(progress.getFlags());
        if (scene.isEnding()) {
            return "Кампания пройдена. Начать заново: /restart";
        }
        if (number < 1 || number > options.size()) {
            return "Нет варианта " + number + ".\n\n" + render(scene, progress);
        }

        Choice choice = options.get(number - 1);
        if (choice.getFight() != null) {
            return startFight(player, choice);
        }
        progress.addFlags(choice.getSetFlags());

        StringBuilder out = new StringBuilder();
        String nextId;
        SkillCheck check = choice.getCheck();
        if (check == null) {
            nextId = choice.getNext();
        } else {
            int score = check.getStat().scoreOf(player.character);
            CheckResult result = new CheckResult(
                    check.getStat(), dice.d20(), CheckResult.modifierOf(score), check.getDifficulty());
            out.append(result.describe()).append("\n\n");
            nextId = result.success() ? check.getSuccess() : check.getFailure();
        }

        Scene next = campaign.scene(nextId);
        progress.moveTo(nextId);
        progress.addFlags(next.getSetFlags());
        players.save(player);

        return out.append(render(next, progress)).toString();
    }

    private String startFight(Player player, Choice choice) {
        if (fight == null) {
            return "Боёв в этой кампании пока нет.";
        }
        if (!player.character.isAlive()) {
            return "Ваш персонаж мёртв. Сначала восстановите здоровье: /rest";
        }
        player.progress.addFlags(choice.getSetFlags());
        player.progress.setPendingFight(choice.getFight());
        players.save(player);
        return fight.start(choice.getFight().getEnemy(), player.telegramId, true);
    }

    private String pendingFightReply(Player player) {
        Encounter pending = player.progress.getPendingFight();
        if (pending == null || fight == null) {
            return null;
        }
        if (fight.inBattle(player.telegramId)) {
            return "Идёт бой!\n" + Fight.CONTINUE_HINT;
        }
        return "Бой не закончен — продолжаем.\n\n"
                + fight.start(pending.getEnemy(), player.telegramId, true);
    }

    @Override
    public String onFinished(long userId, BattleOutcome outcome) {
        Player player = playerWithCharacter(userId).orElse(null);
        if (player == null || player.progress == null || player.progress.getPendingFight() == null) {
            return "";
        }
        Progress progress = player.progress;
        Encounter encounter = progress.getPendingFight();
        progress.setPendingFight(null);

        String nextId = switch (outcome) {
            case WIN -> encounter.getWin();
            case LOSE -> encounter.getLose();
            case ESCAPE -> encounter.getEscape() != null ? encounter.getEscape() : progress.getSceneId();
        };
        Scene next = campaign.scene(nextId);
        if (!nextId.equals(progress.getSceneId())) {
            progress.moveTo(nextId);
            progress.addFlags(next.getSetFlags());
        }
        players.save(player);
        return "\n\n———\n\n" + render(next, progress);
    }

    private String startNew(Player player) {
        Progress progress = new Progress(campaign.getId(), campaign.getStart());
        Scene start = campaign.scene(campaign.getStart());
        progress.addFlags(start.getSetFlags());
        player.progress = progress;
        players.save(player);
        return "«" + campaign.getTitle() + "»\n\n" + render(start, progress);
    }

    String render(Scene scene, Progress progress) {
        StringBuilder sb = new StringBuilder(scene.getText());
        if (scene.isEnding()) {
            return sb.append("\n\nКонец кампании. Начать заново: /restart").toString();
        }
        List<Choice> options = scene.availableChoices(progress.getFlags());
        sb.append("\n");
        for (int i = 0; i < options.size(); i++) {
            Choice c = options.get(i);
            sb.append('\n').append(i + 1).append(". ").append(c.getText());
            if (c.getCheck() != null) {
                sb.append(" [").append(c.getCheck().getStat().title())
                  .append(", сложность ").append(c.getCheck().getDifficulty()).append(']');
            }
            if (c.getFight() != null) {
                sb.append(" [бой: ").append(enemyTitle(c.getFight().getEnemy())).append(']');
            }
        }
        return sb.append("\n\nВаш выбор: /go <номер>").toString();
    }

    private static String enemyTitle(String enemyId) {
        Enemy enemy = EnemyFactory.createEnemy(enemyId);
        return enemy != null ? enemy.getName() : enemyId;
    }

    private Optional<Player> playerWithCharacter(long userId) {
        return players.find(userId).filter(p -> p.character != null);
    }
}
