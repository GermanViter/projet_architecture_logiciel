package com.rpg.domain.spell;

public class InsufficientManaException extends RuntimeException {
    private final int required;
    private final int available;

    public InsufficientManaException(int required, int available) {
        super("Insufficient mana: required " + required + ", available " + available);
        this.required = required;
        this.available = available;
    }

    public int required() {
        return required;
    }

    public int available() {
        return available;
    }
}