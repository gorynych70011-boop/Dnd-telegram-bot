package ru.dndbot.core;

/** Кому сообщить, что сюжетный бой закончился (так бой связан с кампанией, но не зависит от неё). */
public interface BattleListener {
    /**
     * Вызывается после того, как герой уже сохранён.
     * @return текст, который нужно дописать к концу боя (например, новая сцена), или "".
     */
    String onFinished(long userId, BattleOutcome outcome);
}
