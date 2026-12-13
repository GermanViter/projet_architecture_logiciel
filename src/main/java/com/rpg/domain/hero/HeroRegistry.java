package com.rpg.domain.hero;

import com.rpg.domain.hero.exceptions.DuplicateHeroNameException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class HeroRegistry implements HeroRepository {
    private final List<Hero> heroes = new ArrayList<>();

    public void addHero(Hero hero) {
        if (nameAlreadyExists(hero.name())) {
            throw new DuplicateHeroNameException(hero.name());
        }

        heroes.add(hero);
    }

    @Override
    public void save(Hero hero) {
        for (int i = 0; i < heroes.size(); i++) {
            if (heroes.get(i).id().equals(hero.id())) {
                heroes.set(i, hero);
                return;
            }
        }
        addHero(hero);
    }

    private boolean nameAlreadyExists(HeroName name) {
        return findByName(name).isPresent();
    }

    public List<Hero> allHeroes() {
        return new ArrayList<>(heroes);
    }

    @Override
    public Optional<Hero> findByName(HeroName name) {
        String normalizedSearchName = name.getName().toLowerCase();
        return heroes.stream()
                .filter(hero -> hero.name().getName().toLowerCase().equals(normalizedSearchName))
                .findFirst();
    }

    @Override
    public List<Hero> findByOwnerId(String ownerId) {
        return heroes.stream()
                .filter(hero -> hero.ownerId().equals(ownerId))
                .toList();
    }

    @Override
    public Optional<Hero> findById(HeroId id) {
        return heroes.stream()
                .filter(hero -> hero.id().equals(id))
                .findFirst();
    }
}