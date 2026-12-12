package com.rpg.infrastructure.game;

import com.rpg.domain.game.Game;
import com.rpg.domain.game.GameId;
import com.rpg.domain.game.GameRepository;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public final class GameRegistry implements GameRepository {
    private final Map<GameId, Game> games = new ConcurrentHashMap<>();

    @Override
    public void addGame(Game game) {
        games.put(game.id(), game);
    }

    @Override
    public Optional<Game> findById(GameId id) {
        return Optional.ofNullable(games.get(id));
    }

    @Override
    public List<Game> findAll() {
        return List.copyOf(games.values());
    }
}
