package com.rpg.config;

import com.rpg.api.FallbackExceptionMapper;
import com.rpg.api.JsonbContextResolver;
import com.rpg.api.equipment.EquipmentInstaller;
import com.rpg.api.hero.HeroInstaller;
import com.rpg.api.lobby.LobbyInstaller;
import com.rpg.api.player.PlayerInstaller;
import com.rpg.api.session.SessionInstaller;
import com.rpg.domain.dice.DiceRoller;
import com.rpg.domain.dice.RandomDiceRoller;
import com.rpg.domain.hero.HeroRegistry;
import com.rpg.infrastructure.equipment.StarterEquipmentCatalogue;
import com.rpg.infrastructure.game.GameRegistry;
import com.rpg.infrastructure.hero.CombinedHeroRepository;
import com.rpg.infrastructure.hero.StarterHeroCatalogue;
import com.rpg.infrastructure.lobby.LobbyRegistry;
import com.rpg.infrastructure.player.PlayerRegistry;
import com.rpg.infrastructure.session.SessionRegistry;
import org.glassfish.jersey.server.ResourceConfig;
import org.glassfish.jersey.server.ServerProperties;

public final class ApplicationContext {

    private ApplicationContext() {}

    public static ResourceConfig createResourceConfig() {
        ResourceConfig resourceConfig =
                new ResourceConfig().property(ServerProperties.BV_SEND_ERROR_IN_RESPONSE, true);

        PlayerRegistry playerRegistry = new PlayerRegistry();
        SessionRegistry sessionRegistry = new SessionRegistry();
        GameRegistry gameRegistry = new GameRegistry();
        LobbyRegistry lobbyRegistry = new LobbyRegistry();
        var heroCatalogue = StarterHeroCatalogue.create();
        var equipmentCatalogue = StarterEquipmentCatalogue.create();
        HeroRegistry heroRegistry = new HeroRegistry();
        var allHeroes = new CombinedHeroRepository(heroCatalogue, heroRegistry);
        DiceRoller diceRoller = new RandomDiceRoller();
        new PlayerInstaller(playerRegistry, sessionRegistry).install(resourceConfig);
        new SessionInstaller(playerRegistry, sessionRegistry).install(resourceConfig);
        new EquipmentInstaller(equipmentCatalogue, playerRegistry, sessionRegistry)
                .install(resourceConfig);
        new HeroInstaller(allHeroes, heroRegistry, equipmentCatalogue, playerRegistry, sessionRegistry,
                lobbyRegistry, gameRegistry, diceRoller)
                .install(resourceConfig);
        new LobbyInstaller(playerRegistry, sessionRegistry, allHeroes, gameRegistry, lobbyRegistry)
                .install(resourceConfig);
        resourceConfig.register(new FallbackExceptionMapper());
        resourceConfig.register(new JsonbContextResolver());

        return resourceConfig;
    }
}