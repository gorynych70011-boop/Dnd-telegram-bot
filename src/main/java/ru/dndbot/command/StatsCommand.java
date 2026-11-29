package ru.dndbot.command;

import ru.dndbot.core.Player;
import ru.dndbot.core.PlayerRepository;

public class StatsCommand implements Command {
    private final PlayerRepository players;

    public StatsCommand(PlayerRepository players) {
        this.players = players;
    }

    @Override
    public String name() { return "stats"; }

    @Override
    public String shortDescription() { return "просмотр характеристик персонажа"; }

    @Override
    public String usage() { return "/stats — показать характеристики вашего персонажа"; }

    @Override
    public String execute(String args, long telegramId) {
        Player player = players.find(telegramId).orElse(null);
        if (player == null || player.character == null) {
            return "Сначала создайте персонажа: /character";
        }
        var c = player.character;
        return "Характеристики персонажа " + c + ":\n" +
                "STR: " + c.getStrength() + "\n" +
                "DEX: " + c.getDexterity() + "\n" +
                "CON: " + c.getConstitution() + "\n" +
                "INT: " + c.getIntelligence() + "\n" +
                "WIS: " + c.getWisdom() + "\n" +
                "CHA: " + c.getCharisma();
    }
}
