package com.rpg.application.hero;

import com.rpg.domain.hero.Hero;
import com.rpg.domain.hero.characteristics.Characteristic;
import com.rpg.domain.hero.characteristics.Characteristics;
import com.rpg.domain.item.EquipmentRepository;
import com.rpg.domain.item.Item;

import java.util.List;
import java.util.Locale;

public record HeroDetailsOutput(
        String id,
        String playerId,
        String name,
        String species,
        String heroClass,
        int level,
        int experience,
        AbilitiesOutput abilities,
        HitPointsOutput hitPoints,
        EquipmentRefOutput weapon,
        EquipmentRefOutput armor,
        List<EquipmentRefOutput> inventory
) {
    public record AbilityScoreOutput(int score, int modifier) {
        public static AbilityScoreOutput from(Hero hero, Characteristics type) {
            return hero.getCharacteristic(type)
                    .map(c -> new AbilityScoreOutput(c.value(), c.modifier()))
                    .orElseGet(() -> new AbilityScoreOutput(0, 0));
        }
    }

    public record AbilitiesOutput(
            AbilityScoreOutput strength,
            AbilityScoreOutput dexterity,
            AbilityScoreOutput constitution,
            AbilityScoreOutput intelligence,
            AbilityScoreOutput wisdom,
            AbilityScoreOutput charisma
    ) {
        public static AbilitiesOutput from(Hero hero) {
            return new AbilitiesOutput(
                    AbilityScoreOutput.from(hero, Characteristics.STRENGTH),
                    AbilityScoreOutput.from(hero, Characteristics.DEXTERITY),
                    AbilityScoreOutput.from(hero, Characteristics.CONSTITUTION),
                    AbilityScoreOutput.from(hero, Characteristics.INTELLIGENCE),
                    AbilityScoreOutput.from(hero, Characteristics.WISDOM),
                    AbilityScoreOutput.from(hero, Characteristics.CHARISMA)
            );
        }
    }

    public record HitPointsOutput(int current, int max) {}

    public record EquipmentRefOutput(String id, String name) {}

    public static HeroDetailsOutput from(Hero hero, EquipmentRepository equipmentRepository) {
        CatalogueEquipmentResolver catalogue = new CatalogueEquipmentResolver(equipmentRepository.findAll());

        EquipmentRefOutput weaponRef = hero.equippedWeapon()
                .map(w -> toRef(w, catalogue))
                .orElse(null);

        EquipmentRefOutput armorRef = hero.equippedArmor()
                .map(a -> toRef(a, catalogue))
                .orElse(null);

        List<EquipmentRefOutput> inventoryRefs = hero.getInventoryItems().stream()
                .map(item -> toRef(item, catalogue))
                .toList();

        return new HeroDetailsOutput(
                hero.id().getValue(),
                hero.ownerId(),
                hero.name().getName(),
                hero.species().name(),
                hero.role().getClass().getSimpleName().toUpperCase(Locale.ROOT),
                hero.level(),
                hero.experience(),
                AbilitiesOutput.from(hero),
                new HitPointsOutput(hero.currentHp(), hero.maxHp()),
                weaponRef,
                armorRef,
                inventoryRefs
        );
    }

    private static EquipmentRefOutput toRef(Item item, CatalogueEquipmentResolver catalogue) {
        return new EquipmentRefOutput(catalogue.resolve(item).id().value(), item.getName());
    }
}
