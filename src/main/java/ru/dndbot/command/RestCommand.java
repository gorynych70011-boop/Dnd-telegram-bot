package ru.dndbot.command;

import ru.dndbot.core.Fight;
import ru.dndbot.core.Player;
import ru.dndbot.core.PlayerRepository;

public class RestCommand implements Command {
    private final PlayerRepository players;
    private final Fight fight;

    public RestCommand(PlayerRepository players, Fight fight) {
        this.players = players;
        this.fight = fight;
    }

    @Override
    public String name() { return "rest"; }

    @Override
    public String shortDescription() { return "отдых: восстановить здоровье"; }

    @Override
    public String usage() { return "/rest — полностью восстановить HP (нельзя во время боя)"; }

    @Override
    public String execute(String args, long telegramId) {
        if (fight.inBattle(telegramId)) {
            return "Во время боя отдыхать нельзя. Победите или сбегите: /battle escape";
        }
        Player player = players.find(telegramId).orElse(null);
        if (player == null || player.character == null) {
            return "Сначала создайте персонажа: /character";
        }
        player.character.restoreHp();
        players.save(player);
        return "Вы отдохнули. HP: " + player.character.getHp() + "/" + player.character.getMaxHp();
    }
}
