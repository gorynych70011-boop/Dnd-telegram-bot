package ru.dndbot.game;

import ru.dndbot.core.Player;
import ru.dndbot.core.PlayerRepository;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/** Хранилище игроков в памяти — тестам не нужны файлы. */
class InMemoryPlayers implements PlayerRepository {
    private final Map<Long, Player> data = new HashMap<>();

    @Override
    public Optional<Player> find(long userId) {
        return Optional.ofNullable(data.get(userId));
    }

    @Override
    public void save(Player player) {
        data.put(player.telegramId, player);
    }
}
