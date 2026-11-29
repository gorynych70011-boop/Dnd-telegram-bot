package ru.dndbot.command;

import ru.dndbot.core.Player;
import ru.dndbot.core.PlayerRead;
import ru.dndbot.game.CheckResult;
import ru.dndbot.game.Dice;
import ru.dndbot.game.RandomDice;
import ru.dndbot.game.Stat;

import java.io.IOException;
import java.util.Locale;

public class CheckCommand implements Command {
    private final Dice dice;

    public CheckCommand() {
        this(new RandomDice());
    }

    /** Для тестов: можно подставить кубик с заранее известными бросками. */
    public CheckCommand(Dice dice) {
        this.dice = dice;
    }

    @Override
    public String name() {
        return "check";
    }

    @Override
    public String shortDescription() {
        return "проверка характеристики против сложности";
    }

    @Override
    public String usage() {
        return """
                Проверка характеристики против сложности
                /check <характеристика> <сложность> [adv|dis]

                Характеристики: STR, DEX, CON, INT, WIS, CHA
                Модификатор = (значение − 10) / 2, округление вниз.
                Успех, если d20 + модификатор ≥ сложность.
                20 на кубике — всегда успех, 1 — всегда провал.
                adv — преимущество (2 броска, берётся лучший), dis — помеха (худший).

                Пример: /check DEX 15 adv""";
    }

    @Override
    public String execute(String args, long telegramId) throws IOException {
        if (args == null || args.isBlank()) {
            return usage();
        }
        String[] parts = args.trim().split("\\s+");
        if (parts.length < 2) {
            return "Ошибка: нужно указать характеристику и сложность.\n\n" + usage();
        }

        Stat stat;
        try {
            stat = Stat.valueOf(parts[0].toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            return "Ошибка: неизвестная характеристика '" + parts[0] + "'.\n\n" + usage();
        }

        int difficulty;
        try {
            difficulty = Integer.parseInt(parts[1]);
        } catch (NumberFormatException e) {
            return "Ошибка: сложность должна быть целым числом.\n\n" + usage();
        }

        String mode = parts.length > 2 ? parts[2].toLowerCase(Locale.ROOT) : "";
        if (!mode.isEmpty() && !mode.equals("adv") && !mode.equals("dis")) {
            return "Ошибка: третий параметр может быть только adv или dis.\n\n" + usage();
        }

        Player player = PlayerRead.findByTelegramId(telegramId);
        if (player == null || player.character == null) {
            return "У вас ещё нет персонажа. Создайте его командой /character";
        }

        // ОДИН бросок (или два при adv/dis) — и он же и решает результат, и показывается игроку
        int first = dice.d20();
        int roll = first;
        String rolls = "";
        if (!mode.isEmpty()) {
            int second = dice.d20();
            roll = mode.equals("adv") ? Math.max(first, second) : Math.min(first, second);
            rolls = (mode.equals("adv") ? "Преимущество" : "Помеха")
                    + ": выпало " + first + " и " + second + ", берём " + roll + "\n";
        }

        int score = stat.scoreOf(player.character);
        CheckResult result = new CheckResult(stat, roll, CheckResult.modifierOf(score), difficulty);
        return rolls + result.describe();
    }
}
