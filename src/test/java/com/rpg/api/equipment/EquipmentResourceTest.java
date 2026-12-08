package com.rpg.api.equipment;

import com.rpg.api.FallbackExceptionMapper;
import com.rpg.api.JsonbContextResolver;
import com.rpg.api.session.InvalidSessionExceptionMapper;
import com.rpg.domain.player.Email;
import com.rpg.domain.player.PlayerRepository;
import com.rpg.domain.session.SessionRepository;
import com.rpg.domain.session.SessionToken;
import com.rpg.infrastructure.equipment.StarterEquipmentCatalogue;
import jakarta.json.Json;
import jakarta.json.JsonObject;
import jakarta.ws.rs.core.Application;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.Response;
import org.glassfish.jersey.server.ResourceConfig;
import org.glassfish.jersey.test.JerseyTest;
import org.glassfish.jersey.test.TestProperties;
import org.junit.jupiter.api.AfterEach;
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

class EquipmentResourceTest extends JerseyTest {
    private static final PlayerRepository PLAYERS = mock(PlayerRepository.class);
    private static final SessionRepository SESSIONS = mock(SessionRepository.class);

    @Override
    protected Application configure() {
        ResourceConfig config = new ResourceConfig();
        new EquipmentInstaller(StarterEquipmentCatalogue.create(), PLAYERS, SESSIONS).install(config);
        config.register(new InvalidSessionExceptionMapper());
        config.register(new JsonbContextResolver());
        config.register(new FallbackExceptionMapper());
        forceSet(TestProperties.CONTAINER_PORT, "0");
        return config;
    }

    @BeforeEach
    void startServer() throws Exception {
        reset(PLAYERS, SESSIONS);
        Email email = anEmail();
        when(SESSIONS.findEmailByToken(SessionToken.of(VALID_TOKEN))).thenReturn(Optional.of(email));
        when(PLAYERS.findByEmail(email)).thenReturn(Optional.of(aPlayer()));
        super.setUp();
    }

    @AfterEach
    void stopServer() throws Exception {
        super.tearDown();
    }

    @Test
    void getEquipmentDetails_knownEquipment_returnsDetails() {
        try (Response response = target("equipment/chain-mail").request()
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + VALID_TOKEN)
                .get()) {
            JsonObject body = Json.createReader(new StringReader(response.readEntity(String.class))).readObject();

            assertThat(response.getStatus()).isEqualTo(Response.Status.OK.getStatusCode());
            assertThat(body.getString("id")).isEqualTo("chain-mail");
            assertThat(body.getString("name")).isEqualTo("Armure de mailles");
            assertThat(body.getString("type")).isEqualTo("ARMOR");
            assertThat(body.getString("category")).isEqualTo("HEAVY");
            assertThat(body.getInt("baseArmorClass")).isEqualTo(16);
            assertThat(body.isNull("ability")).isTrue();
        }
    }

    @Test
    void getEquipmentDetails_unknownEquipment_returns404() {
        try (Response response = target("equipment/unknown").request()
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + VALID_TOKEN)
                .get()) {
            JsonObject body = Json.createReader(new StringReader(response.readEntity(String.class))).readObject();

            assertThat(response.getStatus()).isEqualTo(Response.Status.NOT_FOUND.getStatusCode());
            assertThat(body.getString("error")).isEqualTo("EQUIPMENT_NOT_FOUND");
        }
    }

    @Test
    void getEquipmentDetails_missingAuthorization_returns401() {
        try (Response response = target("equipment/chain-mail").request().get()) {
            JsonObject body = Json.createReader(new StringReader(response.readEntity(String.class))).readObject();

            assertThat(response.getStatus()).isEqualTo(Response.Status.UNAUTHORIZED.getStatusCode());
            assertThat(body.getString("error")).isEqualTo("NOT_AUTHENTICATED");
        }
    }
}