package com.rpg.domain.hero;

import com.rpg.domain.hero.exceptions.ClassRestrictionException;
import com.rpg.domain.item.Armor;
import com.rpg.domain.item.Weapon;
import com.rpg.domain.item.exceptions.ItemNotOwnedException;
import org.junit.jupiter.api.Test;

import static com.google.common.truth.Truth.assertThat;
import static com.rpg.domain.hero.fixtures.HeroFixture.AVERAGE_SCORE;
import static com.rpg.domain.hero.fixtures.HeroFixture.HIGH_DEXTERITY;
import static com.rpg.domain.hero.fixtures.HeroFixture.LOW_DEXTERITY;
import static com.rpg.domain.hero.fixtures.HeroFixture.aHero;
import static com.rpg.domain.hero.fixtures.HeroFixture.aHeroOwning;
import static com.rpg.domain.hero.fixtures.HeroFixture.aHeroWithDexterity;
import static com.rpg.domain.hero.fixtures.HeroFixture.aHeroWithDexterityWearing;
import static com.rpg.domain.hero.fixtures.HeroFixture.aHeroWithoutCharacteristics;
import static com.rpg.domain.hero.fixtures.HeroFixture.aRangerOwning;
import static com.rpg.domain.item.fixtures.ArmorFixture.aChainMail;
import static com.rpg.domain.item.fixtures.ArmorFixture.aLeatherArmor;
import static com.rpg.domain.item.fixtures.WeaponFixture.aBow;
import static com.rpg.domain.item.fixtures.WeaponFixture.aDagger;
import static com.rpg.domain.item.fixtures.WeaponFixture.aLongsword;
import static org.junit.jupiter.api.Assertions.assertThrows;

class HeroTest {
    private static final int UNARMORED_WITH_LOW_DEXTERITY = 9;
    private static final int UNARMORED_WITH_HIGH_DEXTERITY = 12;
    private static final int UNARMORED_WITHOUT_DEXTERITY = 10;
    private static final int LEATHER_WITH_LOW_DEXTERITY = 10;
    private static final int LEATHER_WITH_AVERAGE_DEXTERITY = 11;
    private static final int LEATHER_WITH_HIGH_DEXTERITY = 13;
    private static final int CHAIN_MAIL_WITH_ANY_DEXTERITY = 16;
    private static final int LAST_HIT_POINT = 1;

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
    void unequipWeapon_weaponWorn_isNoLongerWorn() {
        Weapon dagger = aDagger();
        Hero hero = aHeroOwning(dagger);
        hero.equipWeapon(dagger);

        hero.unequipWeapon();

        assertThat(hero.equippedWeapon()).isEmpty();
    }

    @Test
    void unequipWeapon_weaponWorn_staysInTheInventory() {
        Weapon dagger = aDagger();
        Hero hero = aHeroOwning(dagger);
        hero.equipWeapon(dagger);
        int inventorySizeBefore = hero.getInventorySize();

        hero.unequipWeapon();

        assertThat(hero.hasItem(dagger)).isTrue();
        assertThat(hero.getInventorySize()).isEqualTo(inventorySizeBefore);
    }

    @Test
    void unequipWeapon_noWeaponWorn_changesNothing() {
        Hero hero = aHero();
        int inventorySizeBefore = hero.getInventorySize();

        hero.unequipWeapon();

        assertThat(hero.equippedWeapon()).isEmpty();
        assertThat(hero.getInventorySize()).isEqualTo(inventorySizeBefore);
    }

    @Test
    void unequipWeapon_armorWorn_keepsTheArmorWorn() {
        Weapon dagger = aDagger();
        Armor leatherArmor = aLeatherArmor();
        Hero hero = aHeroOwning(dagger, leatherArmor);
        hero.equipWeapon(dagger);
        hero.equipArmor(leatherArmor);

        hero.unequipWeapon();

        assertThat(hero.equippedArmor()).hasValue(leatherArmor);
    }

    @Test
    void equipWeapon_afterUnequipping_isWornAgain() {
        Weapon dagger = aDagger();
        Hero hero = aHeroOwning(dagger);
        hero.equipWeapon(dagger);
        hero.unequipWeapon();

        hero.equipWeapon(dagger);

        assertThat(hero.equippedWeapon()).hasValue(dagger);
    }

    @Test
    void unequipArmor_armorWorn_isNoLongerWorn() {
        Armor leatherArmor = aLeatherArmor();
        Hero hero = aHeroOwning(leatherArmor);
        hero.equipArmor(leatherArmor);

        hero.unequipArmor();

        assertThat(hero.equippedArmor()).isEmpty();
    }

    @Test
    void unequipArmor_armorWorn_staysInTheInventory() {
        Armor leatherArmor = aLeatherArmor();
        Hero hero = aHeroOwning(leatherArmor);
        hero.equipArmor(leatherArmor);
        int inventorySizeBefore = hero.getInventorySize();

        hero.unequipArmor();

        assertThat(hero.hasItem(leatherArmor)).isTrue();
        assertThat(hero.getInventorySize()).isEqualTo(inventorySizeBefore);
    }

    @Test
    void unequipArmor_noArmorWorn_changesNothing() {
        Hero hero = aHero();
        int inventorySizeBefore = hero.getInventorySize();

        hero.unequipArmor();

        assertThat(hero.equippedArmor()).isEmpty();
        assertThat(hero.getInventorySize()).isEqualTo(inventorySizeBefore);
    }

    @Test
    void unequipArmor_weaponWorn_keepsTheWeaponWorn() {
        Weapon dagger = aDagger();
        Armor leatherArmor = aLeatherArmor();
        Hero hero = aHeroOwning(dagger, leatherArmor);
        hero.equipWeapon(dagger);
        hero.equipArmor(leatherArmor);

        hero.unequipArmor();

        assertThat(hero.equippedWeapon()).hasValue(dagger);
    }

    @Test
    void unequipArmor_leatherArmorWorn_armorClassIsTheUnarmoredValue() {
        Hero hero = aHeroWithDexterityWearing(HIGH_DEXTERITY, aLeatherArmor());

        hero.unequipArmor();

        assertThat(hero.armorClass()).isEqualTo(UNARMORED_WITH_HIGH_DEXTERITY);
    }

    @Test
    void equipArmor_afterUnequipping_isWornAgain() {
        Armor leatherArmor = aLeatherArmor();
        Hero hero = aHeroOwning(leatherArmor);
        hero.equipArmor(leatherArmor);
        hero.unequipArmor();

        hero.equipArmor(leatherArmor);

        assertThat(hero.equippedArmor()).hasValue(leatherArmor);
    }

    @Test
    void unequipWeapon_heroWithOneHitPointLeft_isNoLongerWorn() {
        Weapon dagger = aDagger();
        Hero hero = aHeroOwning(dagger);
        hero.equipWeapon(dagger);
        hero.takeDamage(hero.maxHp() - LAST_HIT_POINT);

        hero.unequipWeapon();

        assertThat(hero.equippedWeapon()).isEmpty();
    }

    @Test
    void unequipArmor_heroWithOneHitPointLeft_isNoLongerWorn() {
        Armor leatherArmor = aLeatherArmor();
        Hero hero = aHeroOwning(leatherArmor);
        hero.equipArmor(leatherArmor);
        hero.takeDamage(hero.maxHp() - LAST_HIT_POINT);

        hero.unequipArmor();

        assertThat(hero.equippedArmor()).isEmpty();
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

    @Test
    void armorClass_noArmorWithLowDexterity_includesTheNegativeModifier() {
        Hero hero = aHeroWithDexterity(LOW_DEXTERITY);

        assertThat(hero.armorClass()).isEqualTo(UNARMORED_WITH_LOW_DEXTERITY);
    }

    @Test
    void armorClass_noArmorWithHighDexterity_includesThePositiveModifier() {
        Hero hero = aHeroWithDexterity(HIGH_DEXTERITY);

        assertThat(hero.armorClass()).isEqualTo(UNARMORED_WITH_HIGH_DEXTERITY);
    }

    @Test
    void armorClass_noArmorWithoutDexterity_countsNoModifier() {
        Hero hero = aHeroWithoutCharacteristics();

        assertThat(hero.armorClass()).isEqualTo(UNARMORED_WITHOUT_DEXTERITY);
    }

    @Test
    void armorClass_leatherArmorWithLowDexterity_includesTheNegativeModifier() {
        Hero hero = aHeroWithDexterityWearing(LOW_DEXTERITY, aLeatherArmor());

        assertThat(hero.armorClass()).isEqualTo(LEATHER_WITH_LOW_DEXTERITY);
    }

    @Test
    void armorClass_leatherArmorWithAverageDexterity_isTheLeatherBase() {
        Hero hero = aHeroWithDexterityWearing(AVERAGE_SCORE, aLeatherArmor());

        assertThat(hero.armorClass()).isEqualTo(LEATHER_WITH_AVERAGE_DEXTERITY);
    }

    @Test
    void armorClass_leatherArmorWithHighDexterity_includesThePositiveModifier() {
        Hero hero = aHeroWithDexterityWearing(HIGH_DEXTERITY, aLeatherArmor());

        assertThat(hero.armorClass()).isEqualTo(LEATHER_WITH_HIGH_DEXTERITY);
    }

    @Test
    void armorClass_chainMailWithLowDexterity_ignoresDexterity() {
        Hero hero = aHeroWithDexterityWearing(LOW_DEXTERITY, aChainMail());

        assertThat(hero.armorClass()).isEqualTo(CHAIN_MAIL_WITH_ANY_DEXTERITY);
    }

    @Test
    void armorClass_chainMailWithHighDexterity_ignoresDexterity() {
        Hero hero = aHeroWithDexterityWearing(HIGH_DEXTERITY, aChainMail());

        assertThat(hero.armorClass()).isEqualTo(CHAIN_MAIL_WITH_ANY_DEXTERITY);
    }
}
