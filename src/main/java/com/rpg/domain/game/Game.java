package com.rpg.domain.game;

import com.rpg.domain.hero.HeroId;
import com.rpg.domain.lobby.LobbyId;
import com.rpg.domain.player.Pseudonym;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

public final class Game {
    private final GameId id;
    private final LobbyId lobbyId;
    private final GameMode mode;
    private final GameState state;
    private final List<Participant> participants;

    private Game(GameId id, LobbyId lobbyId, List<Participant> participants) {
        this.id = id;
        this.lobbyId = Objects.requireNonNull(lobbyId);
        this.mode = GameMode.FREE_FOR_ALL;
        this.state = GameState.IN_PROGRESS;
        this.participants = List.copyOf(participants);
    }

    public static Game startedFrom(LobbyId lobbyId, List<Participant> participants) {
        return new Game(GameId.generate(), lobbyId, participants);
    }

    public GameId id() {
        return id;
    }

    public boolean hasPlayerPlayingHero(Pseudonym player, HeroId heroId) {
        return participants.stream().anyMatch(participant -> participant.plays(player, heroId));
    }

    public GameSnapshot snapshot() {
        return new GameSnapshot(id, lobbyId, mode, state, Optional.empty(),
                participants.stream().map(Participant::snapshot).toList());
    }
}
