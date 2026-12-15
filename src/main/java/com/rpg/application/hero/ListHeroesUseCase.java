package com.rpg.application.hero;

import com.rpg.application.session.ConnectedPlayerFinder;
import com.rpg.domain.hero.HeroRepository;
import com.rpg.domain.player.Player;
import java.util.List;
import java.util.Locale;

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
                        hero.species().name(),
                        hero.role().getClass().getSimpleName().toUpperCase(Locale.ROOT)
                ))
                .toList();
    }
}