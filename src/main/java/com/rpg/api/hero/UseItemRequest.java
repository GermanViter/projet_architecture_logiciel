package com.rpg.api.hero;

import jakarta.validation.constraints.NotNull;

public record UseItemRequest(@NotNull String equipmentId) {}