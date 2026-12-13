package com.rpg.api.hero;

public record UseItemOutput(
        String equipmentId,
        int healed,
        HitPoints hitPoints
) {
    public record HitPoints(int current, int max) {}
}