package com.rpg.domain.hero.exceptions;

import com.rpg.domain.hero.HeroName;

public final class HeroOutOfCombatException extends RuntimeException {
    public HeroOutOfCombatException() {
        super("Hero is out of combat and cannot use items");
    }

    public HeroOutOfCombatException(HeroName heroName) {
        super(heroName + " is out of combat and cannot act");
    }
}