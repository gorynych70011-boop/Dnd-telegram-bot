package ru.dndbot.command;

import ru.dndbot.core.Character;
import ru.dndbot.core.Player;
import ru.dndbot.core.PlayerRepository;

public class ProfileCommand implements Command {
    private final PlayerRepository players;

    public ProfileCommand(PlayerRepository players) {
        this.players = players;
    }

    @Override
    public String name() { return "profile"; }

    @Override
    public String shortDescription() { return "информация о персонаже"; }

    @Override
    public String usage() { return "/profile — показать все характеристики"; }

    @Override
    public String execute(String args, long telegramId) {
        Player player = players.find(telegramId).orElse(null);
        if (player == null || player.character == null) {
            return "Сначала создайте персонажа: /character";
        }
        Character c = player.character;
        return "Профиль персонажа\n\n" +
                "Имя: " + c + "\n" +
                "Раса: " + c.getRace() + " | Класс: " + c.getCharacterClass() + "\n" +
                "Роль: " + c.getRole() + "\n" +
                "Уровень: " + player.level + " (" + player.xp + "/" + Player.XP_PER_LEVEL + " XP)\n\n" +
                "Характеристики (с учётом экипировки):\n" +
                "HP: " + c.getHp() + "/" + c.getMaxHp() + "\n" +
                "AC (броня): " + c.getArmor() + "\n" +
                "Сила (STR): " + c.getStrength() + "\n" +
                "Ловкость (DEX): " + c.getDexterity() + "\n" +
                "Телосложение (CON): " + c.getConstitution() + "\n" +
                "Интеллект (INT): " + c.getIntelligence() + "\n" +
                "Мудрость (WIS): " + c.getWisdom() + "\n" +
                "Харизма (CHA): " + c.getCharisma();
    }
}
