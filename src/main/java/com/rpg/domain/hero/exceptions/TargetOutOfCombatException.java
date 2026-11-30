package com.rpg.domain.hero.exceptions;

import com.rpg.domain.hero.HeroName;

public class TargetOutOfCombatException extends RuntimeException {
    public TargetOutOfCombatException(HeroName name) {
        super("The target \"" + name.getName() + "\" is already out of combat.");
    }
}
