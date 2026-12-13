package com.rpg.domain.hero.exceptions;

public final class HeroOutOfCombatException extends RuntimeException {
    public HeroOutOfCombatException() {
        super("Hero is out of combat and cannot use items");
    }
}