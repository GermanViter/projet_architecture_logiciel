package com.rpg.application.equipment;

import com.rpg.domain.item.Armor;
import com.rpg.domain.item.ArmorCategory;
import com.rpg.domain.item.Equipment;
import com.rpg.domain.item.HealingPotion;
import com.rpg.domain.item.Item;
import com.rpg.domain.item.Weapon;

public interface EquipmentOutput {
    String id();

    String name();

    String type();

    static EquipmentOutput from(Equipment equipment) {
        Item item = equipment.item();
        if (item instanceof Weapon weapon) {
            return new WeaponOutput(equipment.id().value(), weapon.getName(), "WEAPON",
                    weapon.getDamage().toString(), weapon.getCharacteristic().name());
        }
        if (item instanceof Armor armor) {
            return new ArmorOutput(equipment.id().value(), armor.getName(), "ARMOR",
                    armorCategory(armor.getCategory()), armor.getCategory().baseProtection(),
                    armor.getCategory().allowsDexterityBonus() ? "DEXTERITY" : null);
        }
        if (item instanceof HealingPotion potion) {
            return new PotionOutput(equipment.id().value(), potion.getName(), "POTION",
                    potion.getHealing().toString());
        }
        throw new IllegalArgumentException("Unsupported equipment type.");
    }

    private static String armorCategory(ArmorCategory category) {
        return switch (category) {
            case LEATHER -> "LIGHT";
            case CHAINMAIL -> "HEAVY";
            case NONE -> throw new IllegalArgumentException("Armor without protection is not catalogue equipment.");
        };
    }

    record WeaponOutput(String id, String name, String type, String damageDie, String ability)
            implements EquipmentOutput {}

    record ArmorOutput(String id, String name, String type, String category, int baseArmorClass,
                       String ability) implements EquipmentOutput {}

    record PotionOutput(String id, String name, String type, String healing) implements EquipmentOutput {}
}