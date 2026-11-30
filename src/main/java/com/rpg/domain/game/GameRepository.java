package com.rpg.domain.game;

import java.util.Optional;

public interface GameRepository {
    void addGame(Game game);
    Optional<Game> findById(GameId id);
}
