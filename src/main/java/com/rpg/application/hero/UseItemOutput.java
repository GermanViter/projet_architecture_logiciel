package com.rpg.application.hero;

public record UseItemOutput(
        String equipmentId,
        int healed,
        HitPoints hitPoints
) {
    public record HitPoints(int current, int max) {}
}