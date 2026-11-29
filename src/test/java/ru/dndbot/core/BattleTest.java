package ru.dndbot.core;

import org.junit.jupiter.api.Test;
import ru.dndbot.game.FixedDice;
import ru.dndbot.game.RandomDice;

import static org.junit.jupiter.api.Assertions.*;

public class BattleTest {
    private static Character hero() {
        // Fighter + Human: STR 11, HP 102, DEX 10 -> AC 15
        return new Character("Тест", "Герой", "Fighter", "Human", "Student", 10, 10, 10, 10, 10, 10);
    }

    @Test
    void characterWinsBattleWithRandomDice() {
        Character hero = new Character("Bot", "Test", "BotTest", "Bot", "Fighter", 10, 10,
                10, 10, 10, 10, 100, 100);
        Enemy enemy = new Enemy("Test", 10, 10, 10);
        Battle battle = new Battle(enemy, new RandomDice());

        int rounds = 0;
        while (!battle.isOver(hero) && rounds < 100) {
            battle.doRound(hero);
            rounds++;
        }

        assertTrue(battle.isOver(hero));
        assertFalse(enemy.isAlive());
    }

    @Test
    void hitDealsBasePlusStrengthPlusBonus() {
        Character hero = hero();
        Enemy goblin = EnemyFactory.createEnemy("goblin");
        Battle battle = new Battle(goblin, new FixedDice(15, 2));

        battle.playerAttack(hero);

        assertEquals(30 - (5 + 11 + 2), goblin.getHp());
    }

    @Test
    void missWhenTotalBelowArmor() {
        Character hero = hero();
        Enemy dragon = EnemyFactory.createEnemy("dragon");   // AC 18
        Battle battle = new Battle(dragon, new FixedDice(6));   // 6 + 11 = 17 < 18

        String log = battle.playerAttack(hero);

        assertEquals(150, dragon.getHp());
        assertTrue(log.contains("промахнулись"));
    }

    @Test
    void naturalTwentyAlwaysHitsAndNaturalOneAlwaysMisses() {
        Enemy dragon = EnemyFactory.createEnemy("dragon");
        Battle crit = new Battle(dragon, new FixedDice(20, 1));
        crit.playerAttack(hero());
        assertTrue(dragon.getHp() < 150);

        Enemy goblin = EnemyFactory.createEnemy("goblin");   // AC 8, а героя с силой 11 не спасёт
        Battle fumble = new Battle(goblin, new FixedDice(1));
        fumble.playerAttack(hero());
        assertEquals(30, goblin.getHp());
    }

    @Test
    void enemyHitUsesTheArmorShownToThePlayer() {
        Character hero = hero();   // AC 15
        Enemy goblin = EnemyFactory.createEnemy("goblin");   // STR 4
        // 10 + 4 = 14 < 15 — промах, 11 + 4 = 15 >= 15 — попадание
        Battle miss = new Battle(goblin, new FixedDice(10));
        miss.enemyTurn(hero);
        assertEquals(102, hero.getHp());

        Battle hit = new Battle(goblin, new FixedDice(11, 1));
        hit.enemyTurn(hero);
        assertEquals(102 - (5 + 4 + 1), hero.getHp());
    }

    @Test
    void equippedArmorMakesEnemyMissMore() {
        Character hero = hero();
        hero.getEquipment().equip(new Item("Кольчуга", "Редкий", 0, 0, 0, 4, true, EquipmentSlot.ARMOR));
        assertEquals(19, hero.getArmor());

        Battle battle = new Battle(EnemyFactory.createEnemy("goblin"), new FixedDice(14));   // 14 + 4 = 18 < 19
        battle.enemyTurn(hero);
        assertEquals(102, hero.getHp());
    }

    @Test
    void strengthBuffRaisesAttackAndDamage() {
        Character hero = hero();
        Enemy goblin = EnemyFactory.createEnemy("goblin");
        Battle battle = new Battle(goblin, new FixedDice(15, 1));
        battle.addStrengthBuff(3);

        battle.playerAttack(hero);

        assertEquals(30 - (5 + 14 + 1), goblin.getHp());
        assertEquals(11, hero.getStrength());   // постоянная сила не тронута
    }

    @Test
    void roundEndsEarlyWhenEnemyDies() {
        Character hero = hero();
        Enemy weak = new Enemy("Слабак", 5, 1, 10);
        Battle battle = new Battle(weak, new FixedDice(15, 1));   // второго броска (хода врага) нет

        String log = battle.doRound(hero);

        assertTrue(log.contains("Вы победили"));
        assertEquals(102, hero.getHp());
        assertTrue(battle.isOver(hero));
    }

    @Test
    void heroDiesAtZeroHp() {
        Character hero = hero();
        hero.takeDamage(100);
        Enemy orc = EnemyFactory.createEnemy("orc");
        Battle battle = new Battle(orc, new FixedDice(20, 3));

        String log = battle.enemyTurn(hero);

        assertEquals(0, hero.getHp());
        assertFalse(hero.isAlive());
        assertTrue(log.contains("Вы погибли"));
        assertTrue(battle.isOver(hero));
    }
}
