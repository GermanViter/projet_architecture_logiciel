package com.rpg.api.hero;

import jakarta.validation.constraints.NotNull;

import java.util.Map;

public final class CreateHeroRequest {
    @NotNull
    public String name;

    @NotNull
    public String species;

    @NotNull
    public String heroClass;

    @NotNull
    public Map<String, Integer> abilities;
}
