package com.rpg.domain.hero;

import com.rpg.domain.hero.exceptions.ClassRestrictionException;
import com.rpg.domain.item.Armor;
import com.rpg.domain.item.Weapon;
import com.rpg.domain.item.exceptions.ItemNotOwnedException;
import org.junit.jupiter.api.Test;

import static com.google.common.truth.Truth.assertThat;
import static com.rpg.domain.hero.fixtures.HeroFixture.aHero;
import static com.rpg.domain.hero.fixtures.HeroFixture.aHeroOwning;
import static com.rpg.domain.hero.fixtures.HeroFixture.aRangerOwning;
import static com.rpg.domain.item.fixtures.ArmorFixture.aChainMail;
import static com.rpg.domain.item.fixtures.ArmorFixture.aLeatherArmor;
import static com.rpg.domain.item.fixtures.WeaponFixture.aBow;
import static com.rpg.domain.item.fixtures.WeaponFixture.aDagger;
import static com.rpg.domain.item.fixtures.WeaponFixture.aLongsword;
import static org.junit.jupiter.api.Assertions.assertThrows;

class HeroTest {

    @Test
    void id_twoHeroesWithTheSameName_areDistinct() {
        Hero hero = aHero();
        Hero namesake = aHero();

        assertThat(hero.id()).isNotEqualTo(namesake.id());
    }

    @Test
    void id_heroTakingDamage_staysTheSame() {
        Hero hero = aHero();
        HeroId idBeforeDamage = hero.id();

        hero.takeDamage(hero.maxHp());

        assertThat(hero.id()).isEqualTo(idBeforeDamage);
    }

    @Test
    void equipWeapon_ownedWeaponAllowedByClass_isWorn() {
        Weapon dagger = aDagger();
        Hero hero = aHeroOwning(dagger);

        hero.equipWeapon(dagger);

        assertThat(hero.equippedWeapon()).hasValue(dagger);
    }

    @Test
    void equipWeapon_ownedWeaponAllowedByClass_staysInTheInventory() {
        Weapon dagger = aDagger();
        Hero hero = aHeroOwning(dagger);
        int inventorySizeBefore = hero.getInventorySize();

        hero.equipWeapon(dagger);

        assertThat(hero.hasItem(dagger)).isTrue();
        assertThat(hero.getInventorySize()).isEqualTo(inventorySizeBefore);
    }

    @Test
    void equipWeapon_anotherWeaponWorn_replacesIt() {
        Weapon longsword = aLongsword();
        Weapon dagger = aDagger();
        Hero hero = aHeroOwning(longsword, dagger);
        hero.equipWeapon(longsword);

        hero.equipWeapon(dagger);

        assertThat(hero.equippedWeapon()).hasValue(dagger);
    }

    @Test
    void equipWeapon_anotherWeaponWorn_keepsTheReplacedOneInTheInventoryOnce() {
        Weapon longsword = aLongsword();
        Weapon dagger = aDagger();
        Hero hero = aHeroOwning(longsword, dagger);
        hero.equipWeapon(longsword);
        int inventorySizeBefore = hero.getInventorySize();

        hero.equipWeapon(dagger);

        assertThat(hero.hasItem(longsword)).isTrue();
        assertThat(hero.getInventorySize()).isEqualTo(inventorySizeBefore);
    }

    @Test
    void equipWeapon_weaponAlreadyWorn_changesNothing() {
        Weapon dagger = aDagger();
        Hero hero = aHeroOwning(dagger);
        hero.equipWeapon(dagger);
        int inventorySizeBefore = hero.getInventorySize();

        hero.equipWeapon(dagger);

        assertThat(hero.equippedWeapon()).hasValue(dagger);
        assertThat(hero.getInventorySize()).isEqualTo(inventorySizeBefore);
    }

    @Test
    void equipWeapon_weaponNotOwned_isRefusedAndNothingIsWorn() {
        Hero hero = aHero();
        Weapon dagger = aDagger();

        assertThrows(ItemNotOwnedException.class, () -> hero.equipWeapon(dagger));

        assertThat(hero.equippedWeapon()).isEmpty();
    }

    @Test
    void equipWeapon_weaponForbiddenByClass_isRefusedAndKeepsTheWornWeapon() {
        Weapon longsword = aLongsword();
        Weapon bow = aBow();
        Hero hero = aHeroOwning(longsword, bow);
        hero.equipWeapon(longsword);

        assertThrows(ClassRestrictionException.class, () -> hero.equipWeapon(bow));

        assertThat(hero.equippedWeapon()).hasValue(longsword);
    }

    @Test
    void equipArmor_ownedArmorAllowedByClass_isWorn() {
        Armor leatherArmor = aLeatherArmor();
        Hero hero = aHeroOwning(leatherArmor);

        hero.equipArmor(leatherArmor);

        assertThat(hero.equippedArmor()).hasValue(leatherArmor);
    }

    @Test
    void equipArmor_ownedArmorAllowedByClass_staysInTheInventory() {
        Armor leatherArmor = aLeatherArmor();
        Hero hero = aHeroOwning(leatherArmor);
        int inventorySizeBefore = hero.getInventorySize();

        hero.equipArmor(leatherArmor);

        assertThat(hero.hasItem(leatherArmor)).isTrue();
        assertThat(hero.getInventorySize()).isEqualTo(inventorySizeBefore);
    }

    @Test
    void equipArmor_anotherArmorWorn_replacesIt() {
        Armor leatherArmor = aLeatherArmor();
        Armor chainMail = aChainMail();
        Hero hero = aHeroOwning(leatherArmor, chainMail);
        hero.equipArmor(leatherArmor);

        hero.equipArmor(chainMail);

        assertThat(hero.equippedArmor()).hasValue(chainMail);
    }

    @Test
    void equipArmor_anotherArmorWorn_keepsTheReplacedOneInTheInventoryOnce() {
        Armor leatherArmor = aLeatherArmor();
        Armor chainMail = aChainMail();
        Hero hero = aHeroOwning(leatherArmor, chainMail);
        hero.equipArmor(leatherArmor);
        int inventorySizeBefore = hero.getInventorySize();

        hero.equipArmor(chainMail);

        assertThat(hero.hasItem(leatherArmor)).isTrue();
        assertThat(hero.getInventorySize()).isEqualTo(inventorySizeBefore);
    }

    @Test
    void equipArmor_armorAlreadyWorn_changesNothing() {
        Armor leatherArmor = aLeatherArmor();
        Hero hero = aHeroOwning(leatherArmor);
        hero.equipArmor(leatherArmor);
        int inventorySizeBefore = hero.getInventorySize();

        hero.equipArmor(leatherArmor);

        assertThat(hero.equippedArmor()).hasValue(leatherArmor);
        assertThat(hero.getInventorySize()).isEqualTo(inventorySizeBefore);
    }

    @Test
    void equipArmor_armorNotOwned_isRefusedAndNothingIsWorn() {
        Hero hero = aHero();
        Armor leatherArmor = aLeatherArmor();

        assertThrows(ItemNotOwnedException.class, () -> hero.equipArmor(leatherArmor));

        assertThat(hero.equippedArmor()).isEmpty();
    }

    @Test
    void equipArmor_armorForbiddenByClass_isRefusedAndKeepsTheWornArmor() {
        Armor leatherArmor = aLeatherArmor();
        Armor chainMail = aChainMail();
        Hero ranger = aRangerOwning(leatherArmor, chainMail);
        ranger.equipArmor(leatherArmor);

        assertThrows(ClassRestrictionException.class, () -> ranger.equipArmor(chainMail));

        assertThat(ranger.equippedArmor()).hasValue(leatherArmor);
    }

    @Test
    void equip_weapon_isWornAsTheWeapon() {
        Weapon dagger = aDagger();
        Hero hero = aHeroOwning(dagger);

        hero.equip(dagger);

        assertThat(hero.equippedWeapon()).hasValue(dagger);
    }

    @Test
    void equip_armor_isWornAsTheArmor() {
        Armor leatherArmor = aLeatherArmor();
        Hero hero = aHeroOwning(leatherArmor);

        hero.equip(leatherArmor);

        assertThat(hero.equippedArmor()).hasValue(leatherArmor);
    }

    @Test
    void equip_itemNotOwned_isRefused() {
        Hero hero = aHero();
        Weapon dagger = aDagger();

        assertThrows(ItemNotOwnedException.class, () -> hero.equip(dagger));
    }

    @Test
    void equip_itemForbiddenByClass_isRefused() {
        Weapon bow = aBow();
        Hero hero = aHeroOwning(bow);

        assertThrows(ClassRestrictionException.class, () -> hero.equip(bow));
    }
}
