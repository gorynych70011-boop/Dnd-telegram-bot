package ru.dndbot.game;

import ru.dndbot.core.Character;

public enum Stat {
    STR("Сила"),
    DEX("Ловкость"),
    CON("Телосложение"),
    INT("Интеллект"),
    WIS("Мудрость"),
    CHA("Харизма");

    private final String title;

    Stat(String title) {
        this.title = title;
    }

    public String title() {
        return title;
    }

    public int scoreOf(Character c) {
        return switch (this) {
            case STR -> c.getStrength();
            case DEX -> c.getDexterity();
            case CON -> c.getConstitution();
            case INT -> c.getIntelligence();
            case WIS -> c.getWisdom();
            case CHA -> c.getCharisma();
        };
    }
}
