package ru.dndbot.game;


public class SkillCheck {
    private Stat stat;
    private int difficulty;
    private String success;   // id сцены при успехе
    private String failure;   // id сцены при провале

    public SkillCheck() {
    }

    public SkillCheck(Stat stat, int difficulty, String success, String failure) {
        this.stat = stat;
        this.difficulty = difficulty;
        this.success = success;
        this.failure = failure;
    }

    public Stat getStat() { return stat; }
    public int getDifficulty() { return difficulty; }
    public String getSuccess() { return success; }
    public String getFailure() { return failure; }
}
