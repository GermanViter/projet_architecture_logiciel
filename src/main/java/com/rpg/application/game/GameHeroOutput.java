package com.rpg.application.game;

import com.rpg.domain.game.ParticipantSnapshot;

public record GameHeroOutput(String id, String name, String playerId, int level, HitPointsOutput hitPoints) {

    public static GameHeroOutput from(ParticipantSnapshot participant) {
        return new GameHeroOutput(
                participant.heroId().getValue(),
                participant.heroName().getName(),
                participant.player().getValue(),
                participant.level(),
                new HitPointsOutput(participant.currentHp(), participant.maxHp()));
    }
}
