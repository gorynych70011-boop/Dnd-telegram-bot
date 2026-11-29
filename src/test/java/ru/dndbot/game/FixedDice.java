package ru.dndbot.game;

import java.util.ArrayDeque;
import java.util.Deque;

/** Кубик для тестов: выдаёт заранее заданные значения по очереди. */
public class FixedDice implements Dice {
    private final Deque<Integer> values = new ArrayDeque<>();

    public FixedDice(int... rolls) {
        for (int r : rolls) values.add(r);
    }

    @Override
    public int roll(int sides) {
        if (values.isEmpty()) throw new IllegalStateException("В тесте закончились броски");
        return values.poll();
    }
}
