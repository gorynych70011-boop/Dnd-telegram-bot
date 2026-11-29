package ru.dndbot.command;

import ru.dndbot.core.Player;
import ru.dndbot.core.PlayerRepository;

public class StatusCommand implements Command {
    private final PlayerRepository players;

    public StatusCommand(PlayerRepository players) {
        this.players = players;
    }

    @Override
    public String name() { return "status"; }

    @Override
    public String shortDescription() { return "текущий прогресс кампании"; }

    @Override
    public String usage() { return "/status — показать состояние прохождения кампании"; }

    @Override
    public String execute(String args, long telegramId) {
        Player player = players.find(telegramId).orElse(null);
        if (player == null || player.character == null) {
            return "Сначала создайте персонажа: /character";
        }
        if (player.progress == null) {
            return "Кампания ещё не начата. Используйте /play";
        }
        return "Прогресс кампании:\n" +
                "Кампания: " + player.progress.getCampaignId() + "\n" +
                "Текущая сцена: " + player.progress.getSceneId() + "\n" +
                "Полученные флаги: " + (player.progress.getFlags().isEmpty() ? "нет" : String.join(", ", player.progress.getFlags()));
    }
}
