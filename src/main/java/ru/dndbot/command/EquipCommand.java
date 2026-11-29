package ru.dndbot.command;

import ru.dndbot.core.Equipment;
import ru.dndbot.core.EquipmentSlot;
import ru.dndbot.core.Item;
import ru.dndbot.core.Player;
import ru.dndbot.core.PlayerRepository;

public class EquipCommand implements Command {
    private final PlayerRepository players;

    public EquipCommand(PlayerRepository players) {
        this.players = players;
    }

    @Override
    public String name() { return "equip"; }

    @Override
    public String shortDescription() { return "надеть предмет"; }

    @Override
    public String usage() {
        return "Надеть броню или оружие\n" +
                "/equip <название предмета>\n\n" +
                "Пример: /equip Ржавый кинжал";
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
        Item toEquip = null;
        for (Item item : player.inventory.getItems()) {
            if (item.getName().equalsIgnoreCase(itemName)) {
                toEquip = item;
                break;
            }
        }
        if (toEquip == null) {
            return "У вас нет предмета '" + itemName + "' в инвентаре.";
        }
        if (!toEquip.isEquippable()) {
            return "Этот предмет нельзя надеть (это не броня и не оружие).";
        }

        Equipment equipment = player.character.getEquipment();
        EquipmentSlot slot = toEquip.getSlot();
        Item replaced = equipment.getAllEquipped().get(slot);
        if (replaced != null) {
            equipment.unequip(slot);
            player.inventory.addItem(replaced);
        }
        player.inventory.removeItem(toEquip.getName());
        equipment.equip(toEquip);
        players.save(player);

        StringBuilder result = new StringBuilder("Вы экипировали " + toEquip.getName() + "!\n\n");
        if (replaced != null) {
            result.append("Предмет ").append(replaced.getName()).append(" снят и возвращён в инвентарь.\n\n");
        }
        result.append("Ваш AC (защита): ").append(player.character.getArmor());
        result.append("\nУрон: ").append(player.character.minDamage())
                .append("–").append(player.character.maxDamage());
        return result.toString();
    }
}
