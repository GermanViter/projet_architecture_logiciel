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
import jakarta.json.JsonArray;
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

class EquipmentCatalogueResourceTest extends JerseyTest {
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
    void prepareRepositories() {
        reset(PLAYERS, SESSIONS);
        Email email = anEmail();
        when(SESSIONS.findEmailByToken(SessionToken.of(VALID_TOKEN))).thenReturn(Optional.of(email));
        when(PLAYERS.findByEmail(email)).thenReturn(Optional.of(aPlayer()));
    }

    @Test
    void getEquipmentCatalogue_authenticatedPlayer_returnsAllEquipmentAsJson() {
        try (Response response = target("equipment").request()
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + VALID_TOKEN)
                .get()) {
            JsonArray body = Json.createReader(new StringReader(response.readEntity(String.class))).readArray();

            assertOkResponse(response);
            assertCatalogueIdsInOrder(body);
            assertWeapon(body);
            assertArmors(body);
            assertPotion(body);
        }
    }

    private void assertOkResponse(Response response) {
        assertThat(response.getStatus()).isEqualTo(Response.Status.OK.getStatusCode());
    }

    private void assertCatalogueIdsInOrder(JsonArray body) {
        assertThat(body.getValuesAs(JsonObject.class).stream()
                .map(equipment -> equipment.getString("id")).toList())
                .containsExactly("longsword", "axe", "mace", "dagger", "bow", "staff",
                        "leather-armor", "chain-mail", "healing-potion")
                .inOrder();
    }

    private void assertWeapon(JsonArray body) {
        JsonObject longSword = equipmentWithId(body, "longsword");
        assertThat(longSword.getString("name")).isEqualTo("Épée longue");
        assertThat(longSword.getString("type")).isEqualTo("WEAPON");
        assertThat(longSword.getString("damageDie")).isEqualTo("1d8");
        assertThat(longSword.getString("ability")).isEqualTo("STRENGTH");
    }

    private void assertArmors(JsonArray body) {
        JsonObject leatherArmor = equipmentWithId(body, "leather-armor");
        assertThat(leatherArmor.getString("category")).isEqualTo("LIGHT");
        assertThat(leatherArmor.getInt("baseArmorClass")).isEqualTo(11);
        assertThat(leatherArmor.getString("ability")).isEqualTo("DEXTERITY");

        JsonObject chainMail = equipmentWithId(body, "chain-mail");
        assertThat(chainMail.getString("category")).isEqualTo("HEAVY");
        assertThat(chainMail.getInt("baseArmorClass")).isEqualTo(16);
        assertThat(chainMail.isNull("ability")).isTrue();
    }

    private void assertPotion(JsonArray body) {
        JsonObject healingPotion = equipmentWithId(body, "healing-potion");
        assertThat(healingPotion.getString("type")).isEqualTo("POTION");
        assertThat(healingPotion.getString("healing")).isEqualTo("2d4 + 2");
    }

    @Test
    void getEquipmentCatalogue_missingAuthorization_returns401() {
        try (Response response = target("equipment").request().get()) {
            JsonObject body = Json.createReader(new StringReader(response.readEntity(String.class))).readObject();

            assertThat(response.getStatus()).isEqualTo(Response.Status.UNAUTHORIZED.getStatusCode());
            assertThat(body.getString("error")).isEqualTo("NOT_AUTHENTICATED");
        }
    }

    private JsonObject equipmentWithId(JsonArray equipment, String id) {
        return equipment.getValuesAs(JsonObject.class).stream()
                .filter(entry -> entry.getString("id").equals(id))
                .findFirst()
                .orElseThrow();
    }
}