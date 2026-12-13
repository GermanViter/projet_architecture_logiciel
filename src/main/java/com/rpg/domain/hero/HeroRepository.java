package com.rpg.domain.hero;

import java.util.List;
import java.util.Optional;

public interface HeroRepository {
    Optional<Hero> findByName(HeroName name);

    List<Hero> findByOwnerId(String ownerId);

    Optional<Hero> findById(HeroId id);

    void addHero(Hero hero);

    default void save(Hero hero) {
    }
}