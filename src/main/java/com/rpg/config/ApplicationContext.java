package com.rpg.config;

import com.rpg.api.FallbackExceptionMapper;
import com.rpg.api.JsonbContextResolver;
import com.rpg.api.equipment.EquipmentInstaller;
import com.rpg.api.hero.HeroInstaller;
import com.rpg.api.lobby.LobbyInstaller;
import com.rpg.api.player.PlayerInstaller;
import com.rpg.api.session.SessionInstaller;
import com.rpg.domain.hero.HeroRegistry;
import com.rpg.infrastructure.equipment.StarterEquipmentCatalogue;
import com.rpg.infrastructure.game.GameRegistry;
import com.rpg.infrastructure.hero.StarterHeroCatalogue;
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
        HeroRegistry heroRegistry = new HeroRegistry();
        GameRegistry gameRegistry = new GameRegistry();

        new PlayerInstaller(playerRegistry, sessionRegistry).install(resourceConfig);
        new SessionInstaller(playerRegistry, sessionRegistry).install(resourceConfig);
        new HeroInstaller(playerRegistry, sessionRegistry, heroRegistry).install(resourceConfig);
        new EquipmentInstaller(StarterEquipmentCatalogue.create(), playerRegistry, sessionRegistry)
                .install(resourceConfig);
        new LobbyInstaller(playerRegistry, sessionRegistry, StarterHeroCatalogue.create(), gameRegistry)
                .install(resourceConfig);
        resourceConfig.register(new FallbackExceptionMapper());
        resourceConfig.register(new JsonbContextResolver());

        return resourceConfig;
    }
}