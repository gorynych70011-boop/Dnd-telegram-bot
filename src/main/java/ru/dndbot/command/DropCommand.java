package ru.dndbot.command;

import ru.dndbot.core.Player;
import ru.dndbot.core.PlayerRepository;

public class DropCommand implements Command {
    private final PlayerRepository players;

    public DropCommand(PlayerRepository players) {
        this.players = players;
    }

    @Override
    public String name() { return "drop"; }

    @Override
    public String shortDescription() { return "выбросить предмет"; }

    @Override
    public String usage() {
        return "Выбросить предмет из инвентаря\n" +
                "/drop <название предмета>\n\n" +
                "Пример: /drop Странный камень";
    }

    @Override
    public String execute(String args, long telegramId) {
        if (args == null || args.isBlank()) {
            return usage();
        }
        Player player = players.find(telegramId).orElse(null);
        if (player == null || player.character == null) {
            return "Сначала создайте персонажа: /character";
        }
        String itemName = args.trim();
        if (player.inventory.removeItem(itemName)) {
            players.save(player);
            return "Вы выбросили '" + itemName + "' из инвентаря.";
        }
        return "У вас нет предмета с названием '" + itemName + "' в инвентаре.";
    }
}
