package com.rpg.api.hero;

import com.rpg.application.hero.CreateHeroUseCase;
import com.rpg.application.hero.GetHeroDetailsUseCase;
import com.rpg.application.hero.ListHeroesUseCase;
import com.rpg.application.session.ConnectedPlayerFinder;
import com.rpg.domain.hero.Hero;
import com.rpg.domain.hero.HeroFactory;
import com.rpg.domain.hero.HeroName;
import com.rpg.domain.hero.HeroRegistry;
import com.rpg.domain.player.PlayerRepository;
import com.rpg.domain.session.SessionRepository;
import com.rpg.domain.session.SessionToken;
import com.rpg.infrastructure.equipment.StarterEquipmentCatalogue;
import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Map;
import java.util.Optional;

import static com.google.common.truth.Truth.assertThat;
import static com.rpg.domain.player.fixtures.EmailFixture.anEmail;
import static com.rpg.domain.player.fixtures.PlayerFixture.aPlayer;
import static com.rpg.domain.session.fixtures.SessionTokenFixture.VALID_TOKEN;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class HeroResourceTest {
    private static final String HERO_NAME = "TestHero";
    private static final String VALID_SPECIES = "HUMAN";
    private static final String VALID_ROLE = "WARRIOR";
    private static final String INVALID_VALUE = "INVALID";
    private static final String AUTHORIZATION = "Bearer " + VALID_TOKEN;
    private static final int AVERAGE_SCORE = 10;
    private static final int CREATED = 201;

    private final SessionRepository sessions = mock(SessionRepository.class);
    private final PlayerRepository players = mock(PlayerRepository.class);
    private final HeroRegistry createdHeroes = new HeroRegistry();
    private final HeroRegistry heroCatalogue = new HeroRegistry();

    private HeroResource heroResource;

    @BeforeEach
    void setUp() {
        when(sessions.findEmailByToken(SessionToken.of(VALID_TOKEN))).thenReturn(Optional.of(anEmail()));
        when(players.findByEmail(anEmail())).thenReturn(Optional.of(aPlayer()));

        ConnectedPlayerFinder connectedPlayers = new ConnectedPlayerFinder(sessions, players);
        heroResource = new HeroResource(
                new CreateHeroUseCase(createdHeroes, heroCatalogue, new HeroFactory()),
                new ListHeroesUseCase(connectedPlayers, createdHeroes),
                new GetHeroDetailsUseCase(connectedPlayers, createdHeroes, StarterEquipmentCatalogue.create()),
                connectedPlayers);
    }

    @Test
    void createHero_validRequest_returns201WithLocation() {
        Response response = heroResource.createHero(aRequest(VALID_SPECIES, VALID_ROLE), AUTHORIZATION);

        Hero created = createdHeroes.findByName(new HeroName(HERO_NAME)).orElseThrow();
        assertThat(response.getStatus()).isEqualTo(CREATED);
        assertThat(response.getHeaderString("Location")).contains("/heroes/" + created.id().getValue());
    }

    @ParameterizedTest
    @ValueSource(strings = {"WARRIOR", "RANGER", "MAGE", "CLERIC"})
    void createHero_everyClass_returns201(String heroClass) {
        Response response = heroResource.createHero(aRequest(VALID_SPECIES, heroClass), AUTHORIZATION);

        assertThat(response.getStatus()).isEqualTo(CREATED);
    }

    @Test
    void createHero_invalidSpecies_throwsInvalidHeroParameterException() {
        InvalidHeroParameterException exception = assertThrows(InvalidHeroParameterException.class,
                () -> heroResource.createHero(aRequest(INVALID_VALUE, VALID_ROLE), AUTHORIZATION));

        assertThat(exception.getMessage()).contains("Invalid species: " + INVALID_VALUE);
    }

    @Test
    void createHero_invalidRole_throwsInvalidHeroParameterException() {
        InvalidHeroParameterException exception = assertThrows(InvalidHeroParameterException.class,
                () -> heroResource.createHero(aRequest(VALID_SPECIES, INVALID_VALUE), AUTHORIZATION));

        assertThat(exception.getMessage()).contains("Invalid role: " + INVALID_VALUE);
    }

    private static CreateHeroRequest aRequest(String species, String heroClass) {
        CreateHeroRequest request = new CreateHeroRequest();
        request.name = HERO_NAME;
        request.species = species;
        request.heroClass = heroClass;
        request.abilities = Map.of(
                "strength", AVERAGE_SCORE,
                "dexterity", AVERAGE_SCORE,
                "constitution", AVERAGE_SCORE,
                "intelligence", AVERAGE_SCORE,
                "wisdom", AVERAGE_SCORE,
                "charisma", AVERAGE_SCORE
        );
        return request;
    }
}
