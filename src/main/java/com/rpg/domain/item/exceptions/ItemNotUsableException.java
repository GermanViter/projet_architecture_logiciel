package com.rpg.domain.item.exceptions;

public final class ItemNotUsableException extends RuntimeException {
    public ItemNotUsableException() {
        super("This equipment cannot be used as a potion");
    }
}