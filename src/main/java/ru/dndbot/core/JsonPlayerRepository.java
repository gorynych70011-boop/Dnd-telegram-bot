package ru.dndbot.core;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import java.util.Optional;

public class JsonPlayerRepository implements PlayerRepository {
    private final Path dir;

    public JsonPlayerRepository(Path dir) {
        this.dir = dir;
    }

    @Override
    public Optional<Player> find(long userId) {
        try {
            return Optional.ofNullable(PlayerRead.findByTelegramId(userId, dir));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @Override
    public void save(Player player) {
        try {
            Player.save(player, dir);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
