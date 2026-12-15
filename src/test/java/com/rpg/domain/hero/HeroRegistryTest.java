package com.rpg.domain.hero;

import com.rpg.domain.hero.characteristics.Characteristics;
import com.rpg.domain.hero.exceptions.DuplicateHeroNameException;
import com.rpg.domain.hero.species.Species;
import org.junit.jupiter.api.Test;

import static com.google.common.truth.Truth.assertThat;
import static com.rpg.domain.hero.fixtures.HeroFixture.HERO_NAME;
import static com.rpg.domain.hero.fixtures.HeroFixture.UNKNOWN_HERO_NAME;
import static com.rpg.domain.hero.fixtures.HeroFixture.aHero;
import static com.rpg.domain.hero.fixtures.HeroFixture.anotherHero;
import static com.rpg.domain.hero.fixtures.HeroFixture.AVERAGE_SCORE;
import static com.rpg.domain.hero.fixtures.HeroFixture.defaultStats;
import static org.junit.jupiter.api.Assertions.assertThrows;

class HeroRegistryTest {
    private final HeroRegistry registry = new HeroRegistry();

    @Test
    void findByName_registeredHero_isFound() {
        Hero hero = aHero();
        registry.addHero(hero);
        registry.addHero(anotherHero());

        assertThat(registry.findByName(new HeroName(HERO_NAME))).hasValue(hero);
    }

    @Test
    void findByName_unknownName_findsNothing() {
        registry.addHero(aHero());

        assertThat(registry.findByName(new HeroName(UNKNOWN_HERO_NAME))).isEmpty();
    }

    @Test
    void addHero_nameAlreadyRegistered_isRefused() {
        registry.addHero(aHero());

        assertThrows(DuplicateHeroNameException.class, () -> registry.addHero(aHero()));
    }

    @Test
    void findByName_caseInsensitive_isFound() {
        registry.addHero(aHero()); // name "Thorin"

        assertThat(registry.findByName(new HeroName("thorIN"))).isPresent();
        assertThat(registry.findByName(new HeroName("THORIN"))).isPresent();
        assertThat(registry.findByName(new HeroName("ThOrIn"))).isPresent();
    }

    @Test
    void addHero_caseInsensitiveDuplicate_isRefused() {
        registry.addHero(aHero()); // name "Thorin"

        assertThrows(DuplicateHeroNameException.class,
                () -> registry.addHero(new Hero(new HeroName("THORIN"),
                        Species.HUMAN,
                        defaultStats(AVERAGE_SCORE, AVERAGE_SCORE, AVERAGE_SCORE),
                        new com.rpg.domain.hero.role.Warrior())));
    }
}
