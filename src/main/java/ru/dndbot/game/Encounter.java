package ru.dndbot.game;

public class Encounter {
    private String enemy;    // имя противника из EnemyFactory (goblin, orc, dragon)
    private String win;      // сцена после победы
    private String lose;     // сцена после гибели героя
    private String escape;   // сцена после побега; если не указана, игрок остаётся в той же сцене

    public Encounter() {
    }

    public Encounter(String enemy, String win, String lose, String escape) {
        this.enemy = enemy;
        this.win = win;
        this.lose = lose;
        this.escape = escape;
    }

    public String getEnemy() { return enemy; }
    public String getWin() { return win; }
    public String getLose() { return lose; }
    public String getEscape() { return escape; }
}
