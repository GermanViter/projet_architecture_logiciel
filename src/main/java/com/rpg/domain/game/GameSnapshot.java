package com.rpg.domain.game;

import com.rpg.domain.hero.HeroId;
import com.rpg.domain.lobby.LobbyId;

import java.util.List;
import java.util.Optional;

public record GameSnapshot(
        GameId id,
        LobbyId lobbyId,
        GameMode mode,
        GameState state,
        Optional<HeroId> winner,
        List<ParticipantSnapshot> participants
) {}
