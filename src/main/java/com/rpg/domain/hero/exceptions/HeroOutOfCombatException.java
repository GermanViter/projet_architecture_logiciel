package com.rpg.domain.hero.exceptions;

import com.rpg.domain.hero.HeroName;

public class HeroOutOfCombatException extends RuntimeException {
    public HeroOutOfCombatException(HeroName name) {
        super("The hero \"" + name.getName() + "\" is out of combat and cannot attack.");
    }
}
