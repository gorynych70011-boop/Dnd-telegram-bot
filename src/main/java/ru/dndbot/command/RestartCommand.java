package ru.dndbot.command;

import ru.dndbot.game.GameEngine;

public class RestartCommand implements Command {
    private final GameEngine engine;

    public RestartCommand(GameEngine engine) {
        this.engine = engine;
    }

    @Override
    public String name() { return "restart"; }

    @Override
    public String shortDescription() { return "начать кампанию заново"; }

    @Override
    public String usage() {
        return "/restart — начать кампанию с первой сцены. Прогресс и флаги сбрасываются, персонаж остаётся.";
    }

    @Override
    public String execute(String args, long telegramId) {
        return engine.restart(telegramId);
    }
}
