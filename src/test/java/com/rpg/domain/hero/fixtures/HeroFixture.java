package com.rpg.domain.hero.fixtures;

import com.rpg.domain.hero.Hero;
import com.rpg.domain.hero.HeroName;
import com.rpg.domain.hero.characteristics.Characteristic;
import com.rpg.domain.hero.characteristics.Characteristics;
import com.rpg.domain.hero.role.Ranger;
import com.rpg.domain.hero.role.Warrior;
import com.rpg.domain.item.Armor;
import com.rpg.domain.item.Inventory;
import com.rpg.domain.item.Item;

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

    private HeroFixture() {}

    public static Hero aHero() {
        return aHeroNamed(HERO_NAME);
    }

    public static Hero anotherHero() {
        return aHeroNamed(OTHER_HERO_NAME);
    }

    public static Hero aHeroNamed(String name) {
        return new Hero(new HeroName(name), averageCharacteristics(), new Warrior(), new Inventory());
    }

    public static Hero aHeroOwning(Item... items) {
        return owning(aHero(), items);
    }

    public static Hero aRangerOwning(Item... items) {
        return owning(new Hero(new HeroName(HERO_NAME), averageCharacteristics(), new Ranger(), new Inventory()), items);
    }

    public static Hero aHeroWithDexterity(int dexterity) {
        return new Hero(new HeroName(HERO_NAME), averageCharacteristicsWithDexterity(dexterity), new Warrior(), new Inventory());
    }

    public static Hero aHeroWithDexterityWearing(int dexterity, Armor armor) {
        Hero hero = owning(aHeroWithDexterity(dexterity), armor);
        hero.equipArmor(armor);
        return hero;
    }

    public static Hero aHeroWithoutCharacteristics() {
        return new Hero(new HeroName(HERO_NAME), List.of(), new Warrior(), new Inventory());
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

    private static List<Characteristic> averageCharacteristicsWithDexterity(int dexterity) {
        return Arrays.stream(Characteristics.values())
                .map(type -> new Characteristic(type, type == Characteristics.DEXTERITY ? dexterity : AVERAGE_SCORE))
                .toList();
    }
}
