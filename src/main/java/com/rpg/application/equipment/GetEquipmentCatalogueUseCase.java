package com.rpg.application.equipment;

import com.rpg.application.session.ConnectedPlayerFinder;
import com.rpg.domain.item.EquipmentRepository;

import java.util.List;

public final class GetEquipmentCatalogueUseCase {
    private final ConnectedPlayerFinder connectedPlayers;
    private final EquipmentRepository equipment;

    public GetEquipmentCatalogueUseCase(ConnectedPlayerFinder connectedPlayers, EquipmentRepository equipment) {
        this.connectedPlayers = connectedPlayers;
        this.equipment = equipment;
    }

    public List<EquipmentOutput> execute(GetEquipmentCatalogueCommand command) {
        connectedPlayers.find(command.token());
        return equipment.findAll().stream()
                .map(EquipmentOutput::from)
                .toList();
    }
}