package com.rpg.application.hero;

import com.rpg.domain.hero.Hero;
import com.rpg.domain.hero.HeroFactory;
import com.rpg.domain.hero.HeroName;
import com.rpg.domain.hero.HeroRepository;
import com.rpg.domain.hero.characteristics.Characteristic;
import com.rpg.domain.hero.characteristics.Characteristics;
import com.rpg.domain.hero.exceptions.DuplicateHeroNameException;
import com.rpg.domain.hero.exceptions.IncompleteCharacteristicsException;
import com.rpg.domain.hero.exceptions.InvalidCharacteristicException;
import com.rpg.domain.hero.role.CharacterRole;
import com.rpg.domain.hero.species.Species;
import com.rpg.domain.item.Equipable;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class CreateHeroUseCase {
    private static final int REQUIRED_CHARACTERISTICS_COUNT = 6;
    private static final Set<Characteristics> ALL_CHARACTERISTICS = EnumSet.allOf(Characteristics.class);

    private final HeroRepository heroRepository;
    private final HeroRepository heroCatalogue;
    private final HeroFactory heroFactory;

    public CreateHeroUseCase(HeroRepository heroRepository, HeroRepository heroCatalogue, HeroFactory heroFactory) {
        this.heroRepository = heroRepository;
        this.heroCatalogue = heroCatalogue;
        this.heroFactory = heroFactory;
    }

    public CreateHeroOutput execute(CreateHeroCommand command) {
        validateAbilityScores(command.abilityScores());

        HeroName heroName = new HeroName(command.name());
        checkNameAvailability(heroName);

        List<Characteristic> characteristics = buildCharacteristics(command.abilityScores());

        Hero hero = heroFactory.create(heroName, command.species(), command.role(), characteristics);
        hero = hero.withOwnerId(command.playerId());
        equipInitialEquipment(hero);
        heroRepository.addHero(hero);

        return mapToOutput(hero, command.species(), command.playerId());
    }

    private void validateAbilityScores(Map<Characteristics, Integer> abilityScores) {
        if (abilityScores == null || abilityScores.size() != REQUIRED_CHARACTERISTICS_COUNT) {
            throw new IncompleteCharacteristicsException();
        }

        for (Characteristics type : ALL_CHARACTERISTICS) {
            Integer score = abilityScores.get(type);
            if (score == null) {
                throw new IncompleteCharacteristicsException();
            }
            if (score < Characteristic.minimumCreationValue() || score > Characteristic.maximumCreationValue()) {
                throw new InvalidCharacteristicException(score);
            }
        }
    }

    private void checkNameAvailability(HeroName heroName) {
        if (heroRepository.findByName(heroName).isPresent() || heroCatalogue.findByName(heroName).isPresent()) {
            throw new DuplicateHeroNameException(heroName);
        }
    }

    private void equipInitialEquipment(Hero hero) {
        hero.getInventoryItems().stream()
                .filter(Equipable.class::isInstance)
                .map(Equipable.class::cast)
                .forEach(hero::equip);
    }

    private List<Characteristic> buildCharacteristics(Map<Characteristics, Integer> abilityScores) {
        List<Characteristic> characteristics = new ArrayList<>();
        for (Characteristics type : ALL_CHARACTERISTICS) {
            characteristics.add(new Characteristic(type, abilityScores.get(type)));
        }
        return characteristics;
    }

    private CreateHeroOutput mapToOutput(Hero hero, Species species, String playerId) {
        return new CreateHeroOutput(
                hero.id(),
                hero.name(),
                species,
                hero.role(),
                hero.level(),
                hero.experience(),
                hero.currentHp(),
                hero.maxHp(),
                playerId
        );
    }
}