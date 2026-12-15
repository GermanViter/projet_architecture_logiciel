package com.rpg.domain.hero.fixtures;

import com.rpg.domain.hero.Hero;
import com.rpg.domain.hero.HeroId;
import com.rpg.domain.hero.HeroName;
import com.rpg.domain.hero.characteristics.Characteristic;
import com.rpg.domain.hero.characteristics.Characteristics;
import com.rpg.domain.hero.role.Mage;
import com.rpg.domain.hero.role.Ranger;
import com.rpg.domain.hero.role.Warrior;
import com.rpg.domain.hero.species.Species;
import com.rpg.domain.item.Armor;
import com.rpg.domain.item.Item;
import com.rpg.domain.item.Weapon;

import java.util.Arrays;
import java.util.List;

import static com.rpg.domain.player.fixtures.PseudonymFixture.OTHER_VALUE;
import static com.rpg.domain.player.fixtures.PseudonymFixture.VALID_VALUE;

public final class HeroFixture {
    public static final String OWNED_HERO_ID_RAW = "h-thorin";
    public static final String OTHER_HERO_ID_RAW = "h-elowen";
    public static final String UNKNOWN_HERO_ID_RAW = "h-unknown";
    public static final String OWNED_HERO_NAME_RAW = "Thorin";
    public static final String OTHER_HERO_NAME_RAW = "Elowen";
    public static final String HERO_NAME = OWNED_HERO_NAME_RAW;
    public static final String OTHER_HERO_NAME = OTHER_HERO_NAME_RAW;
    public static final String UNKNOWN_HERO_NAME = "Inconnu";
    public static final List<String> DISTINCT_HERO_NAMES = List.of("Thorin", "Elowen", "Bram", "Lyra");

    public static final int STARTING_LEVEL = 1;
    public static final int MAX_HIT_POINTS = 13;
    public static final int AVERAGE_SCORE = 10;
    public static final int LOW_DEXTERITY = 8;
    public static final int HIGH_DEXTERITY = 14;
    public static final int HIGH_STRENGTH = 16;
    public static final int ODD_SCORE_BELOW_BOUNDARY = 15;
    public static final int EVEN_SCORE_AT_BOUNDARY = 16;
    public static final int EXPECTED_KILL_XP = 300;

    public static final int LEVEL_ONE = 1;
    public static final int LEVEL_TWO = 2;
    public static final int LEVEL_THREE = 3;
    public static final int LEVEL_FOUR = 4;
    public static final int LEVEL_FIVE = 5;

    public static final int ZERO_XP = 0;
    public static final int NEGATIVE_XP = -15;
    public static final int JUST_BELOW_LEVEL_TWO_XP = 299;
    public static final int LEVEL_TWO_XP = 300;
    public static final int JUST_BELOW_LEVEL_THREE_XP = 899;
    public static final int LEVEL_THREE_XP = 900;
    public static final int JUST_BELOW_LEVEL_FOUR_XP = 2699;
    public static final int LEVEL_FOUR_XP = 2700;
    public static final int JUST_BELOW_LEVEL_FIVE_XP = 6499;
    public static final int LEVEL_FIVE_XP = 6500;
    public static final int EXTRA_XP_AT_MAX_LEVEL = 1200;
    public static final int EXPECTED_TOTAL_XP_AFTER_CAP = LEVEL_FIVE_XP + EXTRA_XP_AT_MAX_LEVEL;

    private HeroFixture() {
    }

    public static HeroId ownedHeroId() {
        return HeroId.of(OWNED_HERO_ID_RAW);
    }

    public static HeroId otherHeroId() {
        return HeroId.of(OTHER_HERO_ID_RAW);
    }

    public static HeroId unknownHeroId() {
        return HeroId.of(UNKNOWN_HERO_ID_RAW);
    }

    public static Hero aHero() {
        return heroWith(HeroId.generate().getValue(), VALID_VALUE, OWNED_HERO_NAME_RAW, AVERAGE_SCORE, 12);
    }

    public static Hero anotherHero() {
        return heroWith(HeroId.generate().getValue(), OTHER_VALUE, OTHER_HERO_NAME_RAW, AVERAGE_SCORE, 12);
    }

    public static Hero aHeroNamed(String name) {
        return heroWith(HeroId.generate().getValue(), VALID_VALUE, name, AVERAGE_SCORE, 12);
    }

    public static Hero anOwnedHero() {
        return heroWith(OWNED_HERO_ID_RAW, VALID_VALUE, OWNED_HERO_NAME_RAW, AVERAGE_SCORE, 12);
    }

    public static Hero anOwnedHeroWithEvenAndOddScores() {
        return heroWith(OWNED_HERO_ID_RAW, VALID_VALUE, OWNED_HERO_NAME_RAW, ODD_SCORE_BELOW_BOUNDARY, EVEN_SCORE_AT_BOUNDARY);
    }

    public static Hero aMage() {
        return new Hero(
                HeroId.generate(),
                VALID_VALUE,
                new HeroName("Merlin"),
                Species.HUMAN,
                defaultStats(AVERAGE_SCORE, AVERAGE_SCORE, AVERAGE_SCORE),
                new Mage()
        );
    }

    public static Hero aHeroWithStrengthAndDexterity(int strengthScore, int dexterityScore) {
        return new Hero(
                HeroId.generate(),
                VALID_VALUE,
                new HeroName(HERO_NAME),
                Species.HUMAN,
                defaultStats(strengthScore, dexterityScore, AVERAGE_SCORE),
                new Warrior()
        );
    }

    public static Hero aHeroWithStrength(int strength) {
        return new Hero(new HeroName(HERO_NAME), averageCharacteristicsWith(Characteristics.STRENGTH, strength), new Warrior());
    }

    public static Hero aHeroWithStrengthWielding(int strength, Weapon weapon) {
        return wielding(aHeroWithStrength(strength), weapon);
    }

    public static Hero aHeroWithDexterityWielding(int dexterity, Weapon weapon) {
        return wielding(aHeroWithDexterity(dexterity), weapon);
    }

    public static Hero aRangerWithDexterityWearing(int dexterity, Armor armor) {
        Hero ranger = new Hero(new HeroName(HERO_NAME), averageCharacteristicsWith(Characteristics.DEXTERITY, dexterity), new Ranger());
        return wearing(ranger, armor);
    }

    public static Hero anOtherPlayerHero() {
        return heroWith(OTHER_HERO_ID_RAW, OTHER_VALUE, OTHER_HERO_NAME_RAW, AVERAGE_SCORE, 12);
    }

    public static Hero aHeroOwning(Item... items) {
        return owning(aHero(), items);
    }

    public static Hero aHeroOwning(Weapon... weapons) {
        Hero hero = aHero();
        for (Weapon weapon : weapons) {
            hero.addItem(weapon);
        }
        return hero;
    }

    public static Hero aHeroOwning(Armor... armors) {
        Hero hero = aHero();
        for (Armor armor : armors) {
            hero.addItem(armor);
        }
        return hero;
    }

    public static Hero aRangerOwning(Armor... armors) {
        Hero hero = new Hero(
                HeroId.of("h-ranger"),
                VALID_VALUE,
                new HeroName("Legolas"),
                Species.ELF,
                defaultStats(AVERAGE_SCORE, HIGH_DEXTERITY, AVERAGE_SCORE),
                new Ranger()
        );
        for (Armor armor : armors) {
            hero.addItem(armor);
        }
        return hero;
    }

    public static Hero aHeroWithDexterity(int dexterityScore) {
        return new Hero(
                HeroId.of("h-dex"),
                VALID_VALUE,
                new HeroName(HERO_NAME),
                Species.HUMAN,
                defaultStats(AVERAGE_SCORE, dexterityScore, AVERAGE_SCORE),
                new Warrior()
        );
    }

    public static Hero aHeroWithDexterityWearing(int dexterityScore, Armor armor) {
        Hero hero = aHeroWithDexterity(dexterityScore);
        hero.addItem(armor);
        hero.equipArmor(armor);
        return hero;
    }

    public static Hero aHeroWithoutCharacteristics() {
        return new Hero(
                HeroId.of("h-no-stats"),
                VALID_VALUE,
                new HeroName(HERO_NAME),
                Species.HUMAN,
                List.of(),
                new Warrior()
        );
    }

    private static Hero wearing(Hero hero, Armor armor) {
        owning(hero, armor).equipArmor(armor);
        return hero;
    }

    private static Hero wielding(Hero hero, Weapon weapon) {
        owning(hero, weapon).equipWeapon(weapon);
        return hero;
    }

    private static Hero owning(Hero hero, Item... items) {
        for (Item item : items) {
            hero.addItem(item);
        }
        return hero;
    }

    public static Hero heroWith(String id, String ownerId, String name, int strengthScore, int constitutionScore) {
        return new Hero(
                HeroId.of(id),
                ownerId,
                new HeroName(name),
                Species.DWARF,
                defaultStats(strengthScore, 12, constitutionScore),
                new Warrior()
        );
    }

    public static List<Characteristic> defaultStats(int strengthScore, int dexterityScore, int constitutionScore) {
        return List.of(
                new Characteristic(Characteristics.STRENGTH, strengthScore),
                new Characteristic(Characteristics.DEXTERITY, dexterityScore),
                new Characteristic(Characteristics.CONSTITUTION, constitutionScore),
                new Characteristic(Characteristics.INTELLIGENCE, 8),
                new Characteristic(Characteristics.WISDOM, 10),
                new Characteristic(Characteristics.CHARISMA, 10)
        );
    }

    public static List<Characteristic> averageCharacteristics() {
        return Arrays.stream(Characteristics.values())
                .map(type -> new Characteristic(type, AVERAGE_SCORE))
                .toList();
    }

    private static List<Characteristic> averageCharacteristicsWith(Characteristics chosenType, int score) {
        return Arrays.stream(Characteristics.values())
                .map(type -> new Characteristic(type, type == chosenType ? score : AVERAGE_SCORE))
                .toList();
    }
}