package com.rpg.domain.game;

import com.rpg.domain.hero.Hero;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static com.google.common.truth.Truth.assertThat;
import static com.rpg.domain.game.fixtures.GameFixture.aGame;
import static com.rpg.domain.game.fixtures.GameFixture.aGameBetween;
import static com.rpg.domain.game.fixtures.GameFixture.aLobbyId;
import static com.rpg.domain.game.fixtures.GameFixture.aParticipant;
import static com.rpg.domain.game.fixtures.GameFixture.anotherParticipant;
import static com.rpg.domain.hero.fixtures.HeroFixture.aHero;
import static com.rpg.domain.hero.fixtures.HeroFixture.anotherHero;
import static com.rpg.domain.player.fixtures.PseudonymFixture.aPseudonym;

class GameTest {

    @Test
    void startedFrom_lobby_remembersThatLobby() {
        Game game = Game.startedFrom(aLobbyId(), List.of(aParticipant(), anotherParticipant()));

        assertThat(game.snapshot().lobbyId()).isEqualTo(aLobbyId());
    }

    @Test
    void startedFrom_newGame_isAFreeForAllInProgress() {
        GameSnapshot snapshot = aGame().snapshot();

        assertThat(snapshot.mode()).isEqualTo(GameMode.FREE_FOR_ALL);
        assertThat(snapshot.state()).isEqualTo(GameState.IN_PROGRESS);
    }

    @Test
    void startedFrom_newGame_hasNoWinner() {
        Game game = aGame();

        assertThat(game.snapshot().winner()).isEmpty();
    }

    @Test
    void startedFrom_sameParticipantsTwice_givesDistinctIds() {
        List<Participant> participants = List.of(aParticipant(), anotherParticipant());

        Game firstGame = Game.startedFrom(aLobbyId(), participants);
        Game secondGame = Game.startedFrom(aLobbyId(), participants);

        assertThat(firstGame.id()).isNotEqualTo(secondGame.id());
    }

    @Test
    void startedFrom_participantsChangedAfterwards_keepsTheSameParticipants() {
        Participant participant = aParticipant();
        Participant opponent = anotherParticipant();
        List<Participant> participants = new ArrayList<>(List.of(participant, opponent));
        Game game = Game.startedFrom(aLobbyId(), participants);

        participants.clear();

        assertThat(game.snapshot().participants())
                .containsExactly(participant.snapshot(), opponent.snapshot())
                .inOrder();
    }

    @Test
    void hasPlayerPlayingHero_playerWithThatHero_isTrue() {
        Hero hero = aHero();
        Game game = aGameBetween(hero, anotherHero());

        boolean playing = game.hasPlayerPlayingHero(aPseudonym(), hero.id());

        assertThat(playing).isTrue();
    }

    @Test
    void hasPlayerPlayingHero_heroOfAnotherParticipant_isFalse() {
        Hero opponentHero = anotherHero();
        Game game = aGameBetween(aHero(), opponentHero);

        boolean playing = game.hasPlayerPlayingHero(aPseudonym(), opponentHero.id());

        assertThat(playing).isFalse();
    }

    @Test
    void hasPlayerPlayingHero_heroNotInTheGame_isFalse() {
        Game game = aGame();
        Hero heroOutsideTheGame = aHero();

        boolean playing = game.hasPlayerPlayingHero(aPseudonym(), heroOutsideTheGame.id());

        assertThat(playing).isFalse();
    }
}
