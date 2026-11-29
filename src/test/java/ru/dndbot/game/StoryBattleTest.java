package ru.dndbot.game;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import ru.dndbot.core.Character;
import ru.dndbot.core.Fight;
import ru.dndbot.core.JsonPlayerRepository;
import ru.dndbot.core.Player;
import ru.dndbot.core.PlayerRepository;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;


class StoryBattleTest {
    private static final long ID = 42L;

    @TempDir
    Path dir;
    PlayerRepository players;
    Campaign campaign;

    @BeforeEach
    void setUp() {
        players = new JsonPlayerRepository(dir);
        campaign = CampaignLoader.fromResource("/campaigns/tutorial.json");
        // Fighter + Human: STR 11, HP 102, AC 15
        players.save(new Player(ID, new Character("Тест", "Герой", "Fighter", "Human", "Student",
                10, 10, 10, 10, 10, 10)));
    }

    private Fight fight;
    private GameEngine game;

    private void boot(int... rolls) {
        fight = new Fight(players, new FixedDice(rolls));
        game = new GameEngine(campaign, players, new FixedDice(), fight);
    }

    private Player player() {
        return players.find(ID).orElseThrow();
    }

    private String attackTheGuard() {
        game.play(ID);
        game.choose(ID, 3);          // к мельнице
        return game.choose(ID, 3);   // напасть на часового
    }

    @Test
    void sceneShowsBattleMarker() {
        boot();
        game.play(ID);
        String road = game.choose(ID, 3);
        assertTrue(road.contains("3. Напасть на часового [бой: Goblin]"));
    }

    @Test
    void fightChoiceStartsBattleAndKeepsTheScene() {
        boot(1, 1);   // оба промахиваются
        String reply = attackTheGuard();

        assertTrue(reply.contains("Начинается бой"));
        assertTrue(fight.inBattle(ID));
        assertEquals("mill_road", player().progress.getSceneId());
        assertNotNull(player().progress.getPendingFight());
    }

    @Test
    void whileFightingGoAndPlayOnlyRemindAboutTheBattle() {
        boot(1, 1);
        attackTheGuard();

        assertTrue(game.choose(ID, 1).contains("Идёт бой"));
        assertTrue(game.play(ID).contains("Идёт бой"));
        assertEquals("mill_road", player().progress.getSceneId());
    }

    @Test
    void winMovesToWinSceneAndGivesRewards() {
        // старт: герой 15/2 (гоблин 30 → 12), гоблин 1 (мимо); удар: 15/2 добивает; добыча: 1
        boot(15, 2, 1, 15, 2, 1);
        attackTheGuard();

        String reply = fight.attack(ID);

        assertTrue(reply.contains("Бой окончен"));
        assertTrue(reply.contains("Часовой роняет копьё"));
        assertTrue(reply.contains("1. Войти на мельницу"));
        assertEquals("guard_down", player().progress.getSceneId());
        assertTrue(player().progress.has("guard_defeated"));
        assertNull(player().progress.getPendingFight());
        assertEquals(Fight.XP_REWARD, player().xp);
        assertFalse(player().inventory.isEmpty());
        assertFalse(fight.inBattle(ID));

        // дальше история идёт обычным /go
        game.choose(ID, 1);
        assertEquals("mill_yard", player().progress.getSceneId());
    }

    @Test
    void defeatMovesToLoseSceneAndNeedsRest() {
        Player p = player();
        p.character.takeDamage(97);   // осталось 5 HP
        players.save(p);
        boot(1, 20, 3);               // герой мимо; гоблин бьёт на 12

        String reply = attackTheGuard();

        assertTrue(reply.contains("Вы погибли"));
        assertTrue(reply.contains("Очнувшись"));
        assertEquals("knocked_out", player().progress.getSceneId());
        assertEquals(0, player().character.getHp());
        assertNull(player().progress.getPendingFight());

        game.choose(ID, 1);   // вернуться в зал
        assertEquals("tavern", player().progress.getSceneId());
    }

    @Test
    void deadHeroCannotStartAStoryFightAndNothingChanges() {
        boot();
        game.play(ID);
        game.choose(ID, 3);
        Player p = player();
        p.character.takeDamage(1000);
        players.save(p);

        String reply = game.choose(ID, 3);

        assertTrue(reply.contains("/rest"));
        assertEquals("mill_road", player().progress.getSceneId());
        assertNull(player().progress.getPendingFight());
        assertFalse(fight.inBattle(ID));
    }

    @Test
    void escapeReturnsToTheSameSceneWhenNoEscapeSceneIsSet() {
        boot(1, 1);
        attackTheGuard();

        String reply = fight.escape(ID);

        assertTrue(reply.contains("сбежали"));
        assertTrue(reply.contains("У ворот мельницы"));
        assertEquals("mill_road", player().progress.getSceneId());
        assertNull(player().progress.getPendingFight());
        assertFalse(fight.inBattle(ID));
    }

    @Test
    void battleSurvivesBotRestart() {
        boot(1, 1);
        attackTheGuard();

        boot(1, 1);   // «перезапуск»: бой в памяти потерян, а прогресс в файле остался
        String reply = game.play(ID);

        assertTrue(reply.contains("Бой не закончен"));
        assertTrue(reply.contains("Начинается бой"));
        assertTrue(fight.inBattle(ID));
    }

    @Test
    void restartCancelsTheFight() {
        boot(1, 1);
        attackTheGuard();

        game.restart(ID);

        assertFalse(fight.inBattle(ID));
        assertNull(player().progress.getPendingFight());
        assertEquals("tavern", player().progress.getSceneId());
    }

    @Test
    void manualBattleDoesNotMoveTheStory() {
        boot(15, 2, 1, 15, 2, 1);
        game.play(ID);
        game.choose(ID, 3);   // у ворот мельницы

        fight.start("goblin", ID);   // обычный /battle, не из сцены
        fight.attack(ID);

        assertEquals("mill_road", player().progress.getSceneId());
        assertEquals(Fight.XP_REWARD, player().xp);
    }

    @Test
    void campaignWithoutFightSupportExplainsInsteadOfCrashing() {
        GameEngine plain = new GameEngine(campaign, players, new FixedDice());
        plain.play(ID);
        plain.choose(ID, 3);
        assertTrue(plain.choose(ID, 3).contains("Боёв в этой кампании пока нет"));
        assertEquals("mill_road", player().progress.getSceneId());
    }
}
