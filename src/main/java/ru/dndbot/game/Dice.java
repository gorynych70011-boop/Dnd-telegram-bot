package ru.dndbot.game;

public interface Dice {

    int roll(int sides);

    default int d20() {
        return roll(20);
    }
}
