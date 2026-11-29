package ru.dndbot.core;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import ru.dndbot.command.*;
import ru.dndbot.game.FixedDice;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/** Бой целиком: игрок живёт в настоящем JSON-репозитории, как в боте. */
class FightTest {
    private static final long ID = 77L;

    @TempDir
    Path dir;
    PlayerRepository players;

    @BeforeEach
    void setUp() {
        players = new JsonPlayerRepository(dir);
    }

    /** Fighter + Human: STR 11, HP 102, AC 15. */
    private Player createHero() {
        Player p = new Player(ID, new Character("Тест", "Герой", "Fighter", "Human", "Student",
                10, 10, 10, 10, 10, 10));
        players.save(p);
        return p;
    }

    private Player reload() {
        return players.find(ID).orElseThrow();
    }

    @Test
    void startWithoutCharacterAsksToCreateOne() {
        Fight fight = new Fight(players, new FixedDice());
        assertTrue(fight.start("goblin", ID).contains("Сначала создайте персонажа"));
        assertFalse(fight.inBattle(ID));
    }

    @Test
    void unknownEnemyListsAvailableOnes() {
        createHero();
        Fight fight = new Fight(players, new FixedDice());
        String reply = fight.start("slime", ID);
        assertTrue(reply.contains("не найден"));
        assertTrue(reply.contains("Goblin"));
        assertFalse(fight.inBattle(ID));
    }

    @Test
    void damageTakenInBattleIsSaved() {
        createHero();
        // герой: 15 -> попадание, бонус 2 (гоблин 30 -> 12); гоблин: 11 -> попадание, бонус 2
        Fight fight = new Fight(players, new FixedDice(15, 2, 11, 2));

        String reply = fight.start("goblin", ID);

        assertTrue(fight.inBattle(ID));
        assertTrue(reply.contains("/battle attack"));
        assertEquals(102 - (5 + 4 + 2), reload().character.getHp());
    }

    @Test
    void winGivesLootAndExperienceAndEndsBattle() {
        createHero();
        // старт: героя 15/2 (гоблин 12), гоблин 11/2; удар: 15/2 добивает; добыча: 1 -> Ржавый кинжал
        Fight fight = new Fight(players, new FixedDice(15, 2, 11, 2, 15, 2, 1));
        fight.start("goblin", ID);

        String reply = fight.attack(ID);

        assertFalse(fight.inBattle(ID));
        assertTrue(reply.contains("Добыча"));
        assertTrue(reply.contains("Бой окончен"));
        Player p = reload();
        assertEquals(Fight.XP_REWARD, p.xp);
        assertEquals("Ржавый кинжал", p.inventory.getItems().get(0).getName());
        assertEquals(102 - 11, p.character.getHp());   // урон из боя не потерялся
    }

    @Test
    void enoughExperienceRaisesLevel() {
        Player p = createHero();
        p.xp = 60;
        players.save(p);
        Fight fight = new Fight(players, new FixedDice(15, 2, 11, 2, 15, 2, 1));
        fight.start("goblin", ID);

        String reply = fight.attack(ID);

        assertTrue(reply.contains("ПОВЫШЕНИЕ УРОВНЯ"));
        assertEquals(2, reload().level);
        assertEquals(10, reload().xp);
    }

    @Test
    void defeatEndsBattleAndNeedsRest() {
        Player p = createHero();
        p.character.hp = 5;
        players.save(p);
        // герой: 1 -> промах; гоблин: 20 -> попадание, бонус 3 (урон 12)
        Fight fight = new Fight(players, new FixedDice(1, 20, 3));

        String reply = fight.start("goblin", ID);

        assertTrue(reply.contains("Вы погибли"));
        assertTrue(reply.contains("/rest"));
        assertFalse(fight.inBattle(ID));
        assertEquals(0, reload().character.getHp());
        assertEquals(0, reload().xp);
        assertTrue(fight.start("goblin", ID).contains("мёртв"));
    }

    @Test
    void restBringsDeadHeroBackAndIsBlockedInBattle() {
        Player p = createHero();
        p.character.hp = 0;
        players.save(p);
        Fight fight = new Fight(players, new FixedDice(1, 1));
        RestCommand rest = new RestCommand(players, fight);

        assertTrue(rest.execute("", ID).contains("102/102"));
        assertEquals(102, reload().character.getHp());

        fight.start("goblin", ID);
        assertTrue(rest.execute("", ID).contains("нельзя"));
    }

    @Test
    void healingPotionRestoresHpButNotAboveMax() {
        Player p = createHero();
        p.character.hp = 90;
        p.inventory.addItem(new Item("Зелье лечения", "Необычный", 0, 0, 20, true));
        players.save(p);
        // старт: оба промахиваются (1, 1); ход врага после зелья: 1 -> промах
        Fight fight = new Fight(players, new FixedDice(1, 1, 1));
        fight.start("goblin", ID);

        String reply = fight.useItem("зелье лечения", ID);

        assertTrue(reply.contains("Восстановлено 12 HP"));
        assertEquals(102, reload().character.getHp());
        assertTrue(reload().inventory.isEmpty());
    }

    @Test
    void strengthPotionLastsOnlyForTheBattle() {
        Player p = createHero();
        p.inventory.addItem(new Item("Зелье силы", "Редкий", 3, 0, 0, true));
        players.save(p);
        // старт: 1/1; зелье: ход врага 1; удар: 15, бонус 1 -> 5 + (11 + 3) + 1 = 20; ход врага 1
        Fight fight = new Fight(players, new FixedDice(1, 1, 1, 15, 1, 1));
        fight.start("goblin", ID);
        fight.useItem("Зелье силы", ID);

        String reply = fight.attack(ID);

        assertTrue(reply.contains("нанесли 20 урона"));
        assertEquals(11, reload().character.getStrength());
    }

    @Test
    void equipmentCannotBeUsedAsConsumable() {
        Player p = createHero();
        p.inventory.addItem(new Item("Кольчуга", "Редкий", 0, 0, 0, 4, true, EquipmentSlot.ARMOR));
        players.save(p);
        Fight fight = new Fight(players, new FixedDice(1, 1));
        fight.start("goblin", ID);

        assertTrue(fight.useItem("Кольчуга", ID).contains("нет используемого предмета"));
        assertTrue(fight.useItem("Привидение", ID).contains("нет используемого предмета"));
    }

    @Test
    void escapeEndsBattleKeepingHp() {
        createHero();
        Fight fight = new Fight(players, new FixedDice(15, 2, 11, 2));
        fight.start("goblin", ID);

        assertTrue(fight.escape(ID).contains("сбежали"));
        assertFalse(fight.inBattle(ID));
        assertEquals(91, reload().character.getHp());
        assertTrue(fight.escape(ID).contains("не в бою"));
    }

    @Test
    void battleCommandRoutesWordsDependingOnBattleState() {
        createHero();
        Fight fight = new Fight(players, new FixedDice(1, 1));
        BattleCommand cmd = new BattleCommand(fight);

        assertEquals(cmd.usage(), cmd.execute("", ID));
        assertTrue(cmd.execute("attack", ID).contains("не в бою"));
        assertTrue(cmd.execute("goblin", ID).contains("Начинается бой"));
        assertTrue(cmd.execute("goblin", ID).contains("Вы в бою"));
        assertTrue(cmd.execute("escape", ID).contains("сбежали"));
    }

    @Test
    void actionMenuListsOnlyBattleConsumables() {
        Player p = createHero();
        p.inventory.addItem(new Item("Зелье лечения", "Необычный", 0, 0, 20, true));
        p.inventory.addItem(new Item("Ржавый кинжал", "Обычный", 2, 0, 0, 0, true, EquipmentSlot.MAIN_HAND));
        p.inventory.addItem(new Item("Странный камень", "Обычный"));
        players.save(p);
        Fight fight = new Fight(players, new FixedDice(1, 1));
        ActionCommand action = new ActionCommand(fight);

        assertTrue(action.execute("", ID).contains("не в бою"));
        fight.start("goblin", ID);
        String menu = action.execute("", ID);
        assertTrue(menu.contains("Зелье лечения"));
        assertFalse(menu.contains("Ржавый кинжал"));
        assertFalse(menu.contains("Странный камень"));
    }

    @Test
    void equipChangesArmorAndSurvivesSaveAndLoad() {
        Player p = createHero();
        p.inventory.addItem(new Item("Кольчуга", "Редкий", 0, 0, 0, 4, true, EquipmentSlot.ARMOR));
        p.inventory.addItem(new Item("Кожаная броня", "Обычный", 0, 0, 0, 2, true, EquipmentSlot.ARMOR));
        players.save(p);
        EquipCommand equip = new EquipCommand(players);

        assertTrue(equip.execute("Кольчуга", ID).contains("AC (защита): 19"));
        assertEquals(19, reload().character.getArmor());
        assertEquals(1, reload().inventory.getItems().size());

        String swap = equip.execute("Кожаная броня", ID);   // кольчуга возвращается в сумку
        assertTrue(swap.contains("снят и возвращён"));
        assertEquals(17, reload().character.getArmor());
        assertEquals("Кольчуга", reload().inventory.getItems().get(0).getName());

        EquipmentCommand eq = new EquipmentCommand(players);
        assertTrue(eq.execute("unequip Кожаная броня", ID).contains("Вы сняли"));
        assertEquals(15, reload().character.getArmor());
        assertEquals(2, reload().inventory.getItems().size());
    }

    @Test
    void dropRemovesItemAndInventoryShowsRest() {
        Player p = createHero();
        p.inventory.addItem(new Item("Странный камень", "Обычный"));
        players.save(p);

        assertTrue(new InventoryCommand(players).execute("", ID).contains("Странный камень"));
        assertTrue(new DropCommand(players).execute("странный камень", ID).contains("выбросили"));
        assertTrue(new DropCommand(players).execute("странный камень", ID).contains("нет предмета"));
        assertTrue(new InventoryCommand(players).execute("", ID).contains("пуст"));
    }

    @Test
    void oldSaveFilesAreUpgradedOnRead() throws Exception {
        // формат до боёв: нет ни maxHp, ни инвентаря, ни уровня; HP тогда были 1–2
        Files.writeString(dir.resolve("5.json"),
                "{\"telegramId\":5,\"character\":{\"name\":\"Dima\",\"surname\":\"Chirykin\"," +
                        "\"character_class\":\"Fighter\",\"race\":\"Human\",\"role\":\"Student\"," +
                        "\"strength\":11,\"dexterity\":12,\"constitution\":14,\"intelligence\":8," +
                        "\"wisdom\":10,\"charisma\":17,\"hp\":2}," +
                        "\"progress\":{\"campaignId\":\"tutorial\",\"sceneId\":\"mill_yard\",\"flags\":[\"has_key\"]}}");

        Player p = players.find(5).orElseThrow();

        assertEquals(100, p.character.getMaxHp());
        assertEquals(100, p.character.getHp());
        assertNotNull(p.inventory);
        assertNotNull(p.character.getEquipment());
        assertEquals(1, p.level);
        assertEquals("mill_yard", p.progress.getSceneId());   // прогресс кампании не потерян
    }

    @Test
    void profileLevelAndStatsShowNewData() {
        Player p = createHero();
        p.xp = 30;
        players.save(p);

        String profile = new ProfileCommand(players).execute("", ID);
        assertTrue(profile.contains("HP: 102/102"));
        assertTrue(profile.contains("AC (броня): 15"));
        assertTrue(new LevelCommand(players).execute("", ID).contains("30 / 100"));
        assertTrue(new ProfileCommand(players).execute("", 999).contains("Сначала создайте"));
    }
}
