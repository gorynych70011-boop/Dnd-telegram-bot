package ru.dndbot.command;

import ru.dndbot.core.Fight;

public class ActionCommand implements Command {
    private final Fight fight;

    public ActionCommand(Fight fight) {
        this.fight = fight;
    }

    @Override
    public String name() { return "action"; }

    @Override
    public String shortDescription() { return "действие в бою"; }

    @Override
    public String usage() {
        return "Действие в бою\n" +
                "/action — показать, что можно использовать\n" +
                "/action use <название> — использовать предмет (зелье, еду)\n\n" +
                "Пример: /action use Зелье силы";
    }

    @Override
    public String execute(String args, long telegramId) {
        String arg = args == null ? "" : args.trim();
        if (arg.isEmpty()) {
            return fight.actionMenu(telegramId);
        }
        if (arg.toLowerCase().startsWith("use")) {
            String itemName = arg.substring(3).trim();
            if (itemName.isEmpty()) {
                return "Укажите название предмета. Пример: /action use Зелье силы";
            }
            return fight.useItem(itemName, telegramId);
        }
        return "Неизвестное действие. Напишите /action, чтобы посмотреть список.";
    }
}
