package ru.dndbot.core;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class EnemyFactoryTest {
    @Test
    void createEnemy_returnsNullForNullName(){
        assertNull(EnemyFactory.createEnemy(null));
    }

    @Test
    void createEnemy_returnsNullForUnknownName(){
        assertNull(EnemyFactory.createEnemy("Qwerty"));
        assertNull(EnemyFactory.createEnemy(""));
        assertNull(EnemyFactory.createEnemy("   "));
    }

    @Test
    void createEnemy_findsGoblinIgnoringCase(){
        Enemy e = EnemyFactory.createEnemy("goblin");
        assertNotNull(e);
        assertEquals("Goblin", e.getName());
    }

    @Test
    void createEnemy_findsGoblinWithMixedCase(){
        Enemy e = EnemyFactory.createEnemy("GobLIn");
        assertNotNull(e);
        assertEquals("Goblin", e.getName());
    }

    @Test
    void createEnemy_findsOrc(){
        Enemy e = EnemyFactory.createEnemy("Orc");
        assertNotNull(e);
        assertEquals("Orc", e.getName());
    }

    @Test
    void createEnemy_findsDragon(){
        Enemy e = EnemyFactory.createEnemy("Dragon");
        assertNotNull(e);
        assertEquals("Dragon", e.getName());
    }



    @Test
    void orc_hasExpectedStats(){
        Enemy e = EnemyFactory.createEnemy("Orc");
        assertEquals(60, e.getHp());
        assertEquals(12, e.getArmor());
        assertEquals(6, e.getStrength());
    }
}
