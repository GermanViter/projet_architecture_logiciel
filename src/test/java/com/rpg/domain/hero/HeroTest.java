package com.rpg.domain.hero;

import org.junit.jupiter.api.Test;

import static com.google.common.truth.Truth.assertThat;
import static com.rpg.domain.hero.fixtures.HeroFixture.aHero;

class HeroTest {

    @Test
    void id_twoHeroesWithTheSameName_areDistinct() {
        Hero hero = aHero();
        Hero namesake = aHero();

        assertThat(hero.id()).isNotEqualTo(namesake.id());
    }

    @Test
    void id_heroTakingDamage_staysTheSame() {
        Hero hero = aHero();
        HeroId idBeforeDamage = hero.id();

        hero.takeDamage(hero.maxHp());

        assertThat(hero.id()).isEqualTo(idBeforeDamage);
    }
}
