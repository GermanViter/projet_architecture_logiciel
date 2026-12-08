package com.rpg.application.equipment;

import com.rpg.application.session.ConnectedPlayerFinder;
import com.rpg.domain.item.Equipment;
import com.rpg.domain.item.EquipmentId;
import com.rpg.domain.item.EquipmentRepository;
import com.rpg.domain.item.exceptions.EquipmentNotFoundException;

public final class GetEquipmentDetailsUseCase {
    private final ConnectedPlayerFinder connectedPlayers;
    private final EquipmentRepository equipment;

    public GetEquipmentDetailsUseCase(ConnectedPlayerFinder connectedPlayers, EquipmentRepository equipment) {
        this.connectedPlayers = connectedPlayers;
        this.equipment = equipment;
    }

    public EquipmentOutput execute(GetEquipmentDetailsCommand command) {
        ensurePlayerIsAuthenticated(command.token());
        Equipment entry = equipment.findById(new EquipmentId(command.equipmentId()))
                .orElseThrow(EquipmentNotFoundException::new);
        return EquipmentOutput.from(entry);
    }

    private void ensurePlayerIsAuthenticated(String token) {
        connectedPlayers.find(token);
    }
}