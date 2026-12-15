package com.rpg.domain.item.exceptions;

public final class EquipmentNotFoundException extends RuntimeException {
    public EquipmentNotFoundException() {
        super("Equipment not found.");
    }
}