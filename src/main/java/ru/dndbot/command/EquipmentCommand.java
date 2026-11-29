package ru.dndbot.command;

import ru.dndbot.core.Equipment;
import ru.dndbot.core.EquipmentSlot;
import ru.dndbot.core.Item;
import ru.dndbot.core.Player;
import ru.dndbot.core.PlayerRepository;

import java.util.Map;

public class EquipmentCommand implements Command {
    private final PlayerRepository players;

    public EquipmentCommand(PlayerRepository players) {
        this.players = players;
    }

    static String slotName(EquipmentSlot slot) {
        return switch (slot) {
            case MAIN_HAND -> "Оружие";
            case ARMOR -> "Броня";
            case HELMET -> "Шлем";
            case NULL -> "Прочее";
        };
    }

    @Override
    public String name() { return "equipment"; }

    @Override
    public String shortDescription() { return "просмотр и снятие экипировки"; }

    @Override
    public String usage() {
        return "Просмотр надетых вещей\n" +
                "/equipment — показать, что надето\n" +
                "/equipment unequip <название> — снять предмет и положить в инвентарь\n\n" +
                "Пример: /equipment unequip Ржавый кинжал";
    }

    @Override
    public String execute(String args, long telegramId) {
        Player player = players.find(telegramId).orElse(null);
        if (player == null || player.character == null) {
            return "Сначала создайте персонажа: /character";
        }
        Equipment equipment = player.character.getEquipment();
        String arg = args == null ? "" : args.trim();

        if (arg.toLowerCase().startsWith("unequip")) {
            String itemName = arg.substring(7).trim();
            if (itemName.isEmpty()) {
                return "Укажите название предмета, который хотите снять.\nПример: /equipment unequip Ржавый кинжал";
            }
            EquipmentSlot slot = null;
            Item item = null;
            for (Map.Entry<EquipmentSlot, Item> entry : equipment.getAllEquipped().entrySet()) {
                if (entry.getValue().getName().equalsIgnoreCase(itemName)) {
                    slot = entry.getKey();
                    item = entry.getValue();
                    break;
                }
            }
            if (item == null) {
                return "Вы не носите предмет с названием '" + itemName + "'.";
            }
            equipment.unequip(slot);
            player.inventory.addItem(item);
            players.save(player);
            return "Вы сняли " + item.getName() + " и положили его в инвентарь.";
        }

        Map<EquipmentSlot, Item> worn = equipment.getAllEquipped();
        if (worn.isEmpty()) {
            return "У вас ничего не надето. Загляните в /inventory и используйте /equip <название>.";
        }
        StringBuilder sb = new StringBuilder("Текущая экипировка:\n\n");
        for (Map.Entry<EquipmentSlot, Item> entry : worn.entrySet()) {
            sb.append(slotName(entry.getKey())).append(": ").append(entry.getValue()).append("\n");
        }
        return sb.toString();
    }
}
