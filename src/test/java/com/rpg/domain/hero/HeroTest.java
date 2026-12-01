package com.rpg.domain.hero;

import com.rpg.domain.dice.DiceRoller;
import com.rpg.domain.hero.characteristics.Characteristic;
import com.rpg.domain.hero.exceptions.ClassRestrictionException;
import com.rpg.domain.hero.exceptions.HeroOutOfCombatException;
import com.rpg.domain.hero.exceptions.InvalidTargetException;
import com.rpg.domain.hero.exceptions.TargetOutOfCombatException;
import com.rpg.domain.item.Armor;
import com.rpg.domain.item.Weapon;
import com.rpg.domain.item.exceptions.ItemNotOwnedException;
import org.junit.jupiter.api.Test;

import static com.google.common.truth.Truth.assertThat;
import static com.rpg.domain.dice.fixtures.StubDiceRoller.D20;
import static com.rpg.domain.dice.fixtures.StubDiceRoller.D4;
import static com.rpg.domain.dice.fixtures.StubDiceRoller.D8;
import static com.rpg.domain.dice.fixtures.StubDiceRoller.rolling;
import static com.rpg.domain.hero.fixtures.HeroFixture.AVERAGE_SCORE;
import static com.rpg.domain.hero.fixtures.HeroFixture.HIGH_DEXTERITY;
import static com.rpg.domain.hero.fixtures.HeroFixture.HIGH_STRENGTH;
import static com.rpg.domain.hero.fixtures.HeroFixture.LOW_DEXTERITY;
import static com.rpg.domain.hero.fixtures.HeroFixture.aHero;
import static com.rpg.domain.hero.fixtures.HeroFixture.aHeroOwning;
import static com.rpg.domain.hero.fixtures.HeroFixture.aHeroWithDexterity;
import static com.rpg.domain.hero.fixtures.HeroFixture.aHeroWithDexterityWearing;
import static com.rpg.domain.hero.fixtures.HeroFixture.aHeroWithDexterityWielding;
import static com.rpg.domain.hero.fixtures.HeroFixture.aHeroWithStrength;
import static com.rpg.domain.hero.fixtures.HeroFixture.aHeroWithStrengthWielding;
import static com.rpg.domain.hero.fixtures.HeroFixture.aHeroWithoutCharacteristics;
import static com.rpg.domain.hero.fixtures.HeroFixture.aRangerOwning;
import static com.rpg.domain.hero.fixtures.HeroFixture.aRangerWithDexterityWearing;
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
    private static final int NO_HIT_POINTS = 0;
    private static final int NO_DAMAGE = 0;
    private static final int MINIMUM_SCORE = Characteristic.minimumCreationValue();
    private static final int NATURAL_ONE = 1;
    private static final int NATURAL_TWENTY = 20;
    private static final int STORY_NATURAL_ROLL = 14;
    private static final int STORY_ATTACK_TOTAL = 19;
    private static final int STORY_TARGET_DEXTERITY = 16;
    private static final int STORY_TARGET_ARMOR_CLASS = 14;
    private static final int STORY_TARGET_HIT_POINTS_LEFT = 6;
    private static final int STORY_DAMAGE_ROLL = 5;
    private static final int STORY_DAMAGE = 8;
    private static final boolean TARGET_DEFEATED = true;
    private static final int ROLL_REACHING_STORY_ARMOR_CLASS = 9;
    private static final int SECOND_DAMAGE_ROLL = 2;
    private static final int CRITICAL_DAMAGE = 10;
    private static final int HIT_POINTS_LEFT_AFTER_STORY_HIT = 4;
    private static final int FOUR_SIDED_DAMAGE_ROLL = 3;
    private static final int STRONG_FISTS_DAMAGE = 6;
    private static final int NIMBLE_DAGGER_ATTACK_TOTAL = 18;
    private static final int NIMBLE_DAGGER_DAMAGE = 5;
    private static final int HIGHEST_NON_CRITICAL_ROLL = 19;
    private static final int LOWEST_DAMAGE_ROLL = 1;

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

    @Test
    void attack_storyExample_hitsForEightDamageAndDefeatsTheTarget() {
        Hero attacker = aStrongWarriorWithALongsword();
        Hero target = aNimbleRangerInLeather();
        target.takeDamage(target.maxHp() - STORY_TARGET_HIT_POINTS_LEFT);
        DiceRoller roller = rolling(D20, STORY_NATURAL_ROLL).andRolling(D8, STORY_DAMAGE_ROLL);

        AttackResult result = attacker.attack(target, roller);

        assertThat(result).isEqualTo(new AttackResult(STORY_NATURAL_ROLL, STORY_ATTACK_TOTAL,
                STORY_TARGET_ARMOR_CLASS, AttackOutcome.HIT, STORY_DAMAGE, TARGET_DEFEATED));
        assertThat(target.currentHp()).isEqualTo(NO_HIT_POINTS);
    }

    @Test
    void attack_totalEqualToArmorClass_hits() {
        Hero attacker = aStrongWarriorWithALongsword();
        Hero target = aNimbleRangerInLeather();
        DiceRoller roller = rolling(D20, ROLL_REACHING_STORY_ARMOR_CLASS).andRolling(D8, STORY_DAMAGE_ROLL);

        AttackResult result = attacker.attack(target, roller);

        assertThat(result.outcome()).isEqualTo(AttackOutcome.HIT);
    }

    @Test
    void attack_totalOneBelowArmorClass_misses() {
        Hero attacker = aStrongWarriorWithALongsword();
        Hero target = aNimbleRangerInLeather();
        DiceRoller roller = rolling(D20, ROLL_REACHING_STORY_ARMOR_CLASS - 1).andRolling(D8, STORY_DAMAGE_ROLL);

        AttackResult result = attacker.attack(target, roller);

        assertThat(result.outcome()).isEqualTo(AttackOutcome.MISS);
    }

    @Test
    void attack_miss_dealsNoDamage() {
        Hero attacker = aStrongWarriorWithALongsword();
        Hero target = aNimbleRangerInLeather();
        DiceRoller roller = rolling(D20, ROLL_REACHING_STORY_ARMOR_CLASS - 1).andRolling(D8, STORY_DAMAGE_ROLL);

        AttackResult result = attacker.attack(target, roller);

        assertThat(result.damage()).isEqualTo(NO_DAMAGE);
        assertThat(target.currentHp()).isEqualTo(target.maxHp());
    }

    @Test
    void attack_naturalOneWithTotalReachingArmorClass_isACriticalMissWithoutDamage() {
        Hero attacker = aStrongWarriorWithALongsword();
        Hero target = aHeroWithDexterity(MINIMUM_SCORE);
        DiceRoller roller = rolling(D20, NATURAL_ONE).andRolling(D8, STORY_DAMAGE_ROLL);

        AttackResult result = attacker.attack(target, roller);

        assertThat(result.attackTotal()).isAtLeast(result.targetArmorClass());
        assertThat(result.outcome()).isEqualTo(AttackOutcome.CRITICAL_MISS);
        assertThat(result.damage()).isEqualTo(NO_DAMAGE);
        assertThat(target.currentHp()).isEqualTo(target.maxHp());
    }

    @Test
    void attack_naturalTwenty_isACriticalHitDoublingTheDiceButNotTheModifier() {
        Hero attacker = aStrongWarriorWithALongsword();
        Hero target = aHero();
        DiceRoller roller = rolling(D20, NATURAL_TWENTY).andRolling(D8, STORY_DAMAGE_ROLL, SECOND_DAMAGE_ROLL);

        AttackResult result = attacker.attack(target, roller);

        assertThat(result.outcome()).isEqualTo(AttackOutcome.CRITICAL_HIT);
        assertThat(result.damage()).isEqualTo(CRITICAL_DAMAGE);
    }

    @Test
    void attack_hitLeavingHitPoints_woundsWithoutDefeatingTheTarget() {
        Hero attacker = aStrongWarriorWithALongsword();
        Hero target = aHero();
        DiceRoller roller = rolling(D20, STORY_NATURAL_ROLL).andRolling(D8, STORY_DAMAGE_ROLL);

        AttackResult result = attacker.attack(target, roller);

        assertThat(result.targetDefeated()).isFalse();
        assertThat(target.currentHp()).isEqualTo(HIT_POINTS_LEFT_AFTER_STORY_HIT);
    }

    @Test
    void attack_hitLeavingOneHitPoint_doesNotDefeatTheTarget() {
        Hero attacker = aStrongWarriorWithALongsword();
        Hero target = aHero();
        target.takeDamage(target.maxHp() - STORY_DAMAGE - LAST_HIT_POINT);
        DiceRoller roller = rolling(D20, STORY_NATURAL_ROLL).andRolling(D8, STORY_DAMAGE_ROLL);

        AttackResult result = attacker.attack(target, roller);

        assertThat(target.currentHp()).isEqualTo(LAST_HIT_POINT);
        assertThat(result.targetDefeated()).isFalse();
    }

    @Test
    void attack_attackerWithOneHitPointLeft_canStillAttack() {
        Hero attacker = aStrongWarriorWithALongsword();
        attacker.takeDamage(attacker.maxHp() - LAST_HIT_POINT);
        Hero target = aHero();
        DiceRoller roller = rolling(D20, STORY_NATURAL_ROLL).andRolling(D8, STORY_DAMAGE_ROLL);

        AttackResult result = attacker.attack(target, roller);

        assertThat(result.outcome()).isEqualTo(AttackOutcome.HIT);
    }

    @Test
    void attack_targetWithOneHitPointLeft_canStillBeAttacked() {
        Hero attacker = aStrongWarriorWithALongsword();
        Hero target = aHero();
        target.takeDamage(target.maxHp() - LAST_HIT_POINT);
        DiceRoller roller = rolling(D20, STORY_NATURAL_ROLL).andRolling(D8, STORY_DAMAGE_ROLL);

        AttackResult result = attacker.attack(target, roller);

        assertThat(result.targetDefeated()).isTrue();
    }

    @Test
    void attack_unarmed_usesAFourSidedDieAndStrength() {
        Hero attacker = aHeroWithStrength(HIGH_STRENGTH);
        Hero target = aHero();
        DiceRoller roller = rolling(D20, STORY_NATURAL_ROLL).andRolling(D4, FOUR_SIDED_DAMAGE_ROLL);

        AttackResult result = attacker.attack(target, roller);

        assertThat(result.attackTotal()).isEqualTo(STORY_ATTACK_TOTAL);
        assertThat(result.damage()).isEqualTo(STRONG_FISTS_DAMAGE);
    }

    @Test
    void attack_withADagger_usesDexterityForTheRollAndTheDamage() {
        Hero attacker = aHeroWithDexterityWielding(HIGH_DEXTERITY, aDagger());
        Hero target = aHero();
        DiceRoller roller = rolling(D20, STORY_NATURAL_ROLL).andRolling(D4, FOUR_SIDED_DAMAGE_ROLL);

        AttackResult result = attacker.attack(target, roller);

        assertThat(result.attackTotal()).isEqualTo(NIMBLE_DAGGER_ATTACK_TOTAL);
        assertThat(result.damage()).isEqualTo(NIMBLE_DAGGER_DAMAGE);
    }

    @Test
    void attack_hitWithAModifierLowerThanTheDamageRoll_dealsNoDamageInsteadOfHealing() {
        Hero attacker = aHeroWithStrength(MINIMUM_SCORE);
        Hero target = aHero();
        DiceRoller roller = rolling(D20, HIGHEST_NON_CRITICAL_ROLL).andRolling(D4, LOWEST_DAMAGE_ROLL);

        AttackResult result = attacker.attack(target, roller);

        assertThat(result.outcome()).isEqualTo(AttackOutcome.HIT);
        assertThat(result.damage()).isEqualTo(NO_DAMAGE);
        assertThat(target.currentHp()).isEqualTo(target.maxHp());
    }

    @Test
    void attack_criticalHitWithAModifierLowerThanTheDamageRolls_dealsNoDamageInsteadOfHealing() {
        Hero attacker = aHeroWithStrength(MINIMUM_SCORE);
        Hero target = aHero();
        DiceRoller roller = rolling(D20, NATURAL_TWENTY).andRolling(D4, LOWEST_DAMAGE_ROLL, LOWEST_DAMAGE_ROLL);

        AttackResult result = attacker.attack(target, roller);

        assertThat(result.damage()).isEqualTo(NO_DAMAGE);
        assertThat(target.currentHp()).isEqualTo(target.maxHp());
    }

    @Test
    void attack_attackerAtZeroHitPoints_isRefusedAndTheTargetKeepsItsHitPoints() {
        Hero attacker = aStrongWarriorWithALongsword();
        attacker.takeDamage(attacker.maxHp());
        Hero target = aHero();
        DiceRoller roller = aCriticalHitWithALongsword();

        assertThrows(HeroOutOfCombatException.class, () -> attacker.attack(target, roller));
        assertThat(target.currentHp()).isEqualTo(target.maxHp());
    }

    @Test
    void attack_targetAtZeroHitPoints_isRefused() {
        Hero attacker = aStrongWarriorWithALongsword();
        Hero target = aHero();
        target.takeDamage(target.maxHp());
        DiceRoller roller = aCriticalHitWithALongsword();

        assertThrows(TargetOutOfCombatException.class, () -> attacker.attack(target, roller));
    }

    @Test
    void attack_heroAttackingItself_isRefusedAndKeepsItsHitPoints() {
        Hero hero = aStrongWarriorWithALongsword();
        DiceRoller roller = aCriticalHitWithALongsword();

        assertThrows(InvalidTargetException.class, () -> hero.attack(hero, roller));
        assertThat(hero.currentHp()).isEqualTo(hero.maxHp());
    }

    @Test
    void attack_anotherHeroWithTheSameName_isAValidTarget() {
        Hero hero = aHero();
        Hero namesake = aHero();
        DiceRoller roller = rolling(D20, STORY_NATURAL_ROLL).andRolling(D4, FOUR_SIDED_DAMAGE_ROLL);

        AttackResult result = hero.attack(namesake, roller);

        assertThat(result.outcome()).isEqualTo(AttackOutcome.HIT);
    }

    @Test
    void attack_attackerAndTargetBothAtZeroHitPoints_isRefusedForTheAttackerFirst() {
        Hero attacker = aStrongWarriorWithALongsword();
        attacker.takeDamage(attacker.maxHp());
        Hero target = aHero();
        target.takeDamage(target.maxHp());
        DiceRoller roller = aCriticalHitWithALongsword();

        assertThrows(HeroOutOfCombatException.class, () -> attacker.attack(target, roller));
    }

    private static DiceRoller aCriticalHitWithALongsword() {
        return rolling(D20, NATURAL_TWENTY).andRolling(D8, STORY_DAMAGE_ROLL, SECOND_DAMAGE_ROLL);
    }

    private static Hero aStrongWarriorWithALongsword() {
        return aHeroWithStrengthWielding(HIGH_STRENGTH, aLongsword());
    }

    private static Hero aNimbleRangerInLeather() {
        return aRangerWithDexterityWearing(STORY_TARGET_DEXTERITY, aLeatherArmor());
    }
}
