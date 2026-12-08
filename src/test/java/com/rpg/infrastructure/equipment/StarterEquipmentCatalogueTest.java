package com.rpg.infrastructure.equipment;

import com.rpg.domain.item.EquipmentId;
import org.junit.jupiter.api.Test;

import static com.google.common.truth.Truth.assertThat;

class StarterEquipmentCatalogueTest {
    @Test
    void create_catalogueContainsAllNineEquipmentIds() {
        var catalogue = StarterEquipmentCatalogue.create();

        assertThat(catalogue.findAll().stream().map(equipment -> equipment.id().value()).toList())
                .containsExactly("longsword", "axe", "mace", "dagger", "bow", "staff",
                        "leather-armor", "chain-mail", "healing-potion")
                .inOrder();
    }

    @Test
    void findById_unknownId_isEmpty() {
        assertThat(StarterEquipmentCatalogue.create().findById(new EquipmentId("unknown"))).isEmpty();
    }
}