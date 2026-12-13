package com.rpg.api.hero;

import jakarta.validation.constraints.NotNull;

public record AddItemRequest(@NotNull String equipmentId) {}