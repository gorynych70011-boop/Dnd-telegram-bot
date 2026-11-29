package ru.dndbot.command;

import ru.dndbot.core.Fight;

import java.util.Locale;

public class BattleCommand implements Command {
    private final Fight fight;

    public BattleCommand(Fight fight) {
        this.fight = fight;
    }

    @Override
    public String name() { return "battle"; }

    @Override
    public String shortDescription() { return "пошаговая битва"; }

    @Override
    public String usage() {
        return "Управление битвой\n" +
                "/battle <имя противника> — начать новый бой\n" +
                "/battle attack — продолжить бой (сделать удар)\n" +
                "/battle escape — сбежать из боя\n\n" +
                "Пример: /battle Goblin";
    }

    @Override
    public String execute(String args, long telegramId) {
        String arg = args == null ? "" : args.trim();
        String word = arg.toLowerCase(Locale.ROOT);
        boolean attack = word.equals("attack") || word.equals("атака");
        boolean escape = word.equals("escape") || word.equals("сбежать");

        if (fight.inBattle(telegramId)) {
            if (escape) {
                return fight.escape(telegramId);
            }
            if (attack) {
                return fight.attack(telegramId);
            }
            return "Вы в бою! Напишите /battle attack, чтобы ударить, или /battle escape, чтобы сбежать.";
        }

        if (arg.isEmpty()) {
            return usage();
        }
        if (attack || escape) {
            return "Вы сейчас не в бою. Чтобы начать бой, напишите /battle <имя противника>";
        }
        return fight.start(arg, telegramId);
    }
}
