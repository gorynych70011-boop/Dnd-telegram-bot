package ru.dndbot.game;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CheckResultTest {

    @Test
    void modifierFollowsDndTable() {
        assertEquals(-5, CheckResult.modifierOf(1));
        assertEquals(-1, CheckResult.modifierOf(8));
        assertEquals(-1, CheckResult.modifierOf(9));
        assertEquals(0, CheckResult.modifierOf(10));
        assertEquals(0, CheckResult.modifierOf(11));
        assertEquals(1, CheckResult.modifierOf(12));
        assertEquals(5, CheckResult.modifierOf(20));
    }

    @Test
    void totalAtDifficultyIsSuccess() {
        assertTrue(new CheckResult(Stat.DEX, 10, 2, 12).success());
        assertFalse(new CheckResult(Stat.DEX, 9, 2, 12).success());
    }

    @Test
    void naturalTwentyAlwaysSucceeds() {
        CheckResult r = new CheckResult(Stat.STR, 20, -5, 30);
        assertTrue(r.criticalSuccess());
        assertTrue(r.success());
    }

    @Test
    void naturalOneAlwaysFails() {
        CheckResult r = new CheckResult(Stat.STR, 1, 10, 5);
        assertTrue(r.criticalFailure());
        assertFalse(r.success());
    }

    @Test
    void describeShowsRollModifierAndDifficulty() {
        String text = new CheckResult(Stat.WIS, 7, -1, 10).describe();
        assertTrue(text.contains("Мудрость"));
        assertTrue(text.contains("d20 = 7"));
        assertTrue(text.contains("против 10"));
        assertTrue(text.contains("Провал"));
    }
}
