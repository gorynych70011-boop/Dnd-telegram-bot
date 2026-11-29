package ru.dndbot.core;

import ru.dndbot.game.Dice;

import java.util.ArrayList;
import java.util.List;

public class Enemy {
    private final String name;
    private final int maxHp;
    private int hp;
    private final int armor;
    private final int strength;
    private final List<Item> lootTable = new ArrayList<>();

    public Enemy(String name, int maxHp, int armor, int strength) {
        this.name = name;
        this.maxHp = maxHp;
        this.hp = maxHp;
        this.armor = armor;
        this.strength = strength;
    }

    public void addLoot(Item item) {
        lootTable.add(item);
    }

    /** Случайный предмет из добычи или null, если добычи нет. */
    public Item rollLoot(Dice dice) {
        if (lootTable.isEmpty()) {
            return null;
        }
        return lootTable.get(dice.roll(lootTable.size()) - 1);
    }

    /** Урон удара при заданном броске бонуса (1..3). */
    public int damageFor(int bonusRoll) {
        return Character.BASE_DAMAGE + strength + bonusRoll;
    }

    public String getName() { return name; }
    public int getHp() { return hp; }
    public int getMaxHp() { return maxHp; }
    public int getStrength() { return strength; }
    public int getArmor() { return armor; }
    public boolean isAlive() { return hp > 0; }

    public void takeDamage(int damage) {
        if (damage <= 0) {
            return;
        }
        hp = Math.max(0, hp - damage);
    }
}
