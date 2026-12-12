package com.rpg.api.hero;

import com.rpg.api.FallbackExceptionMapper;
import com.rpg.api.JsonbContextResolver;
import com.rpg.api.session.InvalidSessionExceptionMapper;
import com.rpg.domain.hero.HeroRepository;
import com.rpg.domain.item.EquipmentRepository;
import com.rpg.domain.player.Email;
import com.rpg.domain.player.PlayerRepository;
import com.rpg.domain.session.SessionRepository;
import com.rpg.domain.session.SessionToken;
import com.rpg.infrastructure.equipment.StarterEquipmentCatalogue;
import com.rpg.infrastructure.hero.StarterHeroCatalogue;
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
import java.util.Optional;

import static com.google.common.truth.Truth.assertThat;
import static com.rpg.domain.player.fixtures.EmailFixture.anEmail;
import static com.rpg.domain.player.fixtures.PlayerFixture.aPlayer;
import static com.rpg.domain.session.fixtures.SessionTokenFixture.VALID_TOKEN;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.when;

class HeroInventoryResourceTest extends JerseyTest {
    private static final PlayerRepository PLAYERS = mock(PlayerRepository.class);
    private static final SessionRepository SESSIONS = mock(SessionRepository.class);
    private static HeroRepository HERO_CATALOGUE;
    private static EquipmentRepository EQUIP_CATALOGUE;

    @Override
    protected Application configure() {
        HERO_CATALOGUE = StarterHeroCatalogue.create();
        EQUIP_CATALOGUE = StarterEquipmentCatalogue.create();
        ResourceConfig config = new ResourceConfig();
        new HeroInstaller(HERO_CATALOGUE, EQUIP_CATALOGUE, PLAYERS, SESSIONS).install(config);
        config.register(new InvalidSessionExceptionMapper());
        config.register(new JsonbContextResolver());
        config.register(new FallbackExceptionMapper());
        forceSet(TestProperties.CONTAINER_PORT, "0");
        return config;
    }

    @BeforeEach
    void prepareRepositories() {
        reset(PLAYERS, SESSIONS);
        Email email = anEmail();
        when(SESSIONS.findEmailByToken(SessionToken.of(VALID_TOKEN))).thenReturn(Optional.of(email));
        when(PLAYERS.findByEmail(email)).thenReturn(Optional.of(aPlayer()));
    }

    @Test
    void addItemToInventory_validRequest_returns201WithUpdatedHero() {
        String heroId = findHeroId("Aldric");

        try (Response response = target("heroes/" + heroId + "/inventory").request()
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + VALID_TOKEN)
                .post(jakarta.ws.rs.client.Entity.json(new AddItemRequest("axe")))) {

            assertThat(response.getStatus()).isEqualTo(Response.Status.CREATED.getStatusCode());

            JsonObject body = Json.createReader(new StringReader(response.readEntity(String.class))).readObject();

            assertThat(body.getString("heroId")).isEqualTo(heroId);
            assertThat(body.getString("name")).isEqualTo("Aldric");
            assertThat(body.getInt("level")).isEqualTo(1);

            var inventory = body.getJsonArray("inventory");
            assertThat(inventory.size()).isEqualTo(3); // 2 starter items + 1 added

            // Find the newly added axe in inventory
            boolean foundAxe = false;
            for (int i = 0; i < inventory.size(); i++) {
                JsonObject item = inventory.getJsonObject(i);
                if ("axe".equals(item.getString("equipmentId"))) {
                    foundAxe = true;
                    assertThat(item.getString("name")).isEqualTo("Hache");
                    assertThat(item.getString("type")).isEqualTo("WEAPON");
                    break;
                }
            }
            assertThat(foundAxe).isTrue();
        }
    }

    @Test
    void addItemToInventory_unknownHero_returns404() {
        try (Response response = target("heroes/unknown-hero-id/inventory").request()
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + VALID_TOKEN)
                .post(jakarta.ws.rs.client.Entity.json(new AddItemRequest("axe")))) {

            assertThat(response.getStatus()).isEqualTo(Response.Status.NOT_FOUND.getStatusCode());

            JsonObject body = Json.createReader(new StringReader(response.readEntity(String.class))).readObject();
            assertThat(body.getString("error")).isEqualTo("HERO_NOT_FOUND");
        }
    }

    @Test
    void addItemToInventory_unknownEquipment_returns404() {
        String heroId = findHeroId("Aldric");

        try (Response response = target("heroes/" + heroId + "/inventory").request()
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + VALID_TOKEN)
                .post(jakarta.ws.rs.client.Entity.json(new AddItemRequest("unknown-equipment")))) {

            assertThat(response.getStatus()).isEqualTo(Response.Status.NOT_FOUND.getStatusCode());

            JsonObject body = Json.createReader(new StringReader(response.readEntity(String.class))).readObject();
            assertThat(body.getString("error")).isEqualTo("EQUIPMENT_NOT_FOUND");
        }
    }

    @Test
    void addItemToInventory_missingAuthorization_returns401() {
        String heroId = findHeroId("Aldric");

        try (Response response = target("heroes/" + heroId + "/inventory").request()
                .post(jakarta.ws.rs.client.Entity.json(new AddItemRequest("axe")))) {

            assertThat(response.getStatus()).isEqualTo(Response.Status.UNAUTHORIZED.getStatusCode());

            JsonObject body = Json.createReader(new StringReader(response.readEntity(String.class))).readObject();
            assertThat(body.getString("error")).isEqualTo("NOT_AUTHENTICATED");
        }
    }

    @Test
    void addItemToInventory_invalidRequestMissingEquipmentId_returns400() {
        String heroId = findHeroId("Aldric");

        try (Response response = target("heroes/" + heroId + "/inventory").request()
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + VALID_TOKEN)
                .post(jakarta.ws.rs.client.Entity.json("{}"))) {

            assertThat(response.getStatus()).isEqualTo(Response.Status.BAD_REQUEST.getStatusCode());

            JsonObject body = Json.createReader(new StringReader(response.readEntity(String.class))).readObject();
            assertThat(body.getString("error")).isEqualTo("INVALID_REQUEST");
        }
    }

    private String findHeroId(String heroName) {
        return HERO_CATALOGUE.findByName(new com.rpg.domain.hero.HeroName(heroName))
                .map(hero -> hero.id().getValue())
                .orElseThrow(() -> new IllegalStateException("Hero not found: " + heroName));
    }
}