package com.rpg.domain.game.fixtures;

import com.rpg.domain.game.Game;
import com.rpg.domain.game.Participant;
import com.rpg.domain.hero.Hero;
import com.rpg.domain.lobby.LobbyId;

import java.util.List;

import static com.rpg.domain.hero.fixtures.HeroFixture.aHero;
import static com.rpg.domain.hero.fixtures.HeroFixture.anotherHero;
import static com.rpg.domain.player.fixtures.PseudonymFixture.aPseudonym;
import static com.rpg.domain.player.fixtures.PseudonymFixture.anotherPseudonym;

public final class GameFixture {
    public static final String LOBBY_ID = "a-lobby";

    private GameFixture() {}

    public static LobbyId aLobbyId() {
        return LobbyId.of(LOBBY_ID);
    }

    public static Participant aParticipant() {
        return new Participant(aPseudonym(), aHero());
    }

    public static Participant anotherParticipant() {
        return new Participant(anotherPseudonym(), anotherHero());
    }

    public static Game aGame() {
        return aGameBetween(aHero(), anotherHero());
    }

    public static Game aGameBetween(Hero hero, Hero opponent) {
        return Game.startedFrom(aLobbyId(), List.of(
                new Participant(aPseudonym(), hero),
                new Participant(anotherPseudonym(), opponent)));
    }
}
