package com.rpg.domain.hero.role;

import com.rpg.domain.item.ArmorCategory;
import com.rpg.domain.item.WeaponCategory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.jupiter.params.provider.EnumSource.Mode.EXCLUDE;

class RangerTest {
    private final Ranger ranger = new Ranger();

    @ParameterizedTest
    @EnumSource(value = WeaponCategory.class, names = {"BOW", "DAGGER", "SWORD"})
    void canEquip_permittedWeapon_isTrue(WeaponCategory weapon) {
        assertThat(ranger.canEquip(weapon)).isTrue();
    }

    @ParameterizedTest
    @EnumSource(value = WeaponCategory.class, names = {"BOW", "DAGGER", "SWORD"}, mode = EXCLUDE)
    void canEquip_otherWeapon_isFalse(WeaponCategory weapon) {
        assertThat(ranger.canEquip(weapon)).isFalse();
    }

    @Test
    void canEquip_leatherArmor_isTrue() {
        assertThat(ranger.canEquip(ArmorCategory.LEATHER)).isTrue();
    }

    @Test
    void canEquip_chainMail_isFalse() {
        assertThat(ranger.canEquip(ArmorCategory.CHAINMAIL)).isFalse();
    }
}
