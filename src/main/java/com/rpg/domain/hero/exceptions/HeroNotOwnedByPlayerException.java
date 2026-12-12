package com.rpg.domain.hero.exceptions;

public final class HeroNotOwnedByPlayerException extends RuntimeException {
    public HeroNotOwnedByPlayerException() {
        super("Hero is not owned by the authenticated player");
    }
}