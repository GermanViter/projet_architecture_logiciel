package com.rpg.application.hero;

import com.rpg.domain.hero.HeroId;
import com.rpg.domain.hero.HeroName;
import com.rpg.domain.hero.role.CharacterRole;
import com.rpg.domain.hero.species.Species;

import java.util.Objects;

public record CreateHeroOutput(
        HeroId id,
        HeroName name,
        Species species,
        CharacterRole role,
        int level,
        int experience,
        int currentHp,
        int maxHp,
        String playerId
) {
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CreateHeroOutput that)) return false;
        return level == that.level
                && experience == that.experience
                && currentHp == that.currentHp
                && maxHp == that.maxHp
                && Objects.equals(id, that.id)
                && Objects.equals(name, that.name)
                && species == that.species
                && role == that.role
                && Objects.equals(playerId, that.playerId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, species, role, level, experience, currentHp, maxHp, playerId);
    }
}