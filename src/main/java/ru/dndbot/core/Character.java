package ru.dndbot.core;

public class Character {
    public static final int DEFAULT_HP = 100;
    /** Базовый урон удара; к нему добавляются сила и бросок 1..3. */
    public static final int BASE_DAMAGE = 5;

    String name;
    String surname;
    String character_class;
    String race;
    String role;
    int strength;
    int dexterity;
    int constitution;
    int intelligence;
    int wisdom;
    int charisma;
    int hp;
    int maxHp;
    /** Поле из карточки персонажа. AC считается от ловкости и экипировки (см. getArmor). */
    int armor;
    private Equipment equipment;

    /** Персонаж с HP по умолчанию (так создаются герои в кампании и в тестах). */
    public Character(String name, String surname, String character_class, String race, String role,
                     int strength, int dexterity, int constitution, int intelligence, int wisdom, int charisma) {
        this(name, surname, character_class, race, role,
                strength, dexterity, constitution, intelligence, wisdom, charisma, DEFAULT_HP, 0);
    }

    public Character(String name, String surname, String character_class, String race, String role,
                     int strength, int dexterity, int constitution, int intelligence, int wisdom, int charisma,
                     int hp, int armor) {
        this.name = name;
        this.surname = surname;
        this.character_class = character_class;
        this.race = race;
        this.role = role;
        this.strength = strength;
        this.dexterity = dexterity;
        this.constitution = constitution;
        this.intelligence = intelligence;
        this.wisdom = wisdom;
        this.charisma = charisma;
        this.hp = hp;
        this.armor = armor;
        this.equipment = new Equipment();

        if (race.equals("Elf")) {
            this.dexterity += 1;
            this.intelligence += 1;
        }
        if (race.equals("Dwarf")) {
            this.strength += 1;
            this.hp += 1;
        }
        if (race.equals("Human")) {
            this.charisma += 1;
            this.hp += 1;
        }
        if (character_class.equals("Barbarian")) {
            this.hp += 1;
            this.wisdom += 1;
        }
        if (character_class.equals("Fighter")) {
            this.strength += 1;
            this.hp += 1;
        }
        if (character_class.equals("Sorcerer")) {
            this.charisma += 1;
            this.dexterity += 1;
        }
        this.maxHp = this.hp;
    }

    /** Донастройка после чтения из JSON: старые файлы не знают про maxHp и экипировку. */
    void normalize() {
        if (equipment == null) {
            equipment = new Equipment();
        }
        if (maxHp <= 0) {
            // старый сохранённый персонаж: HP тогда не учитывались (там лежали 1–2 единицы)
            maxHp = Math.max(DEFAULT_HP, hp);
            hp = maxHp;
        }
    }

    public String getName() { return name; }
    public String getSurname() { return surname; }
    public String getRace() { return race; }
    public String getCharacterClass() { return character_class; }
    public String getRole() { return role; }

    /** Сила с учётом надетых вещей. */
    public int getStrength() {
        return strength + (equipment != null ? equipment.getBonusStr() : 0);
    }

    /** Ловкость с учётом надетых вещей. */
    public int getDexterity() {
        return dexterity + (equipment != null ? equipment.getBonusDex() : 0);
    }

    public int getConstitution() { return constitution; }
    public int getIntelligence() { return intelligence; }
    public int getWisdom() { return wisdom; }
    public int getCharisma() { return charisma; }

    /** Класс брони: 10 + половина ловкости + бонус брони от экипировки. */
    public int getArmor() {
        return 10 + getDexterity() / 2 + (equipment != null ? equipment.getBonusArmor() : 0);
    }

    public int getHp() { return hp; }
    public int getMaxHp() { return maxHp; }
    public boolean isAlive() { return hp > 0; }

    public void takeDamage(int damage) {
        if (damage <= 0) {
            return;
        }
        hp = Math.max(0, hp - damage);
    }

    public void heal(int amount) {
        if (amount <= 0) {
            return;
        }
        hp = Math.min(maxHp, hp + amount);
    }

    public void restoreHp() {
        hp = maxHp;
    }

    public int minDamage() { return BASE_DAMAGE + getStrength() + 1; }
    public int maxDamage() { return BASE_DAMAGE + getStrength() + 3; }

    public Equipment getEquipment() { return equipment; }
    public void setEquipment(Equipment equipment) { this.equipment = equipment; }

    @Override
    public String toString() {
        return name + " " + surname;
    }
}
