package ru.dndbot.command;

import ru.dndbot.core.Player;
import ru.dndbot.core.PlayerRepository;

public class LevelCommand implements Command {
    private final PlayerRepository players;

    public LevelCommand(PlayerRepository players) {
        this.players = players;
    }

    @Override
    public String name() { return "level"; }

    @Override
    public String shortDescription() { return "ваш текущий уровень"; }

    @Override
    public String usage() { return "/level — показать ваш текущий уровень и опыт"; }

    @Override
    public String execute(String args, long telegramId) {
        Player player = players.find(telegramId).orElse(null);
        if (player == null || player.character == null) {
            return "Сначала создайте персонажа: /character";
        }
        return "Статистика игрока:\n\n" +
                "Имя: " + player.character.getName() + "\n" +
                "Уровень: " + player.level + "\n" +
                "Опыт: " + player.xp + " / " + Player.XP_PER_LEVEL + " XP\n\n" +
                "Чтобы получить новый уровень, побеждайте в боях: /battle";
    }
}
