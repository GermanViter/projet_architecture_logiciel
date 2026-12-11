package com.rpg.domain.item;

public record EquipmentId(String value) {
    public static EquipmentId of(String value) {
        return new EquipmentId(value);
    }
}