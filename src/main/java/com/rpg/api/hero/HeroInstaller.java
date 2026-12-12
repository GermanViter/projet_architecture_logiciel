package com.rpg.api.hero;

import com.rpg.api.equipment.EquipmentNotFoundExceptionMapper;
import com.rpg.application.hero.AddItemToInventoryUseCase;
import com.rpg.application.hero.ListHeroesUseCase;
import com.rpg.application.session.ConnectedPlayerFinder;
import com.rpg.domain.hero.HeroRepository;
import com.rpg.domain.item.EquipmentRepository;
import com.rpg.domain.player.PlayerRepository;
import com.rpg.domain.session.SessionRepository;
import org.glassfish.hk2.utilities.binding.AbstractBinder;
import org.glassfish.jersey.server.ResourceConfig;

public final class HeroInstaller {
    private final HeroRepository heroes;
    private final EquipmentRepository equipment;
    private final PlayerRepository players;
    private final SessionRepository sessions;

    public HeroInstaller(HeroRepository heroes, EquipmentRepository equipment,
                         PlayerRepository players, SessionRepository sessions) {
        this.heroes = heroes;
        this.equipment = equipment;
        this.players = players;
        this.sessions = sessions;
    }

    public void install(ResourceConfig config) {
        ConnectedPlayerFinder connectedPlayers = new ConnectedPlayerFinder(sessions, players);
        ListHeroesUseCase listHeroes = new ListHeroesUseCase(connectedPlayers, heroes);
        AddItemToInventoryUseCase addItemToInventory = new AddItemToInventoryUseCase(
                connectedPlayers, heroes, equipment);

        config.register(new AbstractBinder() {
            @Override
            protected void configure() {
                bind(listHeroes).to(ListHeroesUseCase.class);
                bind(addItemToInventory).to(AddItemToInventoryUseCase.class);
            }
        });
        config.register(HeroResource.class);
        config.register(HeroInventoryResource.class);
        config.register(new HeroNotFoundExceptionMapper());
        config.register(new CharacterNameNotValidExceptionMapper());
        config.register(new InventoryFullExceptionMapper());
        config.register(new EquipmentNotFoundExceptionMapper());
        config.register(new ValidationExceptionMapper());
    }
}
