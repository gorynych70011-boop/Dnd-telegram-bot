package ru.dndbot.game;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Set;

public class Progress {
    private String campaignId;
    private String sceneId;
    private Set<String> flags = new LinkedHashSet<>();
    private Encounter pendingFight;   // бой, начатый в текущей сцене и ещё не законченный

    public Progress() {
    }

    public Progress(String campaignId, String sceneId) {
        this.campaignId = campaignId;
        this.sceneId = sceneId;
    }

    public void moveTo(String sceneId) {
        this.sceneId = sceneId;
    }

    public void addFlags(Collection<String> newFlags) {
        flags.addAll(newFlags);
    }

    public boolean has(String flag) {
        return flags.contains(flag);
    }

    public Encounter getPendingFight() { return pendingFight; }
    public void setPendingFight(Encounter pendingFight) { this.pendingFight = pendingFight; }

    public String getCampaignId() { return campaignId; }
    public String getSceneId() { return sceneId; }
    public Set<String> getFlags() { return flags; }
}
