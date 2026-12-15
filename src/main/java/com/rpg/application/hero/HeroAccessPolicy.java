package com.rpg.application.hero;

import com.rpg.domain.game.GameRepository;
import com.rpg.domain.hero.Hero;
import com.rpg.domain.hero.HeroId;
import com.rpg.domain.hero.exceptions.HeroNotOwnedByPlayerException;
import com.rpg.domain.lobby.LobbyRepository;
import com.rpg.domain.player.Pseudonym;

final class HeroAccessPolicy {
    private final LobbyRepository lobbies;
    private final GameRepository games;

    HeroAccessPolicy(LobbyRepository lobbies, GameRepository games) {
        this.lobbies = lobbies;
        this.games = games;
    }

    void ensureCanActOn(Pseudonym player, Hero hero) {
        if (!hero.isOwnedBy(player.getValue()) && !playsHeroInALobbyOrGame(player, hero.id())) {
            throw new HeroNotOwnedByPlayerException();
        }
    }

    private boolean playsHeroInALobbyOrGame(Pseudonym player, HeroId heroId) {
        return hasSelectedInALobby(player, heroId) || playsInAGame(player, heroId);
    }

    private boolean hasSelectedInALobby(Pseudonym player, HeroId heroId) {
        return lobbies.findAll().stream()
                .anyMatch(lobby -> lobby.hasPlayerSelectedHero(player, heroId));
    }

    private boolean playsInAGame(Pseudonym player, HeroId heroId) {
        return games.findAll().stream()
                .anyMatch(game -> game.hasPlayerPlayingHero(player, heroId));
    }
}
