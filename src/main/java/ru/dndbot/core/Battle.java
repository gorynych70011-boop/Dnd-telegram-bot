package ru.dndbot.core;

import ru.dndbot.game.Dice;

/**
 * Один бой: противник и временные усиления от предметов.
 * Персонажа Battle не хранит, а получает его при каждом действии,
 * поэтому единственным источником правды о герое остаётся репозиторий игроков.
 */
public class Battle {
    private final Enemy enemy;
    private final Dice dice;
    private final boolean story;   // бой начала кампания, а не команда /battle
    private int strengthBuff;
    private int dexterityBuff;

    public Battle(Enemy enemy, Dice dice) {
        this(enemy, dice, false);
    }

    public Battle(Enemy enemy, Dice dice, boolean story) {
        this.enemy = enemy;
        this.dice = dice;
        this.story = story;
    }

    public boolean isStory() {
        return story;
    }

    public Enemy getEnemy() {
        return enemy;
    }

    /** Усиление силы до конца боя (например, зелье силы). */
    public void addStrengthBuff(int amount) {
        strengthBuff += amount;
    }

    /** Усиление ловкости до конца боя: каждые 2 очка дают +1 к AC. */
    public void addDexterityBuff(int amount) {
        dexterityBuff += amount;
    }

    public boolean isOver(Character ch) {
        return !ch.isAlive() || !enemy.isAlive();
    }

    /** Раунд: удар героя и, если противник жив, ответный удар. */
    public String doRound(Character ch) {
        String log = playerAttack(ch);
        if (!enemy.isAlive()) {
            return log;
        }
        return log + enemyTurn(ch);
    }

    public String playerAttack(Character ch) {
        int roll = dice.d20();
        int strength = ch.getStrength() + strengthBuff;
        int total = roll + strength;
        boolean hit = roll == 20 || (roll != 1 && total >= enemy.getArmor());

        StringBuilder log = new StringBuilder();
        log.append("Вам выпало: ").append(roll)
                .append(" (кубик ").append(roll).append(" + сила ").append(strength)
                .append(" = ").append(total).append(" против AC ").append(enemy.getArmor()).append(")\n");
        if (hit) {
            int damage = Character.BASE_DAMAGE + strength + dice.roll(3);
            enemy.takeDamage(damage);
            log.append("Вы попали по ").append(enemy.getName()).append(" и нанесли ").append(damage)
                    .append(" урона. У него осталось ").append(enemy.getHp()).append(" HP.\n");
        } else {
            log.append("Вы промахнулись по ").append(enemy.getName()).append(".\n");
        }
        if (!enemy.isAlive()) {
            log.append("Вы победили!\n");
        }
        return log.toString();
    }

    public String enemyTurn(Character ch) {
        int roll = dice.d20();
        int total = roll + enemy.getStrength();
        int armor = ch.getArmor() + dexterityBuff / 2;
        boolean hit = roll == 20 || (roll != 1 && total >= armor);

        StringBuilder log = new StringBuilder();
        log.append(enemy.getName()).append(" выбросил: ").append(roll)
                .append(" (кубик ").append(roll).append(" + сила ").append(enemy.getStrength())
                .append(" = ").append(total).append(" против вашего AC ").append(armor).append(")\n");
        if (hit) {
            int damage = enemy.damageFor(dice.roll(3));
            ch.takeDamage(damage);
            log.append(enemy.getName()).append(" попал по вам и нанёс ").append(damage)
                    .append(" урона. У вас осталось ").append(ch.getHp()).append(" HP.\n");
        } else {
            log.append(enemy.getName()).append(" промахнулся по вам.\n");
        }
        if (!ch.isAlive()) {
            log.append("Вы погибли.\n");
        }
        return log.toString();
    }
}
