package com.rpg.application.equipment;

import com.rpg.domain.item.Equipment;
import com.rpg.domain.item.EquipmentId;
import com.rpg.domain.item.EquipmentRepository;
import com.rpg.infrastructure.equipment.StarterEquipmentCatalogue;
import org.junit.jupiter.api.Test;

import static com.google.common.truth.Truth.assertThat;

class EquipmentOutputTest {
    private final EquipmentRepository catalogue = StarterEquipmentCatalogue.create();

    @Test
    void from_longSword_containsItsCatalogueDetails() {
        EquipmentOutput output = EquipmentOutput.from(equipment("longsword"));

        assertThat(output).isEqualTo(new EquipmentOutput.WeaponOutput(
                "longsword", "Épée longue", "WEAPON", "1d8", "STRENGTH"));
    }

    @Test
    void from_chainMail_containsItsCatalogueDetailsAndNullAbility() {
        EquipmentOutput output = EquipmentOutput.from(equipment("chain-mail"));

        assertThat(output).isEqualTo(new EquipmentOutput.ArmorOutput(
                "chain-mail", "Armure de mailles", "ARMOR", "HEAVY", 16, null));
    }

    @Test
    void from_leatherArmor_containsItsDexterityBonus() {
        EquipmentOutput output = EquipmentOutput.from(equipment("leather-armor"));

        assertThat(output).isEqualTo(new EquipmentOutput.ArmorOutput(
                "leather-armor", "Armure de cuir", "ARMOR", "LIGHT", 11, "DEXTERITY"));
    }

    @Test
    void from_healingPotion_containsItsHealing() {
        EquipmentOutput output = EquipmentOutput.from(equipment("healing-potion"));

        assertThat(output).isEqualTo(new EquipmentOutput.PotionOutput(
                "healing-potion", "Potion de soin", "POTION", "2d4 + 2"));
    }

    private Equipment equipment(String id) {
        return catalogue.findById(new EquipmentId(id)).orElseThrow();
    }
}