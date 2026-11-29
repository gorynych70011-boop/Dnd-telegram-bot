package ru.dndbot.command;

import ru.dndbot.game.GameEngine;

public class GoCommand implements Command {
    private final GameEngine engine;

    public GoCommand(GameEngine engine) {
        this.engine = engine;
    }

    @Override
    public String name() { return "go"; }

    @Override
    public String shortDescription() { return "выбрать вариант в сцене"; }

    @Override
    public String usage() {
        return "/go <номер> — выбрать вариант действия в текущей сцене.\nПример: /go 2";
    }

    @Override
    public String execute(String args, long telegramId) {
        try {
            int number = Integer.parseInt(args.trim());
            return engine.choose(telegramId, number);
        } catch (NumberFormatException e) {
            return "Укажите номер варианта.\n" + usage();
        }
    }
}
