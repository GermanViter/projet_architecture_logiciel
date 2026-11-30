package com.rpg.domain.hero.exceptions;

import com.rpg.domain.hero.HeroName;

public class InvalidTargetException extends RuntimeException {
    public InvalidTargetException(HeroName name) {
        super("The hero \"" + name.getName() + "\" cannot attack itself.");
    }
}
