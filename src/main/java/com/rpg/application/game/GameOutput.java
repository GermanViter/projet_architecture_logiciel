package com.rpg.application.game;

import com.rpg.domain.game.Game;
import com.rpg.domain.game.GameSnapshot;
import com.rpg.domain.hero.HeroId;

import java.util.List;

public record GameOutput(String id, String lobbyId, String mode, String state, String winnerHeroId,
                         List<GameHeroOutput> heroes) {

    public static GameOutput from(Game game) {
        GameSnapshot snapshot = game.snapshot();
        return new GameOutput(
                snapshot.id().getValue(),
                snapshot.lobbyId().getValue(),
                snapshot.mode().name(),
                snapshot.state().name(),
                snapshot.winner().map(HeroId::getValue).orElse(null),
                snapshot.participants().stream().map(GameHeroOutput::from).toList());
    }
}
