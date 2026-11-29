package ru.dndbot.core;

import org.junit.jupiter.api.Test;
import ru.dndbot.game.FixedDice;

import static org.junit.jupiter.api.Assertions.*;

public class EnemyFactoryTest {
    @Test
    void knownEnemiesAreCreatedCaseInsensitively() {
        assertEquals("Goblin", EnemyFactory.createEnemy("goblin").getName());
        assertEquals("Orc", EnemyFactory.createEnemy("ORC").getName());
        assertEquals("Dragon", EnemyFactory.createEnemy("Dragon").getName());
    }

    @Test
    void unknownOrNullEnemyIsNull() {
        assertNull(EnemyFactory.createEnemy("elf"));
        assertNull(EnemyFactory.createEnemy(null));
    }

    @Test
    void everyCallGivesAFreshEnemy() {
        Enemy first = EnemyFactory.createEnemy("goblin");
        first.takeDamage(10);
        assertEquals(30, EnemyFactory.createEnemy("goblin").getHp());
    }

    @Test
    void lootIsPickedByDice() {
        Enemy goblin = EnemyFactory.createEnemy("goblin");
        assertEquals("Ржавый кинжал", goblin.rollLoot(new FixedDice(1)).getName());
        assertEquals("Кожаная броня", goblin.rollLoot(new FixedDice(3)).getName());
    }
}
