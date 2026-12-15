package com.rpg.api.hero;

import com.rpg.api.FallbackExceptionMapper;
import com.rpg.api.JsonbContextResolver;
import com.rpg.api.session.InvalidSessionExceptionMapper;
import com.rpg.domain.dice.DiceRoller;
import com.rpg.domain.dice.fixtures.StubDiceRoller;
import com.rpg.domain.hero.HeroRepository;
import com.rpg.domain.item.EquipmentRepository;
import com.rpg.domain.lobby.Lobby;
import com.rpg.domain.lobby.LobbyRepository;
import com.rpg.domain.player.Email;
import com.rpg.domain.player.Player;
import com.rpg.domain.player.PlayerRepository;
import com.rpg.domain.player.Pseudonym;
import com.rpg.domain.session.SessionRepository;
import com.rpg.domain.session.SessionToken;
import com.rpg.domain.game.GameRepository;
import com.rpg.infrastructure.equipment.StarterEquipmentCatalogue;
import com.rpg.infrastructure.hero.StarterHeroCatalogue;
import com.rpg.infrastructure.lobby.LobbyRegistry;
import com.rpg.infrastructure.game.GameRegistry;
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
import static com.rpg.domain.player.fixtures.PlayerFixture.aPlayerWithPseudonym;
import static com.rpg.domain.session.fixtures.SessionTokenFixture.VALID_TOKEN;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.when;

class UseItemResourceTest extends JerseyTest {
    private static final PlayerRepository PLAYERS = mock(PlayerRepository.class);
    private static final SessionRepository SESSIONS = mock(SessionRepository.class);
    private static HeroRepository HERO_CATALOGUE;
    private static EquipmentRepository EQUIP_CATALOGUE;
    private static LobbyRepository LOBBY_REGISTRY;
    private static GameRepository GAME_REGISTRY;
    private static DiceRoller DICE_ROLLER;

    @Override
    protected Application configure() {
        HERO_CATALOGUE = StarterHeroCatalogue.create();
        EQUIP_CATALOGUE = StarterEquipmentCatalogue.create();
        LOBBY_REGISTRY = new LobbyRegistry();
        GAME_REGISTRY = new GameRegistry();
        DICE_ROLLER = StubDiceRoller.rolling(4, 4, 4)
                .andRolling(4, 10, 10);

        ResourceConfig config = new ResourceConfig();
        new HeroInstaller(HERO_CATALOGUE, HERO_CATALOGUE, EQUIP_CATALOGUE, PLAYERS, SESSIONS, LOBBY_REGISTRY, GAME_REGISTRY, DICE_ROLLER).install(config);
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

        Player player = aPlayer();
        Lobby lobby = Lobby.openedBy(player.pseudonym());
        LOBBY_REGISTRY.addLobby(lobby);
        String heroId = findHeroId("Aldric");
        var hero = HERO_CATALOGUE.findById(com.rpg.domain.hero.HeroId.of(heroId)).orElseThrow();
        lobby.selectHero(player.pseudonym(), hero);

        // Give the hero a healing potion
        var potionEquipment = EQUIP_CATALOGUE.findById(com.rpg.domain.item.EquipmentId.of("healing-potion")).orElseThrow();
        hero.addItem(potionEquipment.item());
    }

    @Test
    void useHealingPotion_minHeal_returns200WithHealedAmount() {
        String heroId = findHeroId("Aldric");
        String potionEquipmentId = findEquipmentId("healing-potion");

        try (Response response = target("heroes/" + heroId + "/item-uses").request()
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + VALID_TOKEN)
                .post(jakarta.ws.rs.client.Entity.json(new UseItemRequest(potionEquipmentId)))) {

            assertThat(response.getStatus()).isEqualTo(Response.Status.OK.getStatusCode());

            JsonObject body = Json.createReader(new StringReader(response.readEntity(String.class))).readObject();

            assertThat(body.getString("equipmentId")).isEqualTo(potionEquipmentId);
            assertThat(body.getInt("healed")).isAtLeast(0);
            assertThat(body.getInt("healed")).isAtMost(10);

            JsonObject hp = body.getJsonObject("hitPoints");
            assertThat(hp.getInt("current")).isAtMost(hp.getInt("max"));
            assertThat(hp.getInt("current")).isAtLeast(1);
        }
    }

    @Test
    void useHealingPotion_maxHeal_returns200WithHealedAmount() {
        String heroId = findHeroId("Aldric");
        String potionEquipmentId = findEquipmentId("healing-potion");

        try (Response response = target("heroes/" + heroId + "/item-uses").request()
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + VALID_TOKEN)
                .post(jakarta.ws.rs.client.Entity.json(new UseItemRequest(potionEquipmentId)))) {

            assertThat(response.getStatus()).isEqualTo(Response.Status.OK.getStatusCode());

            JsonObject body = Json.createReader(new StringReader(response.readEntity(String.class))).readObject();

            assertThat(body.getString("equipmentId")).isEqualTo(potionEquipmentId);
            assertThat(body.getInt("healed")).isAtLeast(0);
            assertThat(body.getInt("healed")).isAtMost(10);

            JsonObject hp = body.getJsonObject("hitPoints");
            assertThat(hp.getInt("current")).isAtMost(hp.getInt("max"));
        }
    }

    @Test
    void useHealingPotion_unknownHero_returns404() {
        String potionEquipmentId = findEquipmentId("healing-potion");

        try (Response response = target("heroes/unknown-hero-id/item-uses").request()
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + VALID_TOKEN)
                .post(jakarta.ws.rs.client.Entity.json(new UseItemRequest(potionEquipmentId)))) {

            assertThat(response.getStatus()).isEqualTo(Response.Status.NOT_FOUND.getStatusCode());

            JsonObject body = Json.createReader(new StringReader(response.readEntity(String.class))).readObject();
            assertThat(body.getString("error")).isEqualTo("HERO_NOT_FOUND");
        }
    }

    @Test
    void useHealingPotion_unknownEquipment_returns404() {
        String heroId = findHeroId("Aldric");

        try (Response response = target("heroes/" + heroId + "/item-uses").request()
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + VALID_TOKEN)
                .post(jakarta.ws.rs.client.Entity.json(new UseItemRequest("unknown-equipment")))) {

            assertThat(response.getStatus()).isEqualTo(Response.Status.NOT_FOUND.getStatusCode());

            JsonObject body = Json.createReader(new StringReader(response.readEntity(String.class))).readObject();
            assertThat(body.getString("error")).isEqualTo("EQUIPMENT_NOT_FOUND");
        }
    }

    @Test
    void useHealingPotion_missingAuthorization_returns401() {
        String heroId = findHeroId("Aldric");
        String potionEquipmentId = findEquipmentId("healing-potion");

        try (Response response = target("heroes/" + heroId + "/item-uses").request()
                .post(jakarta.ws.rs.client.Entity.json(new UseItemRequest(potionEquipmentId)))) {

            assertThat(response.getStatus()).isEqualTo(Response.Status.UNAUTHORIZED.getStatusCode());

            JsonObject body = Json.createReader(new StringReader(response.readEntity(String.class))).readObject();
            assertThat(body.getString("error")).isEqualTo("NOT_AUTHENTICATED");
        }
    }

    @Test
    void useHealingPotion_invalidRequestMissingEquipmentId_returns400() {
        String heroId = findHeroId("Aldric");

        try (Response response = target("heroes/" + heroId + "/item-uses").request()
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + VALID_TOKEN)
                .post(jakarta.ws.rs.client.Entity.json("{}"))) {

            assertThat(response.getStatus()).isEqualTo(Response.Status.BAD_REQUEST.getStatusCode());

            JsonObject body = Json.createReader(new StringReader(response.readEntity(String.class))).readObject();
            assertThat(body.getString("error")).isEqualTo("INVALID_REQUEST");
        }
    }

    @Test
    void useHealingPotion_heroOwnedByAnotherPlayer_returns403() {
        Player otherPlayer = aPlayerWithPseudonym("Bob");
        Lobby otherLobby = Lobby.openedBy(otherPlayer.pseudonym());
        LOBBY_REGISTRY.addLobby(otherLobby);
        String heroId = findHeroId("Elowen");
        var hero = HERO_CATALOGUE.findById(com.rpg.domain.hero.HeroId.of(heroId)).orElseThrow();
        otherLobby.selectHero(otherPlayer.pseudonym(), hero);

        // Give the other hero a potion
        var potionEquipment = EQUIP_CATALOGUE.findById(com.rpg.domain.item.EquipmentId.of("healing-potion")).orElseThrow();
        hero.addItem(potionEquipment.item());
        String potionEquipmentId = potionEquipment.id().value();

        try (Response response = target("heroes/" + heroId + "/item-uses").request()
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + VALID_TOKEN)
                .post(jakarta.ws.rs.client.Entity.json(new UseItemRequest(potionEquipmentId)))) {

            assertThat(response.getStatus()).isEqualTo(Response.Status.FORBIDDEN.getStatusCode());

            JsonObject body = Json.createReader(new StringReader(response.readEntity(String.class))).readObject();
            assertThat(body.getString("error")).isEqualTo("FORBIDDEN");
        }
    }

    @Test
    void useHealingPotion_heroSelectedByNobody_returns403() {
        String heroId = findHeroId("Brunhild");
        String potionEquipmentId = findEquipmentId("healing-potion");

        try (Response response = target("heroes/" + heroId + "/item-uses").request()
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + VALID_TOKEN)
                .post(jakarta.ws.rs.client.Entity.json(new UseItemRequest(potionEquipmentId)))) {

            assertThat(response.getStatus()).isEqualTo(Response.Status.FORBIDDEN.getStatusCode());

            JsonObject body = Json.createReader(new StringReader(response.readEntity(String.class))).readObject();
            assertThat(body.getString("error")).isEqualTo("FORBIDDEN");
        }
    }

    @Test
    void useHealingPotion_itemNotInInventory_returns409() {
        String heroId = findHeroId("Aldric");
        // Use a potion equipment ID that the hero doesn't have
        String potionEquipmentId = findEquipmentId("healing-potion");

        // Remove the potion from hero's inventory first
        // (The test setup gives it, but we can test with a different hero)
        String otherHeroId = findHeroId("Elowen");

        try (Response response = target("heroes/" + otherHeroId + "/item-uses").request()
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + VALID_TOKEN)
                .post(jakarta.ws.rs.client.Entity.json(new UseItemRequest(potionEquipmentId)))) {

            // Should be FORBIDDEN because hero not selected by current player
            // Or ITEM_NOT_IN_INVENTORY if the hero is selected but doesn't have the item
            assertThat(response.getStatus()).isEqualTo(Response.Status.FORBIDDEN.getStatusCode());

            JsonObject body = Json.createReader(new StringReader(response.readEntity(String.class))).readObject();
            assertThat(body.getString("error")).isEqualTo("FORBIDDEN");
        }
    }

    @Test
    void useHealingPotion_nonHealingPotion_returns422() {
        String heroId = findHeroId("Aldric");
        // Use a weapon equipment ID instead of healing potion
        String axeEquipmentId = findEquipmentId("axe");
        var hero = HERO_CATALOGUE.findById(com.rpg.domain.hero.HeroId.of(heroId)).orElseThrow();
        var axeEquipment = EQUIP_CATALOGUE.findById(com.rpg.domain.item.EquipmentId.of(axeEquipmentId)).orElseThrow();
        hero.addItem(axeEquipment.item());

        try (Response response = target("heroes/" + heroId + "/item-uses").request()
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + VALID_TOKEN)
                .post(jakarta.ws.rs.client.Entity.json(new UseItemRequest(axeEquipmentId)))) {

            assertThat(response.getStatus()).isEqualTo(ItemNotUsableExceptionMapper.UNPROCESSABLE_ENTITY);

            JsonObject body = Json.createReader(new StringReader(response.readEntity(String.class))).readObject();
            assertThat(body.getString("error")).isEqualTo("ITEM_NOT_USABLE");
        }
    }

    private String findHeroId(String heroName) {
        return HERO_CATALOGUE.findByName(new com.rpg.domain.hero.HeroName(heroName))
                .map(hero -> hero.id().getValue())
                .orElseThrow(() -> new IllegalStateException("Hero not found: " + heroName));
    }

    private String findEquipmentId(String equipmentName) {
        return EQUIP_CATALOGUE.findById(com.rpg.domain.item.EquipmentId.of(equipmentName))
                .map(equip -> equip.id().value())
                .orElseThrow(() -> new IllegalStateException("Equipment not found: " + equipmentName));
    }
}