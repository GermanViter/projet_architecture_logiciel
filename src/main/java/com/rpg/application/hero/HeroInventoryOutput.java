package com.rpg.application.hero;

import java.util.List;

public record HeroInventoryOutput(
        String heroId,
        String name,
        int level,
        List<InventoryItemOutput> inventory) {

    public record InventoryItemOutput(
            String equipmentId,
            String name,
            String type,
            String details) {}
}