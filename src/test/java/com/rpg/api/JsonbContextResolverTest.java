package com.rpg.api;

import com.rpg.application.game.GameOutput;
import jakarta.json.bind.Jsonb;
import org.junit.jupiter.api.Test;

import static com.google.common.truth.Truth.assertThat;
import static com.rpg.domain.game.fixtures.GameFixture.aGame;

class JsonbContextResolverTest {
    private static final String NULL_WINNER = "\"winnerHeroId\":null";

    @Test
    void getContext_gameWithoutAWinner_writesTheWinnerAsNull() {
        Jsonb jsonb = new JsonbContextResolver().getContext(GameOutput.class);

        String json = jsonb.toJson(GameOutput.from(aGame()));

        assertThat(json).contains(NULL_WINNER);
    }
}
