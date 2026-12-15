package com.rpg.infrastructure.hero;

import com.rpg.domain.hero.Hero;
import com.rpg.domain.hero.HeroId;
import com.rpg.domain.hero.HeroName;
import com.rpg.domain.hero.HeroRepository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

public final class CombinedHeroRepository implements HeroRepository {
    private final HeroRepository starterHeroes;
    private final HeroRepository createdHeroes;

    public CombinedHeroRepository(HeroRepository starterHeroes, HeroRepository createdHeroes) {
        this.starterHeroes = starterHeroes;
        this.createdHeroes = createdHeroes;
    }

    @Override
    public Optional<Hero> findByName(HeroName name) {
        return starterHeroes.findByName(name).or(() -> createdHeroes.findByName(name));
    }

    @Override
    public List<Hero> findByOwnerId(String ownerId) {
        return Stream.concat(
                starterHeroes.findByOwnerId(ownerId).stream(),
                createdHeroes.findByOwnerId(ownerId).stream()
        ).toList();
    }

    @Override
    public Optional<Hero> findById(HeroId id) {
        return starterHeroes.findById(id).or(() -> createdHeroes.findById(id));
    }

    @Override
    public void addHero(Hero hero) {
        createdHeroes.addHero(hero);
    }

    @Override
    public void save(Hero hero) {
        storeHolding(hero.id()).save(hero);
    }

    private HeroRepository storeHolding(HeroId id) {
        return starterHeroes.findById(id).isPresent() ? starterHeroes : createdHeroes;
    }
}
