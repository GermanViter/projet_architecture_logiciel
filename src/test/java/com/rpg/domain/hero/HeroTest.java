package com.rpg.domain.hero;

import com.rpg.domain.dice.Dice;
import com.rpg.domain.dice.DiceRoller;
import com.rpg.domain.hero.characteristics.Characteristic;
import com.rpg.domain.hero.characteristics.Characteristics;
import com.rpg.domain.hero.exceptions.ClassRestrictionException;
import com.rpg.domain.hero.exceptions.HeroOutOfCombatException;
import com.rpg.domain.hero.exceptions.InvalidTargetException;
import com.rpg.domain.hero.exceptions.TargetOutOfCombatException;
import com.rpg.domain.item.Armor;
import com.rpg.domain.item.HealingPotion;
import com.rpg.domain.item.Potion;
import com.rpg.domain.item.Weapon;
import com.rpg.domain.item.exceptions.ItemNotOwnedException;
import org.junit.jupiter.api.Test;

import static com.google.common.truth.Truth.assertThat;
import static com.rpg.domain.dice.fixtures.StubDiceRoller.D20;
import static com.rpg.domain.dice.fixtures.StubDiceRoller.D4;
import static com.rpg.domain.dice.fixtures.StubDiceRoller.D8;
import static com.rpg.domain.dice.fixtures.StubDiceRoller.rolling;
import static com.rpg.domain.hero.fixtures.HeroFixture.AVERAGE_SCORE;
import static com.rpg.domain.hero.fixtures.HeroFixture.EVEN_SCORE_AT_BOUNDARY;
import static com.rpg.domain.hero.fixtures.HeroFixture.EXPECTED_TOTAL_XP_AFTER_CAP;
import static com.rpg.domain.hero.fixtures.HeroFixture.EXTRA_XP_AT_MAX_LEVEL;
import static com.rpg.domain.hero.fixtures.HeroFixture.HIGH_STRENGTH;
import static com.rpg.domain.hero.fixtures.HeroFixture.JUST_BELOW_LEVEL_FIVE_XP;
import static com.rpg.domain.hero.fixtures.HeroFixture.JUST_BELOW_LEVEL_FOUR_XP;
import static com.rpg.domain.hero.fixtures.HeroFixture.JUST_BELOW_LEVEL_THREE_XP;
import static com.rpg.domain.hero.fixtures.HeroFixture.JUST_BELOW_LEVEL_TWO_XP;
import static com.rpg.domain.hero.fixtures.HeroFixture.LEVEL_FIVE;
import static com.rpg.domain.hero.fixtures.HeroFixture.LEVEL_FIVE_XP;
import static com.rpg.domain.hero.fixtures.HeroFixture.LEVEL_FOUR;
import static com.rpg.domain.hero.fixtures.HeroFixture.LEVEL_FOUR_XP;
import static com.rpg.domain.hero.fixtures.HeroFixture.LEVEL_ONE;
import static com.rpg.domain.hero.fixtures.HeroFixture.LEVEL_THREE;
import static com.rpg.domain.hero.fixtures.HeroFixture.LEVEL_THREE_XP;
import static com.rpg.domain.hero.fixtures.HeroFixture.LEVEL_TWO;
import static com.rpg.domain.hero.fixtures.HeroFixture.LEVEL_TWO_XP;
import static com.rpg.domain.hero.fixtures.HeroFixture.NEGATIVE_XP;
import static com.rpg.domain.hero.fixtures.HeroFixture.ZERO_XP;
import static com.rpg.domain.hero.fixtures.HeroFixture.aHero;
import static com.rpg.domain.hero.fixtures.HeroFixture.aHeroWithDexterity;
import static com.rpg.domain.hero.fixtures.HeroFixture.aHeroWithDexterityWearing;
import static com.rpg.domain.hero.fixtures.HeroFixture.aHeroWithStrength;
import static com.rpg.domain.hero.fixtures.HeroFixture.aHeroWithStrengthAndDexterity;
import static com.rpg.domain.hero.fixtures.HeroFixture.aMage;
import static com.rpg.domain.hero.fixtures.HeroFixture.anotherHero;
import static com.rpg.domain.item.fixtures.ArmorFixture.aChainMail;
import static com.rpg.domain.item.fixtures.ArmorFixture.aLeatherArmor;
import static com.rpg.domain.item.fixtures.WeaponFixture.aDagger;
import static com.rpg.domain.item.fixtures.WeaponFixture.aLongsword;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static com.rpg.domain.hero.fixtures.HeroFixture.EXPECTED_KILL_XP;

class HeroTest {
    private static final int FULL_DAMAGE_ROLL = 8;
    private static final int FOUR_SIDED_DAMAGE_ROLL = 4;
    private static final int STORY_NATURAL_ROLL = 13;
    private static final int STORY_DAMAGE_ROLL = 6;
    private static final int CRITICAL_MISS_ROLL = 1;
    private static final int CRITICAL_HIT_ROLL = 20;
    private static final int LOW_ROLL = 2;
    private static final int LAST_HIT_POINT = 1;
    private static final int DAMAGE_TAKEN = 3;
    private static final int SMALL_HEAL_ROLL = 3;
    private static final int INITIAL_INVENTORY_COUNT = 2;
    private static final int ONE_ITEM_ADDED = 1;
    private static final int ZERO_ITEMS = 0;
    private static final int DEXTERITY_BONUS = 3;
    private static final int STRENGTH_BONUS = 3;
    private static final int CHAINMAIL_AC = 16;
    private static final int LEATHER_AC = 11;
    private static final int MIN_LEVEL_UP_HP_GAIN = 1;
    private static final int HP_GAIN_DIVISOR = 2;


    private Potion aPotion() {
        return new Potion(new Dice(1, 4, 0), "Minor Potion");
    }

    private HealingPotion aHealingPotion() {
        return new HealingPotion();
    }

    @Test
    void create_withoutExplicitEquipment_hasInitialEquipmentFromRole() {
        Hero hero = aHero();

        assertThat(hero.getInventorySize()).isEqualTo(INITIAL_INVENTORY_COUNT);
        assertThat(hero.equippedWeapon()).isEmpty();
        assertThat(hero.equippedArmor()).isEmpty();
    }

    @Test
    void addItem_whenHeroHasSpace_addsItemToInventory() {
        Hero hero = aHero();
        Weapon sword = aLongsword();

        hero.addItem(sword);

        assertThat(hero.hasItem(sword)).isTrue();
        assertThat(hero.getInventorySize()).isEqualTo(INITIAL_INVENTORY_COUNT + ONE_ITEM_ADDED);
    }

    @Test
    void equip_ownedCompatibleWeapon_equipsWeapon() {
        Hero hero = aHero();
        Weapon sword = aLongsword();
        hero.addItem(sword);

        hero.equip(sword);

        assertThat(hero.equippedWeapon()).isPresent();
    }

    @Test
    void equip_unownedWeapon_throwsItemNotOwnedException() {
        Hero hero = aHero();
        Weapon unownedSword = aLongsword();

        assertThrows(ItemNotOwnedException.class, () -> hero.equip(unownedSword));
        assertThat(hero.equippedWeapon()).isEmpty();
    }

    @Test
    void equip_weaponRestrictedByClass_throwsClassRestrictionException() {
        Hero mage = aMage();
        Weapon sword = aLongsword();
        mage.addItem(sword);

        assertThrows(ClassRestrictionException.class, () -> mage.equip(sword));
        assertThat(mage.equippedWeapon()).isEmpty();
    }

    @Test
    void equip_ownedCompatibleArmor_equipsArmor() {
        Hero hero = aHero();
        Armor chainmail = aChainMail();
        hero.addItem(chainmail);

        hero.equip(chainmail);

        assertThat(hero.equippedArmor()).isPresent();
    }

    @Test
    void equip_unownedArmor_throwsItemNotOwnedException() {
        Hero hero = aHero();
        Armor unownedArmor = aChainMail();

        assertThrows(ItemNotOwnedException.class, () -> hero.equip(unownedArmor));
        assertThat(hero.equippedArmor()).isEmpty();
    }

    @Test
    void equip_armorRestrictedByClass_throwsClassRestrictionException() {
        Hero mage = aMage();
        Armor chainmail = aChainMail();
        mage.addItem(chainmail);

        assertThrows(ClassRestrictionException.class, () -> mage.equip(chainmail));
        assertThat(mage.equippedArmor()).isEmpty();
    }

    @Test
    void unequipWeapon_whenWeaponEquipped_removesEquippedWeapon() {
        Hero hero = aHero();
        Weapon sword = aLongsword();
        hero.addItem(sword);
        hero.equip(sword);

        hero.unequipWeapon();

        assertThat(hero.equippedWeapon()).isEmpty();
    }

    @Test
    void unequipArmor_whenArmorEquipped_removesEquippedArmor() {
        Hero hero = aHero();
        Armor armor = aChainMail();
        hero.addItem(armor);
        hero.equip(armor);

        hero.unequipArmor();

        assertThat(hero.equippedArmor()).isEmpty();
    }

    @Test
    void use_ownedPotion_healsHeroAndConsumesPotion() {
        Hero hero = aHero();
        hero.takeDamage(FULL_DAMAGE_ROLL);
        int hpBeforePotion = hero.currentHp();
        Potion potion = aPotion();
        hero.addItem(potion);

        hero.use(potion, rolling(D4, SMALL_HEAL_ROLL));

        assertThat(hero.currentHp()).isEqualTo(hpBeforePotion + SMALL_HEAL_ROLL);
        assertThat(hero.hasItem(potion)).isFalse();
        assertThat(hero.getInventorySize()).isEqualTo(INITIAL_INVENTORY_COUNT);
    }

    @Test
    void use_unownedPotion_throwsItemNotOwnedException() {
        Hero hero = aHero();
        Potion unownedPotion = aPotion();

        assertThrows(ItemNotOwnedException.class, () -> hero.use(unownedPotion, rolling(D4, SMALL_HEAL_ROLL)));
    }

    @Test
    void use_healingPotionWhenDamaged_healsUpToMaxHpAndConsumesPotion() {
        Hero hero = aHero();
        hero.takeDamage(FULL_DAMAGE_ROLL);
        int hpBeforePotion = hero.currentHp();
        HealingPotion potion = aHealingPotion();
        hero.addItem(potion);

        int healed = hero.use(potion, rolling(D4, SMALL_HEAL_ROLL, SMALL_HEAL_ROLL));

        assertThat(healed).isEqualTo(hero.maxHp() - hpBeforePotion);
        assertThat(hero.currentHp()).isEqualTo(hero.maxHp());
        assertThat(hero.hasItem(potion)).isFalse();
    }

    @Test
    void use_healingPotionWhenAtFullHp_healsZeroAndConsumesPotion() {
        Hero hero = aHero();
        HealingPotion potion = aHealingPotion();
        hero.addItem(potion);

        int healed = hero.use(potion, rolling(D4, SMALL_HEAL_ROLL, SMALL_HEAL_ROLL));

        assertThat(healed).isEqualTo(ZERO_ITEMS);
        assertThat(hero.currentHp()).isEqualTo(hero.maxHp());
        assertThat(hero.hasItem(potion)).isFalse();
    }

    @Test
    void armorClass_withoutArmor_equalsTenPlusDexterityModifier() {
        Hero hero = aHeroWithDexterity(EVEN_SCORE_AT_BOUNDARY);

        assertThat(hero.armorClass()).isEqualTo(AVERAGE_SCORE + DEXTERITY_BONUS);
    }

    @Test
    void armorClass_withChainmail_ignoresDexterityModifier() {
        Hero hero = aHeroWithDexterityWearing(EVEN_SCORE_AT_BOUNDARY, aChainMail());

        assertThat(hero.armorClass()).isEqualTo(CHAINMAIL_AC);
    }

    @Test
    void armorClass_withLeatherArmor_addsDexterityModifier() {
        Hero hero = aHeroWithDexterityWearing(EVEN_SCORE_AT_BOUNDARY, aLeatherArmor());

        assertThat(hero.armorClass()).isEqualTo(LEATHER_AC + DEXTERITY_BONUS);
    }

    @Test
    void maxHp_equalsBaseHpPlusConstitutionModifier() {
        Hero hero = aHero();

        assertThat(hero.maxHp()).isEqualTo(hero.role().baseHp()
                + hero.getCharacteristic(Characteristics.CONSTITUTION).map(Characteristic::modifier).orElse(ZERO_ITEMS));
    }

    @Test
    void attack_hittingTarget_dealsWeaponDamagePlusStrengthModifier() {
        Hero attacker = aHeroWithStrength(HIGH_STRENGTH);
        Weapon sword = aLongsword();
        attacker.addItem(sword);
        attacker.equip(sword);
        Hero target = anotherHero();
        int initialHp = target.currentHp();
        DiceRoller roller = rolling(D20, STORY_NATURAL_ROLL).andRolling(D8, STORY_DAMAGE_ROLL);

        AttackResult result = attacker.attack(target, roller);

        assertThat(result.outcome()).isEqualTo(AttackOutcome.HIT);
        assertThat(result.damage()).isEqualTo(STORY_DAMAGE_ROLL + STRENGTH_BONUS);
        assertThat(target.currentHp()).isEqualTo(initialHp - (STORY_DAMAGE_ROLL + STRENGTH_BONUS));
        assertThat(result.targetDefeated()).isFalse();
    }

    @Test
    void attack_missingTarget_dealsZeroDamage() {
        Hero attacker = aHero();
        Hero target = aHeroWithDexterityWearing(EVEN_SCORE_AT_BOUNDARY, aChainMail());
        int initialHp = target.currentHp();

        AttackResult result = attacker.attack(target, rolling(D20, LOW_ROLL));

        assertThat(result.outcome()).isEqualTo(AttackOutcome.MISS);
        assertThat(result.damage()).isEqualTo(ZERO_ITEMS);
        assertThat(target.currentHp()).isEqualTo(initialHp);
    }

    @Test
    void attack_criticalHit_rollsWeaponDamageTwicePlusModifier() {
        Hero attacker = aHeroWithStrength(HIGH_STRENGTH);
        Weapon sword = aLongsword();
        attacker.addItem(sword);
        attacker.equip(sword);
        Hero target = anotherHero();
        int initialHp = target.currentHp();
        DiceRoller roller = rolling(D20, CRITICAL_HIT_ROLL).andRolling(D8, FOUR_SIDED_DAMAGE_ROLL, FOUR_SIDED_DAMAGE_ROLL);

        AttackResult result = attacker.attack(target, roller);

        assertThat(result.outcome()).isEqualTo(AttackOutcome.CRITICAL_HIT);
        assertThat(result.damage()).isEqualTo(FOUR_SIDED_DAMAGE_ROLL + FOUR_SIDED_DAMAGE_ROLL + STRENGTH_BONUS);
        assertThat(target.currentHp()).isEqualTo(initialHp - (FOUR_SIDED_DAMAGE_ROLL + FOUR_SIDED_DAMAGE_ROLL + STRENGTH_BONUS));
    }

    @Test
    void attack_criticalMiss_alwaysMissesEvenWithHighModifier() {
        Hero attacker = aHeroWithStrength(HIGH_STRENGTH);
        Weapon sword = aLongsword();
        attacker.addItem(sword);
        attacker.equip(sword);
        Hero target = anotherHero();

        AttackResult result = attacker.attack(target, rolling(D20, CRITICAL_MISS_ROLL));

        assertThat(result.outcome()).isEqualTo(AttackOutcome.CRITICAL_MISS);
        assertThat(result.damage()).isEqualTo(ZERO_ITEMS);
    }

    @Test
    void attack_withoutEquippedWeapon_usesFists() {
        Hero attacker = aHeroWithStrength(HIGH_STRENGTH);
        Hero target = anotherHero();
        int initialHp = target.currentHp();
        DiceRoller roller = rolling(D20, STORY_NATURAL_ROLL).andRolling(D4, FOUR_SIDED_DAMAGE_ROLL);

        AttackResult result = attacker.attack(target, roller);

        assertThat(result.outcome()).isEqualTo(AttackOutcome.HIT);
        assertThat(result.damage()).isEqualTo(FOUR_SIDED_DAMAGE_ROLL + STRENGTH_BONUS);
        assertThat(target.currentHp()).isEqualTo(initialHp - (FOUR_SIDED_DAMAGE_ROLL + STRENGTH_BONUS));
    }

    @Test
    void attack_withDagger_usesDexterityModifier() {
        Hero attacker = aHeroWithStrengthAndDexterity(AVERAGE_SCORE, EVEN_SCORE_AT_BOUNDARY);
        Weapon dagger = aDagger();
        attacker.addItem(dagger);
        attacker.equip(dagger);
        Hero target = anotherHero();
        int initialHp = target.currentHp();
        DiceRoller roller = rolling(D20, STORY_NATURAL_ROLL).andRolling(D4, FOUR_SIDED_DAMAGE_ROLL);

        AttackResult result = attacker.attack(target, roller);

        assertThat(result.outcome()).isEqualTo(AttackOutcome.HIT);
        assertThat(result.damage()).isEqualTo(FOUR_SIDED_DAMAGE_ROLL + DEXTERITY_BONUS);
        assertThat(target.currentHp()).isEqualTo(initialHp - (FOUR_SIDED_DAMAGE_ROLL + DEXTERITY_BONUS));
    }

    @Test
    void attack_whenDamageExceedsRemainingHp_floorsTargetHpAtZeroAndMarksDefeated() {
        Hero attacker = aHeroWithStrength(HIGH_STRENGTH);
        Weapon sword = aLongsword();
        attacker.addItem(sword);
        attacker.equip(sword);
        Hero target = anotherHero();
        target.takeDamage(target.maxHp() - LAST_HIT_POINT);
        DiceRoller roller = rolling(D20, STORY_NATURAL_ROLL).andRolling(D8, STORY_DAMAGE_ROLL);

        AttackResult result = attacker.attack(target, roller);

        assertThat(target.currentHp()).isEqualTo(ZERO_ITEMS);
        assertThat(target.isDefeated()).isTrue();
        assertThat(result.targetDefeated()).isTrue();
    }

    @Test
    void attack_whenAttackerIsDefeated_throwsHeroOutOfCombatException() {
        Hero attacker = aHero();
        attacker.takeDamage(attacker.maxHp());
        Hero target = anotherHero();

        assertThrows(HeroOutOfCombatException.class,
                () -> attacker.attack(target, rolling(D20, STORY_NATURAL_ROLL).andRolling(D8, STORY_DAMAGE_ROLL)));
    }

    @Test
    void attack_whenTargetIsDefeated_throwsTargetOutOfCombatException() {
        Hero attacker = aHeroWithStrength(HIGH_STRENGTH);
        Hero target = anotherHero();
        target.takeDamage(target.maxHp());

        assertThrows(TargetOutOfCombatException.class,
                () -> attacker.attack(target, rolling(D20, STORY_NATURAL_ROLL).andRolling(D8, STORY_DAMAGE_ROLL)));
    }

    @Test
    void attack_targetingSelf_throwsInvalidTargetException() {
        Hero hero = aHeroWithStrength(HIGH_STRENGTH);

        assertThrows(InvalidTargetException.class,
                () -> hero.attack(hero, rolling(D20, STORY_NATURAL_ROLL).andRolling(D8, STORY_DAMAGE_ROLL)));
    }

    @Test
    void attack_defeatingTarget_awards300XpAndLevelsUpHeroWithUpdatedHp() {
        // Given
        Hero attacker = aHeroWithStrength(HIGH_STRENGTH);
        attacker.takeDamage(DAMAGE_TAKEN);
        int hpBeforeLevelUp = attacker.currentHp();
        int maxHpBeforeLevelUp = attacker.maxHp();
        Hero target = anotherHero();
        target.takeDamage(target.maxHp() - LAST_HIT_POINT);
        DiceRoller roller = rolling(D20, STORY_NATURAL_ROLL).andRolling(D4, FOUR_SIDED_DAMAGE_ROLL);

        // When
        AttackResult result = attacker.attack(target, roller);

        // Then
        int expectedHpGain = Math.max(MIN_LEVEL_UP_HP_GAIN, (attacker.role().baseHp() / HP_GAIN_DIVISOR)
                + attacker.getCharacteristic(Characteristics.CONSTITUTION)
                .map(Characteristic::modifier).orElse(ZERO_XP));
        assertThat(result.experienceGained()).isEqualTo(EXPECTED_KILL_XP);
        assertThat(attacker.experience()).isEqualTo(EXPECTED_KILL_XP);
        assertThat(attacker.level()).isEqualTo(LEVEL_TWO);
        assertThat(attacker.maxHp()).isEqualTo(maxHpBeforeLevelUp + expectedHpGain);
        assertThat(attacker.currentHp()).isEqualTo(hpBeforeLevelUp + expectedHpGain);
    }

    @Test
    void attack_notDefeatingTarget_awardsZeroXpAndKeepsLevel() {
        // Given
        Hero attacker = aHeroWithStrength(HIGH_STRENGTH);
        Weapon sword = aLongsword();
        attacker.addItem(sword);
        attacker.equip(sword);
        Hero target = anotherHero();
        DiceRoller roller = rolling(D20, STORY_NATURAL_ROLL).andRolling(D8, STORY_DAMAGE_ROLL);

        // When
        AttackResult result = attacker.attack(target, roller);

        // Then
        assertThat(result.experienceGained()).isEqualTo(ZERO_XP);
        assertThat(attacker.experience()).isEqualTo(ZERO_XP);
        assertThat(attacker.level()).isEqualTo(LEVEL_ONE);
    }

    @Test
    void gainExperience_zeroOrNegativeAmount_doesNotChangeExperienceOrLevel() {
        // Given
        Hero hero = aHero();

        // When
        hero.gainExperience(ZERO_XP);
        hero.gainExperience(NEGATIVE_XP);

        // Then
        assertThat(hero.experience()).isEqualTo(ZERO_XP);
        assertThat(hero.level()).isEqualTo(LEVEL_ONE);
    }

    @Test
    void gainExperience_justBelowEachThreshold_staysAtPreviousLevel() {
        // Given
        Hero hero = aHero();

        // When & Then
        hero.gainExperience(JUST_BELOW_LEVEL_TWO_XP);
        assertThat(hero.level()).isEqualTo(LEVEL_ONE);

        hero.gainExperience(JUST_BELOW_LEVEL_THREE_XP - JUST_BELOW_LEVEL_TWO_XP);
        assertThat(hero.level()).isEqualTo(LEVEL_TWO);

        hero.gainExperience(JUST_BELOW_LEVEL_FOUR_XP - JUST_BELOW_LEVEL_THREE_XP);
        assertThat(hero.level()).isEqualTo(LEVEL_THREE);

        hero.gainExperience(JUST_BELOW_LEVEL_FIVE_XP - JUST_BELOW_LEVEL_FOUR_XP);
        assertThat(hero.level()).isEqualTo(LEVEL_FOUR);
    }

    @Test
    void gainExperience_atEachThresholdUpToFiveAndBeyond_levelsUpAndCapsAtFive() {
        // Given
        Hero hero = aHero();

        // When & Then
        hero.gainExperience(LEVEL_TWO_XP);
        assertThat(hero.level()).isEqualTo(LEVEL_TWO);

        hero.gainExperience(LEVEL_THREE_XP - LEVEL_TWO_XP);
        assertThat(hero.level()).isEqualTo(LEVEL_THREE);

        hero.gainExperience(LEVEL_FOUR_XP - LEVEL_THREE_XP);
        assertThat(hero.level()).isEqualTo(LEVEL_FOUR);

        hero.gainExperience(LEVEL_FIVE_XP - LEVEL_FOUR_XP);
        assertThat(hero.level()).isEqualTo(LEVEL_FIVE);

        hero.gainExperience(EXTRA_XP_AT_MAX_LEVEL);
        assertThat(hero.level()).isEqualTo(LEVEL_FIVE);
        assertThat(hero.experience()).isEqualTo(EXPECTED_TOTAL_XP_AFTER_CAP);
    }
}