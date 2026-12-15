package com.rpg.application.hero;

import com.rpg.domain.hero.species.Species;
import com.rpg.domain.hero.role.CharacterRole;
import com.rpg.domain.hero.characteristics.Characteristics;
import jakarta.validation.constraints.NotNull;

import java.util.Map;
import java.util.Objects;

public record CreateHeroCommand(
        @NotNull String name,
        @NotNull Species species,
        @NotNull CharacterRole role,
        @NotNull Map<Characteristics, Integer> abilityScores,
        @NotNull String playerId
) {
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CreateHeroCommand that)) return false;
        return Objects.equals(name, that.name)
                && species == that.species
                && role == that.role
                && Objects.equals(abilityScores, that.abilityScores)
                && Objects.equals(playerId, that.playerId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, species, role, abilityScores, playerId);
    }
}