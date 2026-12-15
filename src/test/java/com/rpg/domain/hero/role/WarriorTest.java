package com.rpg.domain.hero.role;

import com.rpg.domain.item.ArmorCategory;
import com.rpg.domain.item.WeaponCategory;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.jupiter.params.provider.EnumSource.Mode.EXCLUDE;

class WarriorTest {
    private final Warrior warrior = new Warrior();

    @ParameterizedTest
    @EnumSource(value = WeaponCategory.class, names = {"SWORD", "AXE", "MACE", "DAGGER", "STAFF"})
    void canEquip_permittedWeapon_isTrue(WeaponCategory weapon) {
        assertThat(warrior.canEquip(weapon)).isTrue();
    }

    @ParameterizedTest
    @EnumSource(value = WeaponCategory.class, names = {"SWORD", "AXE", "MACE", "DAGGER", "STAFF"}, mode = EXCLUDE)
    void canEquip_otherWeapon_isFalse(WeaponCategory weapon) {
        assertThat(warrior.canEquip(weapon)).isFalse();
    }

    @ParameterizedTest
    @EnumSource(value = ArmorCategory.class, names = {"LEATHER", "CHAINMAIL"})
    void canEquip_permittedArmor_isTrue(ArmorCategory armor) {
        assertThat(warrior.canEquip(armor)).isTrue();
    }
}
