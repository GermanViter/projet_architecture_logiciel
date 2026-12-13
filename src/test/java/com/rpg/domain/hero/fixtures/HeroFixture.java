package com.rpg.domain.hero.fixtures;

import com.rpg.domain.hero.Hero;
import com.rpg.domain.hero.HeroName;
import com.rpg.domain.hero.characteristics.Characteristic;
import com.rpg.domain.hero.characteristics.Characteristics;
import com.rpg.domain.hero.role.Ranger;
import com.rpg.domain.hero.role.Warrior;
import com.rpg.domain.item.Armor;
import com.rpg.domain.item.Item;
import com.rpg.domain.item.Weapon;

import java.util.Arrays;
import java.util.List;

public final class HeroFixture {
    public static final String HERO_NAME = "Aldric";
    public static final String OTHER_HERO_NAME = "Elowen";
    public static final String UNKNOWN_HERO_NAME = "Nobody";
    public static final List<String> DISTINCT_HERO_NAMES =
            List.of(HERO_NAME, OTHER_HERO_NAME, "Brunhild", "Grukk");
    public static final int AVERAGE_SCORE = 10;
    public static final int STARTING_LEVEL = 1;
    public static final int MAX_HIT_POINTS = 12;
    public static final int LOW_DEXTERITY = 8;
    public static final int HIGH_DEXTERITY = 14;
    public static final int HIGH_STRENGTH = 16;

    private HeroFixture() {}

    public static Hero aHero() {
        return aHeroNamed(HERO_NAME);
    }

    public static Hero anotherHero() {
        return aHeroNamed(OTHER_HERO_NAME);
    }

    public static Hero aHeroNamed(String name) {
        return new Hero(new HeroName(name), averageCharacteristics(), new Warrior());
    }

    public static Hero aHeroOwning(Item... items) {
        return owning(aHero(), items);
    }

    public static Hero aRangerOwning(Item... items) {
        return owning(new Hero(new HeroName(HERO_NAME), averageCharacteristics(), new Ranger()), items);
    }

    public static Hero aHeroWithDexterity(int dexterity) {
        return new Hero(new HeroName(HERO_NAME), averageCharacteristicsWith(Characteristics.DEXTERITY, dexterity), new Warrior());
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

    public static Hero aHeroWithDexterityWearing(int dexterity, Armor armor) {
        return wearing(aHeroWithDexterity(dexterity), armor);
    }

    public static Hero aHeroWithoutCharacteristics() {
        return new Hero(new HeroName(HERO_NAME), List.of(), new Warrior());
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

    private static List<Characteristic> averageCharacteristics() {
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
