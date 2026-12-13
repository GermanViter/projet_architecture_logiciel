package com.rpg.domain.hero;

import com.rpg.domain.dice.Dice;
import com.rpg.domain.dice.DiceRoller;
import com.rpg.domain.hero.characteristics.Characteristic;
import com.rpg.domain.hero.characteristics.Characteristics;
import com.rpg.domain.hero.exceptions.ClassRestrictionException;
import com.rpg.domain.hero.exceptions.HeroOutOfCombatException;
import com.rpg.domain.hero.exceptions.InvalidTargetException;
import com.rpg.domain.hero.exceptions.TargetOutOfCombatException;
import com.rpg.domain.hero.role.CharacterRole;
import com.rpg.domain.hero.role.Mage;
import com.rpg.domain.hero.role.Warrior;
import com.rpg.domain.item.Armor;
import com.rpg.domain.item.ArmorCategory;
import com.rpg.domain.item.HealingPotion;
import com.rpg.domain.item.ItemName;
import com.rpg.domain.item.Potion;
import com.rpg.domain.item.Weapon;
import com.rpg.domain.item.WeaponCategory;
import com.rpg.domain.item.exceptions.ItemNotOwnedException;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.google.common.truth.Truth.assertThat;
import static com.rpg.domain.dice.fixtures.StubDiceRoller.D20;
import static com.rpg.domain.dice.fixtures.StubDiceRoller.D4;
import static com.rpg.domain.dice.fixtures.StubDiceRoller.D8;
import static com.rpg.domain.dice.fixtures.StubDiceRoller.rolling;
import static org.junit.jupiter.api.Assertions.assertThrows;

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
    private static final int HEAL_ROLL = 6;
    private static final int SMALL_HEAL_ROLL = 3;
    private static final int INITIAL_INVENTORY_COUNT = 2;
    private static final int ONE_ITEM_ADDED = 1;
    private static final int ZERO_ITEMS = 0;

    private Hero aHeroWithStats(String name, CharacterRole role, int str, int dex, int con) {
        return new Hero(
                new HeroName(name),
                List.of(
                        new Characteristic(Characteristics.STRENGTH, str),
                        new Characteristic(Characteristics.DEXTERITY, dex),
                        new Characteristic(Characteristics.CONSTITUTION, con)
                ),
                role
        );
    }

    private Weapon aSword() {
        return new Weapon(new ItemName("Long Sword"), WeaponCategory.SWORD);
    }

    private Weapon aDagger() {
        return new Weapon(new ItemName("Dagger"), WeaponCategory.DAGGER);
    }

    private Armor aChainmail() {
        return new Armor(new ItemName("Chainmail"), ArmorCategory.CHAINMAIL);
    }

    private Armor aLeatherArmor() {
        return new Armor(new ItemName("Leather Armor"), ArmorCategory.LEATHER);
    }

    private Potion aPotion() {
        return new Potion(new Dice(1, 4, 0), "Minor Potion");
    }

    private HealingPotion aHealingPotion() {
        return new HealingPotion();
    }

    @Test
    void create_withoutExplicitEquipment_hasInitialEquipmentFromRole() {
        Hero hero = aHeroWithStats("Arthur", new Warrior(), 10, 10, 10);

        assertThat(hero.getInventorySize()).isEqualTo(INITIAL_INVENTORY_COUNT);
        assertThat(hero.equippedWeapon()).isEmpty();
        assertThat(hero.equippedArmor()).isEmpty();
    }

    @Test
    void addItem_whenHeroHasSpace_addsItemToInventory() {
        Hero hero = aHeroWithStats("Arthur", new Warrior(), 10, 10, 10);
        Weapon sword = aSword();

        hero.addItem(sword);

        assertThat(hero.hasItem(sword)).isTrue();
        assertThat(hero.getInventorySize()).isEqualTo(INITIAL_INVENTORY_COUNT + ONE_ITEM_ADDED);
    }

    @Test
    void equip_ownedCompatibleWeapon_equipsWeapon() {
        Hero hero = aHeroWithStats("Arthur", new Warrior(), 10, 10, 10);
        Weapon sword = aSword();
        hero.addItem(sword);

        hero.equip(sword);

        assertThat(hero.equippedWeapon()).isPresent();
    }

    @Test
    void equip_unownedWeapon_throwsItemNotOwnedException() {
        Hero hero = aHeroWithStats("Arthur", new Warrior(), 10, 10, 10);
        Weapon unownedSword = aSword();

        assertThrows(ItemNotOwnedException.class, () -> hero.equip(unownedSword));
        assertThat(hero.equippedWeapon()).isEmpty();
    }

    @Test
    void equip_weaponRestrictedByClass_throwsClassRestrictionException() {
        Hero mage = aHeroWithStats("Merlin", new Mage(), 10, 10, 10);
        Weapon sword = aSword();
        mage.addItem(sword);

        assertThrows(ClassRestrictionException.class, () -> mage.equip(sword));
        assertThat(mage.equippedWeapon()).isEmpty();
    }

    @Test
    void equip_ownedCompatibleArmor_equipsArmor() {
        Hero hero = aHeroWithStats("Arthur", new Warrior(), 10, 10, 10);
        Armor chainmail = aChainmail();
        hero.addItem(chainmail);

        hero.equip(chainmail);

        assertThat(hero.equippedArmor()).isPresent();
    }

    @Test
    void equip_unownedArmor_throwsItemNotOwnedException() {
        Hero hero = aHeroWithStats("Arthur", new Warrior(), 10, 10, 10);
        Armor unownedArmor = aChainmail();

        assertThrows(ItemNotOwnedException.class, () -> hero.equip(unownedArmor));
        assertThat(hero.equippedArmor()).isEmpty();
    }

    @Test
    void equip_armorRestrictedByClass_throwsClassRestrictionException() {
        Hero mage = aHeroWithStats("Merlin", new Mage(), 10, 10, 10);
        Armor chainmail = aChainmail();
        mage.addItem(chainmail);

        assertThrows(ClassRestrictionException.class, () -> mage.equip(chainmail));
        assertThat(mage.equippedArmor()).isEmpty();
    }

    @Test
    void unequipWeapon_whenWeaponEquipped_removesEquippedWeapon() {
        Hero hero = aHeroWithStats("Arthur", new Warrior(), 10, 10, 10);
        Weapon sword = aSword();
        hero.addItem(sword);
        hero.equip(sword);

        hero.unequipWeapon();

        assertThat(hero.equippedWeapon()).isEmpty();
    }

    @Test
    void unequipArmor_whenArmorEquipped_removesEquippedArmor() {
        Hero hero = aHeroWithStats("Arthur", new Warrior(), 10, 10, 10);
        Armor armor = aChainmail();
        hero.addItem(armor);
        hero.equip(armor);

        hero.unequipArmor();

        assertThat(hero.equippedArmor()).isEmpty();
    }

    @Test
    void use_ownedPotion_healsHeroAndConsumesPotion() {
        Hero hero = aHeroWithStats("Arthur", new Warrior(), 10, 10, 10);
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
        Hero hero = aHeroWithStats("Arthur", new Warrior(), 10, 10, 10);
        Potion unownedPotion = aPotion();

        assertThrows(ItemNotOwnedException.class, () -> hero.use(unownedPotion, rolling(D4, SMALL_HEAL_ROLL)));
    }

    @Test
    void use_healingPotionWhenDamaged_healsUpToMaxHpAndConsumesPotion() {
        Hero hero = aHeroWithStats("Arthur", new Warrior(), 10, 10, 10);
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
        Hero hero = aHeroWithStats("Arthur", new Warrior(), 10, 10, 10);
        HealingPotion potion = aHealingPotion();
        hero.addItem(potion);

        int healed = hero.use(potion, rolling(D4, SMALL_HEAL_ROLL, SMALL_HEAL_ROLL));

        assertThat(healed).isEqualTo(ZERO_ITEMS);
        assertThat(hero.currentHp()).isEqualTo(hero.maxHp());
        assertThat(hero.hasItem(potion)).isFalse();
    }

    @Test
    void armorClass_withoutArmor_equalsTenPlusDexterityModifier() {
        Hero hero = aHeroWithStats("Arthur", new Warrior(), 10, 16, 10);

        assertThat(hero.armorClass()).isEqualTo(10 + 3);
    }

    @Test
    void armorClass_withChainmail_ignoresDexterityModifier() {
        Hero hero = aHeroWithStats("Arthur", new Warrior(), 10, 16, 10);
        Armor chainmail = aChainmail();
        hero.addItem(chainmail);
        hero.equip(chainmail);

        assertThat(hero.armorClass()).isEqualTo(16);
    }

    @Test
    void armorClass_withLeatherArmor_addsDexterityModifier() {
        Hero hero = aHeroWithStats("Arthur", new Warrior(), 10, 16, 10);
        Armor leather = aLeatherArmor();
        hero.addItem(leather);
        hero.equip(leather);

        assertThat(hero.armorClass()).isEqualTo(11 + 3);
    }

    @Test
    void maxHp_equalsBaseHpPlusConstitutionModifier() {
        Hero hero = aHeroWithStats("Arthur", new Warrior(), 10, 10, 16);

        assertThat(hero.maxHp()).isEqualTo(hero.role().baseHp() + 3);
    }

    @Test
    void attack_hittingTarget_dealsWeaponDamagePlusStrengthModifier() {
        Hero attacker = aHeroWithStats("Arthur", new Warrior(), 16, 10, 10);
        Weapon sword = aSword();
        attacker.addItem(sword);
        attacker.equip(sword);
        Hero target = aHeroWithStats("Goblin", new Warrior(), 10, 10, 10);
        int initialHp = target.currentHp();
        DiceRoller roller = rolling(D20, STORY_NATURAL_ROLL).andRolling(D8, STORY_DAMAGE_ROLL);

        AttackResult result = attacker.attack(target, roller);

        assertThat(result.outcome()).isEqualTo(AttackOutcome.HIT);
        assertThat(result.damage()).isEqualTo(STORY_DAMAGE_ROLL + 3);
        assertThat(target.currentHp()).isEqualTo(initialHp - (STORY_DAMAGE_ROLL + 3));
        assertThat(result.targetDefeated()).isFalse();
    }

    @Test
    void attack_missingTarget_dealsZeroDamage() {
        Hero attacker = aHeroWithStats("Arthur", new Warrior(), 10, 10, 10);
        Hero target = aHeroWithStats("Knight", new Warrior(), 10, 16, 10);
        Armor chainmail = aChainmail();
        target.addItem(chainmail);
        target.equip(chainmail);
        int initialHp = target.currentHp();

        AttackResult result = attacker.attack(target, rolling(D20, LOW_ROLL));

        assertThat(result.outcome()).isEqualTo(AttackOutcome.MISS);
        assertThat(result.damage()).isEqualTo(ZERO_ITEMS);
        assertThat(target.currentHp()).isEqualTo(initialHp);
    }

    @Test
    void attack_criticalHit_rollsWeaponDamageTwicePlusModifier() {
        Hero attacker = aHeroWithStats("Arthur", new Warrior(), 16, 10, 10);
        Weapon sword = aSword();
        attacker.addItem(sword);
        attacker.equip(sword);
        Hero target = aHeroWithStats("Goblin", new Warrior(), 10, 10, 10);
        int initialHp = target.currentHp();
        DiceRoller roller = rolling(D20, CRITICAL_HIT_ROLL).andRolling(D8, FOUR_SIDED_DAMAGE_ROLL, FOUR_SIDED_DAMAGE_ROLL);

        AttackResult result = attacker.attack(target, roller);

        assertThat(result.outcome()).isEqualTo(AttackOutcome.CRITICAL_HIT);
        assertThat(result.damage()).isEqualTo(FOUR_SIDED_DAMAGE_ROLL + FOUR_SIDED_DAMAGE_ROLL + 3);
        assertThat(target.currentHp()).isEqualTo(initialHp - (FOUR_SIDED_DAMAGE_ROLL + FOUR_SIDED_DAMAGE_ROLL + 3));
    }

    @Test
    void attack_criticalMiss_alwaysMissesEvenWithHighModifier() {
        Hero attacker = aHeroWithStats("Arthur", new Warrior(), 16, 10, 10);
        Weapon sword = aSword();
        attacker.addItem(sword);
        attacker.equip(sword);
        Hero target = aHeroWithStats("Goblin", new Warrior(), 10, 10, 10);

        AttackResult result = attacker.attack(target, rolling(D20, CRITICAL_MISS_ROLL));

        assertThat(result.outcome()).isEqualTo(AttackOutcome.CRITICAL_MISS);
        assertThat(result.damage()).isEqualTo(ZERO_ITEMS);
    }

    @Test
    void attack_withoutEquippedWeapon_usesFists() {
        Hero attacker = aHeroWithStats("Arthur", new Warrior(), 16, 10, 10);
        Hero target = aHeroWithStats("Goblin", new Warrior(), 10, 10, 10);
        int initialHp = target.currentHp();
        DiceRoller roller = rolling(D20, STORY_NATURAL_ROLL).andRolling(D4, FOUR_SIDED_DAMAGE_ROLL);

        AttackResult result = attacker.attack(target, roller);

        assertThat(result.outcome()).isEqualTo(AttackOutcome.HIT);
        assertThat(result.damage()).isEqualTo(FOUR_SIDED_DAMAGE_ROLL + 3);
        assertThat(target.currentHp()).isEqualTo(initialHp - (FOUR_SIDED_DAMAGE_ROLL + 3));
    }

    @Test
    void attack_withDagger_usesDexterityModifier() {
        Hero attacker = aHeroWithStats("Rogue", new Warrior(), 10, 16, 10);
        Weapon dagger = aDagger();
        attacker.addItem(dagger);
        attacker.equip(dagger);
        Hero target = aHeroWithStats("Goblin", new Warrior(), 10, 10, 10);
        int initialHp = target.currentHp();
        DiceRoller roller = rolling(D20, STORY_NATURAL_ROLL).andRolling(D4, FOUR_SIDED_DAMAGE_ROLL);

        AttackResult result = attacker.attack(target, roller);

        assertThat(result.outcome()).isEqualTo(AttackOutcome.HIT);
        assertThat(result.damage()).isEqualTo(FOUR_SIDED_DAMAGE_ROLL + 3);
        assertThat(target.currentHp()).isEqualTo(initialHp - (FOUR_SIDED_DAMAGE_ROLL + 3));
    }

    @Test
    void attack_whenDamageExceedsRemainingHp_floorsTargetHpAtZeroAndMarksDefeated() {
        Hero attacker = aHeroWithStats("Arthur", new Warrior(), 16, 10, 10);
        Weapon sword = aSword();
        attacker.addItem(sword);
        attacker.equip(sword);
        Hero target = aHeroWithStats("Goblin", new Warrior(), 10, 10, 10);
        target.takeDamage(target.maxHp() - LAST_HIT_POINT);
        DiceRoller roller = rolling(D20, STORY_NATURAL_ROLL).andRolling(D8, STORY_DAMAGE_ROLL);

        AttackResult result = attacker.attack(target, roller);

        assertThat(target.currentHp()).isEqualTo(ZERO_ITEMS);
        assertThat(target.isDefeated()).isTrue();
        assertThat(result.targetDefeated()).isTrue();
    }

    @Test
    void attack_whenAttackerIsDefeated_throwsHeroOutOfCombatException() {
        Hero attacker = aHeroWithStats("Arthur", new Warrior(), 10, 10, 10);
        attacker.takeDamage(attacker.maxHp());
        Hero target = aHeroWithStats("Goblin", new Warrior(), 10, 10, 10);

        assertThrows(HeroOutOfCombatException.class,
                () -> attacker.attack(target, rolling(D20, STORY_NATURAL_ROLL).andRolling(D8, STORY_DAMAGE_ROLL)));
    }

    @Test
    void attack_whenTargetIsDefeated_throwsTargetOutOfCombatException() {
        Hero attacker = aHeroWithStats("Arthur", new Warrior(), 16, 10, 10);
        Hero target = aHeroWithStats("Goblin", new Warrior(), 10, 10, 10);
        target.takeDamage(target.maxHp());

        assertThrows(TargetOutOfCombatException.class,
                () -> attacker.attack(target, rolling(D20, STORY_NATURAL_ROLL).andRolling(D8, STORY_DAMAGE_ROLL)));
    }

    @Test
    void attack_targetingSelf_throwsInvalidTargetException() {
        Hero hero = aHeroWithStats("Arthur", new Warrior(), 16, 10, 10);

        assertThrows(InvalidTargetException.class,
                () -> hero.attack(hero, rolling(D20, STORY_NATURAL_ROLL).andRolling(D8, STORY_DAMAGE_ROLL)));
    }

    @Test
    void attack_defeatingTarget_awards300XpAndLevelsUpHeroWithUpdatedHp() {
        Hero attacker = aHeroWithStats("Arthur", new Warrior(), 16, 10, 10);
        attacker.takeDamage(DAMAGE_TAKEN);
        int hpBeforeLevelUp = attacker.currentHp();
        int maxHpBeforeLevelUp = attacker.maxHp();
        Hero target = aHeroWithStats("Goblin", new Warrior(), 10, 10, 10);
        target.takeDamage(target.maxHp() - LAST_HIT_POINT);
        DiceRoller roller = rolling(D20, STORY_NATURAL_ROLL).andRolling(D4, FOUR_SIDED_DAMAGE_ROLL);

        AttackResult result = attacker.attack(target, roller);

        int expectedHpGain = Math.max(1, (attacker.role().baseHp() / 2)
                + attacker.getCharacteristic(Characteristics.CONSTITUTION)
                .map(Characteristic::modifier).orElse(0));
        assertThat(result.experienceGained()).isEqualTo(300);
        assertThat(attacker.experience()).isEqualTo(300);
        assertThat(attacker.level()).isEqualTo(2);
        assertThat(attacker.maxHp()).isEqualTo(maxHpBeforeLevelUp + expectedHpGain);
        assertThat(attacker.currentHp()).isEqualTo(hpBeforeLevelUp + expectedHpGain);
    }

    @Test
    void attack_notDefeatingTarget_awardsZeroXpAndKeepsLevel() {
        Hero attacker = aHeroWithStats("Arthur", new Warrior(), 16, 10, 10);
        Weapon sword = aSword();
        attacker.addItem(sword);
        attacker.equip(sword);
        Hero target = aHeroWithStats("Goblin", new Warrior(), 10, 10, 10);
        DiceRoller roller = rolling(D20, STORY_NATURAL_ROLL).andRolling(D8, STORY_DAMAGE_ROLL);

        AttackResult result = attacker.attack(target, roller);

        assertThat(result.experienceGained()).isEqualTo(0);
        assertThat(attacker.experience()).isEqualTo(0);
        assertThat(attacker.level()).isEqualTo(1);
    }

    @Test
    void gainExperience_thresholdsUpToLevel5AndBeyond_capsLevelAt5WhileAccumulatingXp() {
        Hero hero = aHeroWithStats("Arthur", new Warrior(), 10, 10, 10);

        hero.gainExperience(300);
        assertThat(hero.level()).isEqualTo(2);

        hero.gainExperience(600);
        assertThat(hero.level()).isEqualTo(3);

        hero.gainExperience(1800);
        assertThat(hero.level()).isEqualTo(4);

        hero.gainExperience(3800);
        assertThat(hero.level()).isEqualTo(5);

        hero.gainExperience(1200);
        assertThat(hero.level()).isEqualTo(5);
        assertThat(hero.experience()).isEqualTo(7700);
    }
}