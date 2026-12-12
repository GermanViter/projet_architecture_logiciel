package com.rpg.application.hero;

import com.rpg.domain.hero.Hero;

public record HeroSummaryOutput(
        String id,
        String name,
        String species,
        String heroClass,
        int level
) {
    public static HeroSummaryOutput from(Hero hero, String species, String heroClass) {
        return new HeroSummaryOutput(
                hero.id().getValue(),
                hero.name().getName(),
                species,
                heroClass,
                hero.level()
        );
    }
}