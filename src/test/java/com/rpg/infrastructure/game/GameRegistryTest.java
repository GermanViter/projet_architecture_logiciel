package com.rpg.infrastructure.game;

import com.rpg.domain.game.Game;
import com.rpg.domain.game.GameId;
import org.junit.jupiter.api.Test;

import static com.google.common.truth.Truth.assertThat;
import static com.rpg.domain.game.fixtures.GameFixture.aGame;

class GameRegistryTest {

    private final GameRegistry registry = new GameRegistry();

    @Test
    void findById_idRebuiltFromItsValue_returnsTheGame() {
        Game game = aGame();
        registry.addGame(game);

        assertThat(registry.findById(GameId.of(game.id().getValue()))).hasValue(game);
    }

    @Test
    void findById_unknownId_returnsEmpty() {
        registry.addGame(aGame());

        assertThat(registry.findById(GameId.generate())).isEmpty();
    }
}
