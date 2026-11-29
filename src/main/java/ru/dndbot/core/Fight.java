package ru.dndbot.core;

import ru.dndbot.game.Dice;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Управляет боями игроков. Не знает про Telegram: на вход получает id игрока,
 * на выход отдаёт текст. Героя каждый раз читает из репозитория и сохраняет
 * обратно после действия, так что здоровье, добыча и опыт не теряются.
 */
public class Fight {
    public static final int XP_REWARD = 50;

    private static final String NO_CHARACTER = "Сначала создайте персонажа: /character";
    public static final String CONTINUE_HINT =
            "/battle attack — ударить, /battle escape — сбежать, /action — использовать предмет.";

    private final PlayerRepository players;
    private final Dice dice;
    private final Map<Long, Battle> active = new ConcurrentHashMap<>();
    private BattleListener listener;

    public Fight(PlayerRepository players, Dice dice) {
        this.players = players;
        this.dice = dice;
    }

    /** Кого уведомлять об окончании сюжетных боёв (см. start с story = true). */
    public void setListener(BattleListener listener) {
        this.listener = listener;
    }

    public boolean inBattle(long userId) {
        return active.containsKey(userId);
    }

    public String start(String enemyName, long userId) {
        return start(enemyName, userId, false);
    }

    /** story = true — бой начала кампания: по его окончании слушатель переведёт игрока в нужную сцену. */
    public String start(String enemyName, long userId, boolean story) {
        Player player = load(userId);
        if (player == null) {
            return NO_CHARACTER;
        }
        if (inBattle(userId)) {
            return "Вы уже в бою! " + CONTINUE_HINT;
        }
        if (!player.character.isAlive()) {
            return "Ваш персонаж мёртв. Сначала восстановите здоровье: /rest";
        }
        Enemy enemy = EnemyFactory.createEnemy(enemyName);
        if (enemy == null) {
            return "Противник '" + enemyName + "' не найден!\n\n" + EnemyFactory.getAvailableEnemiesText();
        }

        Battle battle = new Battle(enemy, dice, story);
        active.put(userId, battle);

        Character c = player.character;
        StringBuilder out = new StringBuilder("Начинается бой!\n\n");
        out.append("Ваш персонаж: ").append(c).append("\n");
        out.append("HP: ").append(c.getHp()).append("/").append(c.getMaxHp())
                .append(" | AC: ").append(c.getArmor())
                .append(" | STR: ").append(c.getStrength())
                .append(" | DEX: ").append(c.getDexterity()).append("\n\n");
        out.append("Противник: ").append(enemy.getName()).append("\n");
        out.append("HP: ").append(enemy.getHp()).append(" | AC: ").append(enemy.getArmor())
                .append(" | STR: ").append(enemy.getStrength()).append("\n\n");
        out.append(battle.doRound(c));
        return out.append(afterRound(userId, player, battle)).toString();
    }

    public String attack(long userId) {
        Battle battle = active.get(userId);
        if (battle == null) {
            return "Вы сейчас не в бою. Чтобы начать бой, напишите /battle <имя противника>";
        }
        Player player = load(userId);
        if (player == null) {
            active.remove(userId);
            return NO_CHARACTER;
        }
        String log = battle.doRound(player.character);
        return log + afterRound(userId, player, battle);
    }

    public String escape(long userId) {
        Battle battle = active.remove(userId);
        if (battle == null) {
            return "Вы сейчас не в бою.";
        }
        return "Вы сбежали из боя!" + notifyFinished(battle, userId, BattleOutcome.ESCAPE);
    }

    /** Молча прекращает бой (например, при /restart кампании), ничего не сообщая слушателю. */
    public void abort(long userId) {
        active.remove(userId);
    }

    /** Список предметов, которые можно применить прямо в бою. */
    public String actionMenu(long userId) {
        if (!inBattle(userId)) {
            return "Вы не в бою! Действия доступны только во время сражения.";
        }
        Player player = load(userId);
        if (player == null) {
            return NO_CHARACTER;
        }
        StringBuilder menu = new StringBuilder("Доступные действия:\n");
        boolean any = false;
        for (Item item : player.inventory.getItems()) {
            if (isBattleConsumable(item)) {
                menu.append("• /action use ").append(item.getName()).append("\n");
                any = true;
            }
        }
        if (!any) {
            menu.append("• нет предметов, которые можно использовать в бою\n");
        }
        menu.append("\n/battle attack — ударить\n/battle escape — сбежать");
        return menu.toString();
    }

    /** Применяет предмет; пока герой возится с ним, противник бьёт в ответ. */
    public String useItem(String itemName, long userId) {
        Battle battle = active.get(userId);
        if (battle == null) {
            return "Вы не в бою! Действия доступны только во время сражения.";
        }
        Player player = load(userId);
        if (player == null) {
            active.remove(userId);
            return NO_CHARACTER;
        }

        Item item = null;
        for (Item candidate : player.inventory.getItems()) {
            if (!candidate.isEquippable() && candidate.getName().equalsIgnoreCase(itemName)) {
                item = candidate;
                break;
            }
        }
        if (item == null) {
            return "У вас нет используемого предмета '" + itemName + "' в инвентаре.";
        }
        if (!isBattleConsumable(item)) {
            return "Этот предмет нельзя использовать в бою!";
        }

        Character c = player.character;
        StringBuilder out = new StringBuilder("Вы использовали ").append(item.getName()).append("!\n");
        if (item.getBonusHp() > 0) {
            int before = c.getHp();
            c.heal(item.getBonusHp());
            out.append("Восстановлено ").append(c.getHp() - before).append(" HP.\n");
        }
        if (item.getBonusStr() > 0) {
            battle.addStrengthBuff(item.getBonusStr());
            out.append("Сила увеличена на ").append(item.getBonusStr()).append(" до конца боя.\n");
        }
        if (item.getBonusDex() > 0) {
            battle.addDexterityBuff(item.getBonusDex());
            out.append("Ловкость увеличена на ").append(item.getBonusDex()).append(" до конца боя.\n");
        }
        player.inventory.removeItem(item.getName());

        out.append("\nПока вы возились с предметом, враг не спал:\n");
        out.append(battle.enemyTurn(c));
        return out.append(afterRound(userId, player, battle)).toString();
    }

    private static boolean isBattleConsumable(Item item) {
        return !item.isEquippable() && item.isUsableInBattle();
    }

    private Player load(long userId) {
        Optional<Player> found = players.find(userId);
        return found.isPresent() && found.get().character != null ? found.get() : null;
    }

    /** Сохраняет героя и либо завершает бой, либо подсказывает, что делать дальше. */
    private String afterRound(long userId, Player player, Battle battle) {
        if (!battle.isOver(player.character)) {
            players.save(player);
            return "\n" + CONTINUE_HINT;
        }
        active.remove(userId);
        boolean won = !battle.getEnemy().isAlive();
        String reward = won ? reward(player, battle.getEnemy()) : "";
        players.save(player);
        String end = "\nБой окончен.";
        if (!player.character.isAlive()) {
            end += " Восстановить здоровье: /rest";
        }
        // героя уже сохранили, поэтому слушатель может спокойно читать и менять игрока
        return reward + end + notifyFinished(battle, userId, won ? BattleOutcome.WIN : BattleOutcome.LOSE);
    }

    private String notifyFinished(Battle battle, long userId, BattleOutcome outcome) {
        if (listener == null || !battle.isStory()) {
            return "";
        }
        return listener.onFinished(userId, outcome);
    }

    private String reward(Player player, Enemy enemy) {
        StringBuilder result = new StringBuilder();
        Item loot = enemy.rollLoot(dice);
        if (loot != null) {
            player.inventory.addItem(loot);
            result.append("\nДобыча: ").append(loot).append("\n");
        } else {
            result.append("\nС этого противника ничего не выпало.\n");
        }

        player.xp += XP_REWARD;
        result.append("Вы получили ").append(XP_REWARD).append(" опыта.\n");
        while (player.xp >= Player.XP_PER_LEVEL) {
            player.level++;
            player.xp -= Player.XP_PER_LEVEL;
            result.append("ПОВЫШЕНИЕ УРОВНЯ! Теперь ваш уровень: ").append(player.level).append("!\n");
        }
        return result.toString();
    }
}
