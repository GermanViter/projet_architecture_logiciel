package com.rpg.domain.item.fixtures;

import com.rpg.domain.item.Armor;
import com.rpg.domain.item.ArmorCategory;
import com.rpg.domain.item.ItemName;

public final class ArmorFixture {
    public static final String LEATHER_ARMOR_NAME = "Leather armor";
    public static final String CHAIN_MAIL_NAME = "Chain mail";

    private ArmorFixture() {}

    public static Armor aLeatherArmor() {
        return new Armor(new ItemName(LEATHER_ARMOR_NAME), ArmorCategory.LEATHER);
    }

    public static Armor aChainMail() {
        return new Armor(new ItemName(CHAIN_MAIL_NAME), ArmorCategory.CHAINMAIL);
    }
}
