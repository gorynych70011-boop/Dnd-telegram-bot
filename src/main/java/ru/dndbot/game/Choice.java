package ru.dndbot.game;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class Choice {
    private String text;
    private String next;
    private SkillCheck check;
    private Encounter fight;
    private List<String> requires = new ArrayList<>();  // показывать, только если ВСЕ флаги есть
    private List<String> hiddenIf = new ArrayList<>();  // скрыть, если есть ХОТЯ БЫ ОДИН флаг
    private List<String> setFlags = new ArrayList<>();  // флаги, которые ставит выбор

    public Choice() {
    }

    public Choice(String text, String next, SkillCheck check) {
        this.text = text;
        this.next = next;
        this.check = check;
    }

    public boolean isAvailable(Set<String> flags) {
        return flags.containsAll(requires)
                && hiddenIf.stream().noneMatch(flags::contains);
    }

    public String getText() { return text; }
    public String getNext() { return next; }
    public SkillCheck getCheck() { return check; }
    public Encounter getFight() { return fight; }
    public List<String> getRequires() { return requires; }
    public List<String> getHiddenIf() { return hiddenIf; }
    public List<String> getSetFlags() { return setFlags; }
}
