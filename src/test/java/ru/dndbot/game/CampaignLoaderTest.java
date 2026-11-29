package ru.dndbot.game;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CampaignLoaderTest {

    @Test
    void tutorialLoadsAndIsValid() {
        Campaign c = CampaignLoader.fromResource("/campaigns/tutorial.json");
        assertEquals("tutorial", c.getId());
        assertNotNull(c.scene(c.getStart()));
    }

    @Test
    void transitionToMissingSceneIsRejected() {
        String json = """
                {"id":"t","title":"T","start":"a","scenes":{
                  "a":{"text":"A","choices":[{"text":"дальше","next":"нет_такой"}]}
                }}""";
        IllegalStateException e = assertThrows(IllegalStateException.class, () -> CampaignLoader.fromJson(json));
        assertTrue(e.getMessage().contains("нет_такой"));
    }

    @Test
    void choiceWithBothNextAndCheckIsRejected() {
        String json = """
                {"id":"t","title":"T","start":"a","scenes":{
                  "a":{"text":"A","choices":[{"text":"x","next":"a",
                       "check":{"stat":"STR","difficulty":10,"success":"a","failure":"a"}}]}
                }}""";
        assertThrows(IllegalStateException.class, () -> CampaignLoader.fromJson(json));
    }

    @Test
    void unknownStatIsRejected() {
        String json = """
                {"id":"t","title":"T","start":"a","scenes":{
                  "a":{"text":"A","choices":[{"text":"x",
                       "check":{"stat":"LUCK","difficulty":10,"success":"a","failure":"a"}}]}
                }}""";
        assertThrows(IllegalStateException.class, () -> CampaignLoader.fromJson(json));
    }

    private static String fightScene(String fight) {
        return """
                {"id":"t","title":"T","start":"a","scenes":{
                  "a":{"text":"A","choices":[{"text":"в бой","fight":%s}]},
                  "w":{"text":"победа"},"l":{"text":"поражение"}
                }}""".formatted(fight);
    }

    @Test
    void validFightChoiceIsAccepted() {
        Campaign c = CampaignLoader.fromJson(fightScene("{\"enemy\":\"orc\",\"win\":\"w\",\"lose\":\"l\",\"escape\":\"a\"}"));
        assertEquals("orc", c.scene("a").getChoices().get(0).getFight().getEnemy());
    }

    @Test
    void fightWithUnknownEnemyIsRejected() {
        String json = fightScene("{\"enemy\":\"slime\",\"win\":\"w\",\"lose\":\"l\"}");
        IllegalStateException e = assertThrows(IllegalStateException.class, () -> CampaignLoader.fromJson(json));
        assertTrue(e.getMessage().contains("slime"));
    }

    @Test
    void fightWithMissingScenesIsRejected() {
        assertThrows(IllegalStateException.class, () -> CampaignLoader.fromJson(
                fightScene("{\"enemy\":\"orc\",\"win\":\"нет\",\"lose\":\"l\"}")));
        assertThrows(IllegalStateException.class, () -> CampaignLoader.fromJson(
                fightScene("{\"enemy\":\"orc\",\"win\":\"w\",\"lose\":\"нет\"}")));
        assertThrows(IllegalStateException.class, () -> CampaignLoader.fromJson(
                fightScene("{\"enemy\":\"orc\",\"win\":\"w\",\"lose\":\"l\",\"escape\":\"нет\"}")));
    }

    @Test
    void choiceWithNextAndFightIsRejected() {
        String json = """
                {"id":"t","title":"T","start":"a","scenes":{
                  "a":{"text":"A","choices":[{"text":"x","next":"a",
                       "fight":{"enemy":"orc","win":"a","lose":"a"}}]}
                }}""";
        assertThrows(IllegalStateException.class, () -> CampaignLoader.fromJson(json));
    }

    @Test
    void tutorialContainsAStoryBattle() {
        Campaign c = CampaignLoader.fromResource("/campaigns/tutorial.json");
        assertTrue(c.scene("mill_road").getChoices().stream().anyMatch(ch -> ch.getFight() != null));
    }
}
