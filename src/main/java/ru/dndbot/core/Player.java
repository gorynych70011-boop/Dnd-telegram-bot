package ru.dndbot.core;

import com.google.gson.Gson;
import ru.dndbot.game.Progress;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class Player {
    public static final int XP_PER_LEVEL = 100;

    public long telegramId;
    public Character character;
    public Inventory inventory;
    public int level;
    public int xp;
    public Progress progress;   // null — кампания ещё не начата

    private static final Gson GSON = new Gson();

    public Player(long telegramId, Character character) {
        this.telegramId = telegramId;
        this.character = character;
        this.inventory = new Inventory();
        this.level = 1;
    }


    void normalize() {
        if (inventory == null) {
            inventory = new Inventory();
        }
        if (level <= 0) {
            level = 1;
        }
        if (character != null) {
            character.normalize();
        }
    }

    public static void save(Player player) throws IOException {
        save(player, Path.of("players"));
    }

    // Сохраняем в папку players/
    public static void save(Player player, Path dir) throws IOException {
        if (!Files.exists(dir)) {
            Files.createDirectories(dir); // Создаем папку, если её нет
        }

        Path file = dir.resolve(player.telegramId + ".json");
        Files.writeString(file, GSON.toJson(player));
        System.out.println("Персонаж сохранен в: " + file.toAbsolutePath()); // Для отладки
    }
}
