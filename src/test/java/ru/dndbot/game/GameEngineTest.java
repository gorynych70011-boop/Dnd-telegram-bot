package ru.dndbot.game;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.dndbot.core.Character;
import ru.dndbot.core.Player;

import static org.junit.jupiter.api.Assertions.*;

class GameEngineTest {
    private static final long ID = 42L;

    private Campaign campaign;
    private InMemoryPlayers players;

    @BeforeEach
    void setUp() {
        campaign = CampaignLoader.fromResource("/campaigns/tutorial.json");
        players = new InMemoryPlayers();
        // все характеристики 10 → модификатор 0, броски считать легко
        Character hero = new Character("Тест", "Герой", "Fighter", "Human", "Student", 10, 10, 10, 10, 10, 10);
        players.save(new Player(ID, hero));
    }

    private GameEngine engine(int... rolls) {
        return new GameEngine(campaign, players, new FixedDice(rolls));
    }

    private String scene() {
        return players.find(ID).orElseThrow().progress.getSceneId();
    }

    @Test
    void playWithoutCharacterAsksToCreateOne() {
        String reply = new GameEngine(campaign, new InMemoryPlayers(), new FixedDice()).play(ID);
        assertTrue(reply.contains("/character"));
    }

    @Test
    void playStartsAtFirstSceneAndListsChoices() {
        String reply = engine().play(ID);
        assertEquals("tavern", scene());
        assertTrue(reply.contains("1. Расспросить трактирщика"));
        assertTrue(reply.contains("[Мудрость, сложность 10]"));
    }

    @Test
    void choiceWithoutCheckMovesToNextScene() {
        GameEngine e = engine();
        e.play(ID);
        e.choose(ID, 1);                       // Расспросить трактирщика
        assertEquals("barkeep", scene());
        assertTrue(players.find(ID).orElseThrow().progress.has("has_key"));
    }

    @Test
    void successfulCheckGoesToSuccessBranch() {
        GameEngine e = engine(15);             // 15 + 0 ≥ 10
        e.play(ID);
        String reply = e.choose(ID, 2);        // Подслушать наёмников
        assertEquals("overheard", scene());
        assertTrue(reply.contains("Успех"));
    }

    @Test
    void failedCheckGoesToFailureBranch() {
        GameEngine e = engine(3);              // 3 + 0 < 10
        e.play(ID);
        e.choose(ID, 2);
        assertEquals("noticed", scene());
    }

    @Test
    void naturalOneFailsEvenEasyCheck() {
        players.find(ID).orElseThrow().character =
                new Character("Мудрец", "X", "Fighter", "Human", "S", 10, 10, 10, 10, 30, 10); // МДР 30 → +10
        GameEngine e = engine(1);
        e.play(ID);
        String reply = e.choose(ID, 2);
        assertEquals("noticed", scene());
        assertTrue(reply.contains("Критический провал"));
    }

    @Test
    void earlyFlagUnlocksLaterChoice() {
        GameEngine e = engine(15);
        e.play(ID);
        String road = e.choose(ID, 3);         // сразу к мельнице, пароля не знаем
        assertFalse(road.contains("Кривой зуб"));

        e.restart(ID);
        e.choose(ID, 2);                       // подслушали → флаг knows_password
        e.choose(ID, 1);                       // вернуться к стойке
        String tavern = e.play(ID);
        assertFalse(tavern.contains("Подслушать"));   // второй попытки нет
        road = e.choose(ID, 2);                // теперь «Отправиться к мельнице» — второй вариант
        assertTrue(road.contains("1. Назвать пароль"));
    }

    @Test
    void progressSurvivesNewEngineInstance() {
        engine().play(ID);
        engine().choose(ID, 3);                // mill_road
        String reply = engine().play(ID);      // как будто бота перезапустили
        assertEquals("mill_road", scene());
        assertTrue(reply.contains("гоблин-часовой"));
    }

    @Test
    void wrongNumberKeepsSceneAndExplains() {
        GameEngine e = engine();
        e.play(ID);
        String reply = e.choose(ID, 9);
        assertTrue(reply.startsWith("Нет варианта 9"));
        assertEquals("tavern", scene());
    }

    @Test
    void endingOffersRestart() {
        GameEngine e = engine(1);              // провал CHA у часового
        e.play(ID);
        e.choose(ID, 3);                       // к мельнице
        e.choose(ID, 1);                       // убедить часового → chased
        String end = e.choose(ID, 1);          // вернуться ни с чем
        assertEquals("ending_fail", scene());
        assertTrue(end.contains("/restart"));
        assertTrue(e.choose(ID, 1).contains("Кампания пройдена"));
    }
}
