package com.rpg.domain.item.fixtures;

import com.rpg.domain.item.ItemName;
import com.rpg.domain.item.Weapon;
import com.rpg.domain.item.WeaponCategory;

public final class WeaponFixture {
    public static final String LONGSWORD_NAME = "Longsword";
    public static final String DAGGER_NAME = "Dagger";
    public static final String BOW_NAME = "Bow";

    private WeaponFixture() {}

    public static Weapon aLongsword() {
        return new Weapon(new ItemName(LONGSWORD_NAME), WeaponCategory.SWORD);
    }

    public static Weapon aDagger() {
        return new Weapon(new ItemName(DAGGER_NAME), WeaponCategory.DAGGER);
    }

    public static Weapon aBow() {
        return new Weapon(new ItemName(BOW_NAME), WeaponCategory.BOW);
    }
}
