package com.rpg.domain.hero;

import com.rpg.domain.hero.exceptions.DuplicateHeroNameException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class HeroRegistry implements HeroRepository {
    private final List<Hero> heroes = new ArrayList<>();

    public synchronized void addHero(Hero hero) {
        if (nameAlreadyExists(hero.name())) {
            throw new DuplicateHeroNameException(hero.name());
        }

        heroes.add(hero);
    }

    @Override
    public synchronized void save(Hero hero) {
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

    public synchronized List<Hero> allHeroes() {
        return new ArrayList<>(heroes);
    }

    @Override
    public synchronized Optional<Hero> findByName(HeroName name) {
        return heroes.stream()
                .filter(hero -> hero.name().getName().equalsIgnoreCase(name.getName()))
                .findFirst();
    }

    @Override
    public synchronized List<Hero> findByOwnerId(String ownerId) {
        return heroes.stream()
                .filter(hero -> hero.ownerId().equals(ownerId))
                .toList();
    }

    @Override
    public synchronized Optional<Hero> findById(HeroId id) {
        return heroes.stream()
                .filter(hero -> hero.id().equals(id))
                .findFirst();
    }
}
