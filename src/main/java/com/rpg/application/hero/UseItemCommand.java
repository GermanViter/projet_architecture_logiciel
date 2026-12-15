package com.rpg.application.hero;

public record UseItemCommand(
    String token,
    String heroId,
    String equipmentId
) {}