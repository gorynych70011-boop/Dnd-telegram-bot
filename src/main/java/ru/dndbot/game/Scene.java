package ru.dndbot.game;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;


public class Scene {
    private String text;
    private List<Choice> choices = new ArrayList<>();
    private List<String> setFlags = new ArrayList<>();  // флаги, которые ставятся при входе в сцену

    public Scene() {
    }

    public Scene(String text, List<Choice> choices) {
        this.text = text;
        this.choices = choices;
    }

    public List<Choice> availableChoices(Set<String> flags) {
        return choices.stream().filter(c -> c.isAvailable(flags)).toList();
    }

    public boolean isEnding() {
        return choices.isEmpty();
    }

    public String getText() { return text; }
    public List<Choice> getChoices() { return choices; }
    public List<String> getSetFlags() { return setFlags; }
}
