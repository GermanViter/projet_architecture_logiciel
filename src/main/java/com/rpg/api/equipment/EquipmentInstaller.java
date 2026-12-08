package com.rpg.api.equipment;

import com.rpg.application.equipment.GetEquipmentCatalogueUseCase;
import com.rpg.application.equipment.GetEquipmentDetailsUseCase;
import com.rpg.application.session.ConnectedPlayerFinder;
import com.rpg.domain.item.EquipmentRepository;
import com.rpg.domain.player.PlayerRepository;
import com.rpg.domain.session.SessionRepository;
import org.glassfish.hk2.utilities.binding.AbstractBinder;
import org.glassfish.jersey.server.ResourceConfig;

public final class EquipmentInstaller {
    private final EquipmentRepository equipment;
    private final PlayerRepository players;
    private final SessionRepository sessions;

    public EquipmentInstaller(EquipmentRepository equipment, PlayerRepository players, SessionRepository sessions) {
        this.equipment = equipment;
        this.players = players;
        this.sessions = sessions;
    }

    public void install(ResourceConfig config) {
        ConnectedPlayerFinder connectedPlayers = new ConnectedPlayerFinder(sessions, players);
        GetEquipmentCatalogueUseCase getEquipmentCatalogue = new GetEquipmentCatalogueUseCase(
                connectedPlayers, equipment);
        GetEquipmentDetailsUseCase getEquipmentDetails = new GetEquipmentDetailsUseCase(
                connectedPlayers, equipment);

        config.register(new AbstractBinder() {
            @Override
            protected void configure() {
                bind(getEquipmentCatalogue).to(GetEquipmentCatalogueUseCase.class);
                bind(getEquipmentDetails).to(GetEquipmentDetailsUseCase.class);
            }
        });
        config.register(EquipmentResource.class);
        config.register(new EquipmentNotFoundExceptionMapper());
    }
}