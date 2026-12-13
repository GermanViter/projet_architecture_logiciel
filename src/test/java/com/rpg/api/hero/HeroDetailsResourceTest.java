package com.rpg.api.hero;

import com.rpg.api.FallbackExceptionMapper;
import com.rpg.api.JsonbContextResolver;
import com.rpg.api.session.InvalidSessionExceptionMapper;
import com.rpg.domain.game.GameRepository;
import com.rpg.domain.hero.Hero;
import com.rpg.domain.hero.HeroId;
import com.rpg.domain.hero.HeroName;
import com.rpg.domain.hero.HeroRepository;
import com.rpg.domain.hero.characteristics.Characteristic;
import com.rpg.domain.hero.characteristics.Characteristics;
import com.rpg.domain.hero.role.Warrior;
import com.rpg.domain.hero.species.Species;
import com.rpg.domain.lobby.LobbyRepository;
import com.rpg.domain.player.Email;
import com.rpg.domain.player.PlayerRepository;
import com.rpg.domain.session.SessionRepository;
import com.rpg.domain.session.SessionToken;
import com.rpg.infrastructure.equipment.StarterEquipmentCatalogue;
import com.rpg.infrastructure.game.GameRegistry;
import com.rpg.infrastructure.lobby.LobbyRegistry;
import jakarta.json.Json;
import jakarta.json.JsonObject;
import jakarta.ws.rs.core.Application;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.Response;
import org.glassfish.jersey.server.ResourceConfig;
import org.glassfish.jersey.test.JerseyTest;
import org.glassfish.jersey.test.TestProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.StringReader;
import java.util.List;
import java.util.Optional;

import static com.google.common.truth.Truth.assertThat;
import static com.rpg.domain.player.fixtures.EmailFixture.anEmail;
import static com.rpg.domain.player.fixtures.PlayerFixture.aPlayer;
import static com.rpg.domain.player.fixtures.PseudonymFixture.OTHER_VALUE;
import static com.rpg.domain.player.fixtures.PseudonymFixture.VALID_VALUE;
import static com.rpg.domain.session.fixtures.SessionTokenFixture.VALID_TOKEN;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.when;

class HeroDetailsResourceTest extends JerseyTest {
    private static final PlayerRepository PLAYERS = mock(PlayerRepository.class);
    private static final SessionRepository SESSIONS = mock(SessionRepository.class);
    private static final LobbyRepository LOBBIES = new LobbyRegistry();
    private static final GameRepository GAMES = new GameRegistry();
    private static final HeroRepository HEROES = mock(HeroRepository.class);

    @Override
    protected Application configure() {
        ResourceConfig config = new ResourceConfig();
        new HeroInstaller(HEROES, HEROES, StarterEquipmentCatalogue.create(), PLAYERS, SESSIONS, LOBBIES, GAMES)
                .install(config);
        config.register(new InvalidSessionExceptionMapper());
        config.register(new JsonbContextResolver());
        config.register(new FallbackExceptionMapper());
        forceSet(TestProperties.CONTAINER_PORT, "0");
        return config;
    }

    @BeforeEach
    void setUpData() {
        reset(PLAYERS, SESSIONS, HEROES);
        Email email = anEmail();
        when(SESSIONS.findEmailByToken(SessionToken.of(VALID_TOKEN))).thenReturn(Optional.of(email));
        when(PLAYERS.findByEmail(email)).thenReturn(Optional.of(aPlayer()));
    }

    @Test
    void getHeroDetails_ownedHero_returns200WithHeroSheet() {
        HeroId id = HeroId.of("h-thorin");
        Hero hero = createHero("h-thorin", VALID_VALUE, "Thorin");
        when(HEROES.findById(id)).thenReturn(Optional.of(hero));

        try (Response response = target("heroes/h-thorin").request()
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + VALID_TOKEN)
                .get()) {
            assertThat(response.getStatus()).isEqualTo(Response.Status.OK.getStatusCode());

            JsonObject body = Json.createReader(new StringReader(response.readEntity(String.class))).readObject();
            assertThat(body.getString("id")).isEqualTo("h-thorin");
            assertThat(body.getString("playerId")).isEqualTo(VALID_VALUE);
            assertThat(body.getString("name")).isEqualTo("Thorin");
            assertThat(body.getString("species")).isEqualTo("DWARF");
            assertThat(body.getString("heroClass")).isEqualTo("WARRIOR");
            assertThat(body.getInt("level")).isEqualTo(1);
            assertThat(body.getInt("experience")).isEqualTo(0);
            assertThat(body.getJsonObject("abilities").getJsonObject("strength").getInt("score")).isEqualTo(16);
            assertThat(body.getJsonObject("abilities").getJsonObject("strength").getInt("modifier")).isEqualTo(3);
            assertThat(body.getJsonObject("hitPoints").getInt("current")).isEqualTo(hero.maxHp());
            assertThat(body.getJsonObject("hitPoints").getInt("max")).isEqualTo(hero.maxHp());
            assertThat(body.getJsonArray("inventory")).hasSize(2);
        }
    }

    @Test
    void getHeroDetails_otherPlayersHero_returns403() {
        HeroId id = HeroId.of("h-other");
        when(HEROES.findById(id)).thenReturn(Optional.of(createHero("h-other", OTHER_VALUE, "Elowen")));

        try (Response response = target("heroes/h-other").request()
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + VALID_TOKEN)
                .get()) {
            assertThat(response.getStatus()).isEqualTo(Response.Status.FORBIDDEN.getStatusCode());
            JsonObject body = Json.createReader(new StringReader(response.readEntity(String.class))).readObject();
            assertThat(body.getString("error")).isEqualTo("FORBIDDEN");
        }
    }

    @Test
    void getHeroDetails_unknownHero_returns404() {
        when(HEROES.findById(HeroId.of("unknown-id"))).thenReturn(Optional.empty());

        try (Response response = target("heroes/unknown-id").request()
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + VALID_TOKEN)
                .get()) {
            assertThat(response.getStatus()).isEqualTo(Response.Status.NOT_FOUND.getStatusCode());
            JsonObject body = Json.createReader(new StringReader(response.readEntity(String.class))).readObject();
            assertThat(body.getString("error")).isEqualTo("HERO_NOT_FOUND");
        }
    }

    @Test
    void getHeroDetails_missingAuth_returns401() {
        try (Response response = target("heroes/h-thorin").request().get()) {
            assertThat(response.getStatus()).isEqualTo(Response.Status.UNAUTHORIZED.getStatusCode());
            JsonObject body = Json.createReader(new StringReader(response.readEntity(String.class))).readObject();
            assertThat(body.getString("error")).isEqualTo("NOT_AUTHENTICATED");
        }
    }

    private Hero createHero(String id, String ownerId, String name) {
        List<Characteristic> stats = List.of(
                new Characteristic(Characteristics.STRENGTH, 16),
                new Characteristic(Characteristics.DEXTERITY, 12),
                new Characteristic(Characteristics.CONSTITUTION, 16),
                new Characteristic(Characteristics.INTELLIGENCE, 8),
                new Characteristic(Characteristics.WISDOM, 10),
                new Characteristic(Characteristics.CHARISMA, 10)
        );
        return new Hero(HeroId.of(id), ownerId, new HeroName(name), Species.DWARF, stats, new Warrior());
    }
}