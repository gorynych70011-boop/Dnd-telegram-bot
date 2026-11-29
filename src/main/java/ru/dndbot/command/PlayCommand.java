package ru.dndbot.command;

import ru.dndbot.game.GameEngine;

public class PlayCommand implements Command {
    private final GameEngine engine;

    public PlayCommand(GameEngine engine) {
        this.engine = engine;
    }

    @Override
    public String name() { return "play"; }

    @Override
    public String shortDescription() { return "начать или продолжить кампанию"; }

    @Override
    public String usage() {
        return "/play — показать текущую сцену. Если игра ещё не начата, начинает обучающую кампанию.";
    }

    @Override
    public String execute(String args, long telegramId) {
        return engine.play(telegramId);
    }
}
