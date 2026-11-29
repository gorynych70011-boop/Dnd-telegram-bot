package ru.dndbot.core;

import java.util.Optional;

public interface PlayerRepository {
    Optional<Player> find(long userId);

    void save(Player player);
}
