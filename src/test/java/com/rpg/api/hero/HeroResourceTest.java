package com.rpg.api.hero;

import com.rpg.application.hero.CreateHeroOutput;
import com.rpg.application.hero.CreateHeroUseCase;
import com.rpg.application.hero.GetHeroDetailsUseCase;
import com.rpg.application.hero.ListHeroesUseCase;
import com.rpg.application.session.ConnectedPlayerFinder;
import com.rpg.domain.hero.HeroId;
import com.rpg.domain.hero.HeroName;
import com.rpg.domain.hero.role.CharacterRole;
import com.rpg.domain.hero.role.Warrior;
import com.rpg.domain.hero.species.Species;
import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class HeroResourceTest {

    @Mock
    private CreateHeroUseCase createHeroUseCase;

    @Mock
    private ListHeroesUseCase listHeroesUseCase;

    @Mock
    private GetHeroDetailsUseCase getHeroDetailsUseCase;

    @Mock
    private ConnectedPlayerFinder connectedPlayerFinder;

    @InjectMocks
    private HeroResource heroResource;

    @Test
    void createHero_validRequest_returns201WithLocation() {
        HeroId heroId = HeroId.of("h-test");
        CreateHeroOutput output = new CreateHeroOutput(
                heroId,
                new HeroName("TestHero"),
                Species.HUMAN,
                new Warrior(),
                1, 0, 12, 12, "player1"
        );
        when(createHeroUseCase.execute(any())).thenReturn(output);
        when(connectedPlayerFinder.findPlayerId(anyString())).thenReturn("player1");

        CreateHeroRequest request = new CreateHeroRequest();
        request.name = "TestHero";
        request.species = "HUMAN";
        request.heroClass = "WARRIOR";
        request.abilities = java.util.Map.of(
                com.rpg.domain.hero.characteristics.Characteristics.STRENGTH, 10,
                com.rpg.domain.hero.characteristics.Characteristics.DEXTERITY, 10,
                com.rpg.domain.hero.characteristics.Characteristics.CONSTITUTION, 10,
                com.rpg.domain.hero.characteristics.Characteristics.INTELLIGENCE, 10,
                com.rpg.domain.hero.characteristics.Characteristics.WISDOM, 10,
                com.rpg.domain.hero.characteristics.Characteristics.CHARISMA, 10
        );

        Response response = heroResource.createHero(request, "Bearer token123");

        assertThat(response.getStatus()).isEqualTo(201);
        assertThat(response.getHeaderString("Location")).contains("/heroes/h-test");
    }

    @Test
    void createHero_invalidSpecies_throwsIllegalArgumentException() {
        CreateHeroRequest request = new CreateHeroRequest();
        request.name = "TestHero";
        request.species = "INVALID";
        request.heroClass = "WARRIOR";
        request.abilities = java.util.Map.of(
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
        request.heroClass = "INVALID";
        request.abilities = java.util.Map.of(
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