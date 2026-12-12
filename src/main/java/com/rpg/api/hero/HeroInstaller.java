package com.rpg.api.hero;

import com.rpg.application.hero.ListHeroesUseCase;
import com.rpg.application.session.ConnectedPlayerFinder;
import com.rpg.domain.hero.HeroRepository;
import com.rpg.domain.player.PlayerRepository;
import com.rpg.domain.session.SessionRepository;
import org.glassfish.hk2.utilities.binding.AbstractBinder;
import org.glassfish.jersey.server.ResourceConfig;

public final class HeroInstaller {
    private final PlayerRepository players;
    private final SessionRepository sessions;
    private final HeroRepository heroes;

    public HeroInstaller(PlayerRepository players, SessionRepository sessions, HeroRepository heroes) {
        this.players = players;
        this.sessions = sessions;
        this.heroes = heroes;
    }

    public void install(ResourceConfig config) {
        ConnectedPlayerFinder connectedPlayers = new ConnectedPlayerFinder(sessions, players);
        ListHeroesUseCase listHeroes = new ListHeroesUseCase(connectedPlayers, heroes);

        config.register(new AbstractBinder() {
            @Override
            protected void configure() {
                bind(listHeroes).to(ListHeroesUseCase.class);
            }
        });
        config.register(HeroResource.class);
        config.register(new HeroNotFoundExceptionMapper());
        config.register(new CharacterNameNotValidExceptionMapper());
    }
}