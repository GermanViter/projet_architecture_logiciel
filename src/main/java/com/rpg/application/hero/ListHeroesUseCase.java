package com.rpg.application.hero;

import com.rpg.application.session.ConnectedPlayerFinder;
import com.rpg.domain.hero.HeroRepository;
import com.rpg.domain.player.Player;
import java.util.Locale;
import java.util.List;

public final class ListHeroesUseCase {
    private final ConnectedPlayerFinder connectedPlayers;
    private final HeroRepository heroes;

    public ListHeroesUseCase(ConnectedPlayerFinder connectedPlayers, HeroRepository heroes) {
        this.connectedPlayers = connectedPlayers;
        this.heroes = heroes;
    }

    public List<HeroSummaryOutput> execute(ListHeroesCommand command) {
        Player requester = connectedPlayers.find(command.token());
        return heroes.findByOwnerId(requester.pseudonym().getValue()).stream()
                .map(hero -> HeroSummaryOutput.from(
                        hero,
                        "HUMAN",
                        hero.role().getClass().getSimpleName().toUpperCase(Locale.ROOT)
                ))
                .toList();
    }
}