package ru.dndbot.game;

public record CheckResult(Stat stat, int roll, int modifier, int difficulty) {

    public static int modifierOf(int score) {
        return Math.floorDiv(score - 10, 2);
    }

    public int total() {
        return roll + modifier;
    }

    public boolean criticalSuccess() {
        return roll == 20;
    }

    public boolean criticalFailure() {
        return roll == 1;
    }

    public boolean success() {
        if (criticalSuccess()) return true;
        if (criticalFailure()) return false;
        return total() >= difficulty;
    }

    public String describe() {
        String sign = modifier >= 0 ? "+" : "−";
        String verdict;
        if (criticalSuccess()) verdict = "Критический успех!";
        else if (criticalFailure()) verdict = "Критический провал!";
        else verdict = success() ? "Успех" : "Провал";

        return "Проверка: " + stat.title()
                + ". d20 = " + roll + " " + sign + " " + Math.abs(modifier)
                + " = " + total() + " против " + difficulty
                + ". " + verdict;
    }
}
