package com.rpg.application.hero;

import com.rpg.domain.hero.characteristics.Characteristics;
import com.rpg.domain.hero.role.CharacterRole;
import com.rpg.domain.hero.role.Ranger;
import com.rpg.domain.hero.role.Warrior;
import com.rpg.domain.hero.species.Species;

import java.util.Map;

import static com.rpg.domain.hero.fixtures.AbilityScoresFixture.AVERAGE_SCORE;
import static com.rpg.domain.hero.fixtures.AbilityScoresFixture.validScores;

public final class CreateHeroCommandBuilder {
    private String name = "TestHero";
    private Species species = Species.HUMAN;
    private CharacterRole role = new Warrior();
    private Map<Characteristics, Integer> abilityScores = validScores();
    private String playerId = "player1";

    private CreateHeroCommandBuilder() {}

    public static CreateHeroCommandBuilder aCreateHeroCommand() {
        return new CreateHeroCommandBuilder();
    }

    public CreateHeroCommandBuilder withName(String name) {
        this.name = name;
        return this;
    }

    public CreateHeroCommandBuilder withInvalidName() {
        this.name = "";
        return this;
    }

    public CreateHeroCommandBuilder withNameTooShort() {
        this.name = "A";
        return this;
    }

    public CreateHeroCommandBuilder withNameTooLong() {
        this.name = "A".repeat(31);
        return this;
    }

    public CreateHeroCommandBuilder withNameContainingDigits() {
        this.name = "Hero123";
        return this;
    }

    public CreateHeroCommandBuilder withSpecies(Species species) {
        this.species = species;
        return this;
    }

    public CreateHeroCommandBuilder withSpeciesString(String species) {
        this.species = Species.valueOf(species.toUpperCase());
        return this;
    }

    public CreateHeroCommandBuilder withRole(CharacterRole role) {
        this.role = role;
        return this;
    }

    public CreateHeroCommandBuilder withRanger() {
        this.role = new Ranger();
        return this;
    }

    public CreateHeroCommandBuilder withInvalidAbilityScores(Characteristics type, int invalidScore) {
        this.abilityScores = com.rpg.domain.hero.fixtures.AbilityScoresFixture.scoresWithInvalid(type, invalidScore);
        return this;
    }

    public CreateHeroCommandBuilder withIncompleteAbilityScores() {
        this.abilityScores = com.rpg.domain.hero.fixtures.AbilityScoresFixture.incompleteScores();
        return this;
    }

    public CreateHeroCommandBuilder withPlayerId(String playerId) {
        this.playerId = playerId;
        return this;
    }

    public CreateHeroCommand build() {
        return new CreateHeroCommand(name, species, role, abilityScores, playerId);
    }
}