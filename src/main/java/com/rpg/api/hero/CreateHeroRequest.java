package com.rpg.api.hero;

import com.rpg.domain.hero.characteristics.Characteristics;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.Map;

public final class CreateHeroRequest {
    @NotNull
    @Size(min = 2, max = 30)
    public String name;

    @NotNull
    public String species; // "HUMAN", "ELF", "DWARF", "ORC"

    @NotNull
    public String role; // "WARRIOR", "RANGER"

    @NotNull
    @Valid
    public Map<Characteristics, Integer> abilityScores;

    // No playerId in request - extracted from Bearer token
}