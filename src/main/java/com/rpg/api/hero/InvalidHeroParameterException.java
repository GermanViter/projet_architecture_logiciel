package com.rpg.api.hero;

public final class InvalidHeroParameterException extends RuntimeException {
    public InvalidHeroParameterException(String parameter, String value) {
        super("Invalid " + parameter + ": " + value);
    }
}
