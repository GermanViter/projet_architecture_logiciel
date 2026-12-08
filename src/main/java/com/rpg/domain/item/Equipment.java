package com.rpg.domain.item;

import java.util.Objects;

public record Equipment(EquipmentId id, Item item) {
    public Equipment {
        Objects.requireNonNull(id);
        Objects.requireNonNull(item);
    }
}