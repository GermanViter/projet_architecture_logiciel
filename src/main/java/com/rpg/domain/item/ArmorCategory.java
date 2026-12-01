package com.rpg.domain.item;

public enum ArmorCategory {
    NONE(10, true),
    LEATHER(11, true),
    CHAINMAIL(16, false);

    private final int baseProtection;
    private final boolean allowsDexterityBonus;

    ArmorCategory(int baseProtection, boolean allowsDexterityBonus) {
        this.baseProtection = baseProtection;
        this.allowsDexterityBonus = allowsDexterityBonus;
    }

    public int baseProtection() {
        return baseProtection;
    }

    public boolean allowsDexterityBonus() {
        return allowsDexterityBonus;
    }

    public int armorClass(int dexterityModifier) {
        return allowsDexterityBonus ? baseProtection + dexterityModifier : baseProtection;
    }
}
