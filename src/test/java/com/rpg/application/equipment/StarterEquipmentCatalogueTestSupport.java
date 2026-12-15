package com.rpg.application.equipment;

import com.rpg.domain.item.Equipment;
import com.rpg.domain.item.EquipmentId;
import com.rpg.infrastructure.equipment.StarterEquipmentCatalogue;

final class StarterEquipmentCatalogueTestSupport {
    private StarterEquipmentCatalogueTestSupport() {}

    static Equipment chainMail() {
        return StarterEquipmentCatalogue.create().findById(new EquipmentId("chain-mail")).orElseThrow();
    }
}