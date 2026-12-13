package com.rpg.api.hero;

import com.rpg.application.hero.CreateHeroOutput;
import com.rpg.application.hero.CreateHeroUseCase;
import com.rpg.domain.hero.HeroName;
import com.rpg.domain.hero.role.CharacterRole;
import com.rpg.domain.hero.role.Warrior;
import com.rpg.domain.hero.species.Species;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriBuilder;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class HeroResourceTest {

    @Mock
    private CreateHeroUseCase createHeroUseCase;

    @InjectMocks
    private HeroResource heroResource;

    @Test
    void createHero_validRequest_returns201WithLocation() {
        CreateHeroOutput output = new CreateHeroOutput(
                new HeroName("TestHero"),
                Species.HUMAN,
                new Warrior(),
                1, 0, 12, 12, "player1"
        );
        when(createHeroUseCase.execute(any())).thenReturn(output);

        CreateHeroRequest request = new CreateHeroRequest();
        request.name = "TestHero";
        request.species = "HUMAN";
        request.role = "WARRIOR";
        request.abilityScores = java.util.Map.of(
                com.rpg.domain.hero.characteristics.Characteristics.STRENGTH, 10,
                com.rpg.domain.hero.characteristics.Characteristics.DEXTERITY, 10,
                com.rpg.domain.hero.characteristics.Characteristics.CONSTITUTION, 10,
                com.rpg.domain.hero.characteristics.Characteristics.INTELLIGENCE, 10,
                com.rpg.domain.hero.characteristics.Characteristics.WISDOM, 10,
                com.rpg.domain.hero.characteristics.Characteristics.CHARISMA, 10
        );

        Response response = heroResource.createHero(request, "Bearer token123");

        assertThat(response.getStatus()).isEqualTo(201);
        assertThat(response.getHeaderString("Location")).contains("/heroes/TestHero");
    }

    @Test
    void createHero_invalidSpecies_throwsIllegalArgumentException() {
        CreateHeroRequest request = new CreateHeroRequest();
        request.name = "TestHero";
        request.species = "INVALID";
        request.role = "WARRIOR";
        request.abilityScores = java.util.Map.of(
                com.rpg.domain.hero.characteristics.Characteristics.STRENGTH, 10,
                com.rpg.domain.hero.characteristics.Characteristics.DEXTERITY, 10,
                com.rpg.domain.hero.characteristics.Characteristics.CONSTITUTION, 10,
                com.rpg.domain.hero.characteristics.Characteristics.INTELLIGENCE, 10,
                com.rpg.domain.hero.characteristics.Characteristics.WISDOM, 10,
                com.rpg.domain.hero.characteristics.Characteristics.CHARISMA, 10
        );

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> heroResource.createHero(request, "Bearer token123"));

        assertThat(exception.getMessage()).contains("Invalid species: INVALID");
    }

    @Test
    void createHero_invalidRole_throwsIllegalArgumentException() {
        CreateHeroRequest request = new CreateHeroRequest();
        request.name = "TestHero";
        request.species = "HUMAN";
        request.role = "INVALID";
        request.abilityScores = java.util.Map.of(
                com.rpg.domain.hero.characteristics.Characteristics.STRENGTH, 10,
                com.rpg.domain.hero.characteristics.Characteristics.DEXTERITY, 10,
                com.rpg.domain.hero.characteristics.Characteristics.CONSTITUTION, 10,
                com.rpg.domain.hero.characteristics.Characteristics.INTELLIGENCE, 10,
                com.rpg.domain.hero.characteristics.Characteristics.WISDOM, 10,
                com.rpg.domain.hero.characteristics.Characteristics.CHARISMA, 10
        );

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> heroResource.createHero(request, "Bearer token123"));

        assertThat(exception.getMessage()).contains("Invalid role: INVALID");
    }
}