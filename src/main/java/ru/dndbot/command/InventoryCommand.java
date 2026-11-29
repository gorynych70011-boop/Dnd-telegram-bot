package ru.dndbot.command;

import ru.dndbot.core.EquipmentSlot;
import ru.dndbot.core.Item;
import ru.dndbot.core.Player;
import ru.dndbot.core.PlayerRepository;

import java.util.Map;

public class InventoryCommand implements Command {
    private final PlayerRepository players;

    public InventoryCommand(PlayerRepository players) {
        this.players = players;
    }

    @Override
    public String name() { return "inventory"; }

    @Override
    public String shortDescription() { return "ваш инвентарь"; }

    @Override
    public String usage() { return "/inventory — показать надетые вещи и все предметы в инвентаре"; }

    @Override
    public String execute(String args, long telegramId) {
        Player player = players.find(telegramId).orElse(null);
        if (player == null || player.character == null) {
            return "Сначала создайте персонажа: /character";
        }
        Map<EquipmentSlot, Item> worn = player.character.getEquipment().getAllEquipped();
        if (player.inventory.isEmpty() && worn.isEmpty()) {
            return "Ваш инвентарь пуст. Сразитесь с кем-нибудь, чтобы получить добычу: /battle Goblin";
        }

        StringBuilder sb = new StringBuilder("Экипировка:\n");
        if (worn.isEmpty()) {
            sb.append("• (пусто)\n");
        } else {
            for (Map.Entry<EquipmentSlot, Item> entry : worn.entrySet()) {
                sb.append(EquipmentCommand.slotName(entry.getKey())).append(": ")
                        .append(entry.getValue()).append("\n");
            }
        }
        sb.append("\nИнвентарь:\n");
        if (player.inventory.isEmpty()) {
            sb.append("• (пусто)\n");
        }
        for (Item item : player.inventory.getItems()) {
            sb.append("• ").append(item).append("\n");
        }
        return sb.toString();
    }
}
