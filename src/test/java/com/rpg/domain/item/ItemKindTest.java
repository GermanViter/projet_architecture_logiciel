package com.rpg.domain.item;

import org.junit.jupiter.api.Test;

import static com.google.common.truth.Truth.assertThat;
import static com.rpg.domain.item.fixtures.ArmorFixture.aChainMail;
import static com.rpg.domain.item.fixtures.ArmorFixture.aLeatherArmor;
import static com.rpg.domain.item.fixtures.WeaponFixture.aDagger;
import static com.rpg.domain.item.fixtures.WeaponFixture.aLongsword;

class ItemKindTest {
    private static final ItemName ANOTHER_SWORD_NAME = new ItemName("Épée longue");
    private static final ItemName ANOTHER_CHAIN_MAIL_NAME = new ItemName("Armure de mailles");

    @Test
    void isSameKindAs_weaponOfSameCategoryWithAnotherName_returnsTrue() {
        Weapon otherSword = new Weapon(ANOTHER_SWORD_NAME, WeaponCategory.SWORD);

        assertThat(aLongsword().isSameKindAs(otherSword)).isTrue();
    }

    @Test
    void isSameKindAs_weaponOfAnotherCategory_returnsFalse() {
        assertThat(aLongsword().isSameKindAs(aDagger())).isFalse();
    }

    @Test
    void isSameKindAs_armorOfSameCategoryWithAnotherName_returnsTrue() {
        Armor otherChainMail = new Armor(ANOTHER_CHAIN_MAIL_NAME, ArmorCategory.CHAINMAIL);

        assertThat(aChainMail().isSameKindAs(otherChainMail)).isTrue();
    }

    @Test
    void isSameKindAs_armorOfAnotherCategory_returnsFalse() {
        assertThat(aChainMail().isSameKindAs(aLeatherArmor())).isFalse();
    }

    @Test
    void isSameKindAs_weaponComparedToArmor_returnsFalse() {
        assertThat(aLongsword().isSameKindAs(aChainMail())).isFalse();
    }

    @Test
    void isSameKindAs_twoHealingPotions_returnsTrue() {
        assertThat(new HealingPotion().isSameKindAs(new HealingPotion())).isTrue();
    }

    @Test
    void isSameKindAs_potionComparedToWeapon_returnsFalse() {
        assertThat(new HealingPotion().isSameKindAs(aLongsword())).isFalse();
    }
}
