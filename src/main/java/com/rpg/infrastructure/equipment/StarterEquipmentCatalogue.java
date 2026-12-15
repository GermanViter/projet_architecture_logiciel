package com.rpg.infrastructure.equipment;

import com.rpg.domain.item.Armor;
import com.rpg.domain.item.ArmorCategory;
import com.rpg.domain.item.Equipment;
import com.rpg.domain.item.EquipmentId;
import com.rpg.domain.item.EquipmentRepository;
import com.rpg.domain.item.HealingPotion;
import com.rpg.domain.item.Item;
import com.rpg.domain.item.ItemName;
import com.rpg.domain.item.Weapon;
import com.rpg.domain.item.WeaponCategory;

import java.util.List;

public final class StarterEquipmentCatalogue {
    private StarterEquipmentCatalogue() {}

    public static EquipmentRepository create() {
        return new EquipmentRegistry(List.of(
                equipment("longsword", new Weapon(new ItemName("Épée longue"), WeaponCategory.SWORD)),
                equipment("axe", new Weapon(new ItemName("Hache"), WeaponCategory.AXE)),
                equipment("mace", new Weapon(new ItemName("Masse"), WeaponCategory.MACE)),
                equipment("dagger", new Weapon(new ItemName("Dague"), WeaponCategory.DAGGER)),
                equipment("bow", new Weapon(new ItemName("Arc"), WeaponCategory.BOW)),
                equipment("staff", new Weapon(new ItemName("Bâton"), WeaponCategory.STAFF)),
                equipment("leather-armor", new Armor(
                        new ItemName("Armure de cuir"), ArmorCategory.LEATHER)),
                equipment("chain-mail", new Armor(
                        new ItemName("Armure de mailles"), ArmorCategory.CHAINMAIL)),
                equipment("healing-potion", new HealingPotion(new ItemName("Potion de soin")))
        ));
    }

    private static Equipment equipment(String id, Item item) {
        return new Equipment(new EquipmentId(id), item);
    }
}