package com.rpg.application.game;

import com.rpg.domain.game.Game;
import com.rpg.domain.game.GameMode;
import com.rpg.domain.game.GameState;
import com.rpg.domain.hero.Hero;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.google.common.truth.Truth.assertThat;
import static com.rpg.domain.game.fixtures.GameFixture.LOBBY_ID;
import static com.rpg.domain.game.fixtures.GameFixture.aGameBetween;
import static com.rpg.domain.hero.fixtures.HeroFixture.HERO_NAME;
import static com.rpg.domain.hero.fixtures.HeroFixture.MAX_HIT_POINTS;
import static com.rpg.domain.hero.fixtures.HeroFixture.OTHER_HERO_NAME;
import static com.rpg.domain.hero.fixtures.HeroFixture.STARTING_LEVEL;
import static com.rpg.domain.hero.fixtures.HeroFixture.aHero;
import static com.rpg.domain.hero.fixtures.HeroFixture.anotherHero;
import static com.rpg.domain.player.fixtures.PseudonymFixture.OTHER_VALUE;
import static com.rpg.domain.player.fixtures.PseudonymFixture.VALID_VALUE;

class GameOutputTest {
    private static final int ONE_DAMAGE = 1;
    private static final HitPointsOutput FULL_HIT_POINTS =
            new HitPointsOutput(MAX_HIT_POINTS, MAX_HIT_POINTS);

    @Test
    void from_newGame_describesTheGameAndItsHeroesAtFullHitPoints() {
        Hero hero = aHero();
        Hero opponent = anotherHero();
        Game game = aGameBetween(hero, opponent);

        GameOutput output = GameOutput.from(game);

        assertThat(output).isEqualTo(new GameOutput(
                game.id().getValue(),
                LOBBY_ID,
                GameMode.FREE_FOR_ALL.name(),
                GameState.IN_PROGRESS.name(),
                null,
                List.of(
                        new GameHeroOutput(hero.id().getValue(), HERO_NAME, VALID_VALUE,
                                STARTING_LEVEL, FULL_HIT_POINTS),
                        new GameHeroOutput(opponent.id().getValue(), OTHER_HERO_NAME, OTHER_VALUE,
                                STARTING_LEVEL, FULL_HIT_POINTS))));
    }

    @Test
    void from_heroWoundedDuringTheGame_showsCurrentBelowMaximum() {
        Hero woundedHero = aHero();
        Game game = aGameBetween(woundedHero, anotherHero());
        woundedHero.takeDamage(ONE_DAMAGE);

        GameOutput output = GameOutput.from(game);

        assertThat(output.heroes().getFirst().hitPoints())
                .isEqualTo(new HitPointsOutput(MAX_HIT_POINTS - ONE_DAMAGE, MAX_HIT_POINTS));
    }
}
