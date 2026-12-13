package com.rpg.api.hero;

import com.rpg.api.FallbackExceptionMapper;
import com.rpg.api.JsonbContextResolver;
import com.rpg.api.session.InvalidSessionExceptionMapper;
import com.rpg.domain.dice.FixedDiceRoller;
import com.rpg.domain.hero.HeroRepository;
import com.rpg.domain.item.EquipmentRepository;
import com.rpg.domain.item.HealingPotion;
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
    private static FixedDiceRoller DICE_ROLLER;

    @Override
    protected Application configure() {
        HERO_CATALOGUE = StarterHeroCatalogue.create();
        EQUIP_CATALOGUE = StarterEquipmentCatalogue.create();
        LOBBY_REGISTRY = new LobbyRegistry();
        GAME_REGISTRY = new GameRegistry();
        DICE_ROLLER = new FixedDiceRoller();
        ResourceConfig config = new ResourceConfig();
        new HeroInstaller(HERO_CATALOGUE, EQUIP_CATALOGUE, PLAYERS, SESSIONS, LOBBY_REGISTRY, GAME_REGISTRY, DICE_ROLLER).install(config);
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

        // Set up a lobby where the player has selected the hero and owns a healing potion
        Player player = aPlayer();
        Lobby lobby = Lobby.openedBy(player.pseudonym());
        LOBBY_REGISTRY.addLobby(lobby);
        String heroId = findHeroId("Aldric");
        var hero = HERO_CATALOGUE.findById(com.rpg.domain.hero.HeroId.of(heroId)).orElseThrow();
        lobby.selectHero(player.pseudonym(), hero);

        // Add a healing potion to the hero's inventory
        var potion = findHealingPotion();
        hero.addItem(potion);
    }

    @Test
    void useHealingPotion_validRequest_returns200WithHealedAmount() {
        String heroId = findHeroId("Aldric");
        // 2d4+2: rolls 3, 4 -> 3+4+2 = 9
        DICE_ROLLER.setRolls(3, 4);

        try (Response response = target("heroes/" + heroId + "/item-uses").request()
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + VALID_TOKEN)
                .post(jakarta.ws.rs.client.Entity.json(new UseItemRequest("healing-potion")))) {

            assertThat(response.getStatus()).isEqualTo(Response.Status.OK.getStatusCode());

            JsonObject body = Json.createReader(new StringReader(response.readEntity(String.class))).readObject();

            assertThat(body.getString("equipmentId")).isEqualTo("healing-potion");
            assertThat(body.getInt("healed")).isEqualTo(9);
            assertThat(body.getJsonObject("hitPoints").getInt("current")).isEqualTo(13); // 12 - damage + 9
            assertThat(body.getJsonObject("hitPoints").getInt("max")).isEqualTo(12);
        }
    }

    @Test
    void useHealingPotion_healCappedAtMaxHp_returnsActualHealed() {
        String heroId = findHeroId("Aldric");
        // Damage hero first
        var hero = HERO_CATALOGUE.findById(com.rpg.domain.hero.HeroId.of(heroId)).orElseThrow();
        hero.takeDamage(5); // Now at 7 HP, max 12
        // 2d4+2: rolls 4, 4 -> 4+4+2 = 10, but only 5 can be healed (max 12)
        DICE_ROLLER.setRolls(4, 4);

        try (Response response = target("heroes/" + heroId + "/item-uses").request()
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + VALID_TOKEN)
                .post(jakarta.ws.rs.client.Entity.json(new UseItemRequest("healing-potion")))) {

            assertThat(response.getStatus()).isEqualTo(Response.Status.OK.getStatusCode());

            JsonObject body = Json.createReader(new StringReader(response.readEntity(String.class))).readObject();

            assertThat(body.getInt("healed")).isEqualTo(5);
            assertThat(body.getJsonObject("hitPoints").getInt("current")).isEqualTo(12);
            assertThat(body.getJsonObject("hitPoints").getInt("max")).isEqualTo(12);
        }
    }

    @Test
    void useHealingPotion_minimumHeal_returns4() {
        String heroId = findHeroId("Aldric");
        // 2d4+2: rolls 1, 1 -> 1+1+2 = 4
        DICE_ROLLER.setRolls(1, 1);

        try (Response response = target("heroes/" + heroId + "/item-uses").request()
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + VALID_TOKEN)
                .post(jakarta.ws.rs.client.Entity.json(new UseItemRequest("healing-potion")))) {

            assertThat(response.getStatus()).isEqualTo(Response.Status.OK.getStatusCode());

            JsonObject body = Json.createReader(new StringReader(response.readEntity(String.class))).readObject();

            assertThat(body.getInt("healed")).isEqualTo(4);
        }
    }

    @Test
    void useHealingPotion_heroOwnedByAnotherPlayer_returns403() {
        // Create another lobby where a different player owns the hero
        Player otherPlayer = aPlayerWithPseudonym("Bob");
        Lobby otherLobby = Lobby.openedBy(otherPlayer.pseudonym());
        LOBBY_REGISTRY.addLobby(otherLobby);
        String heroId = findHeroId("Elowen");
        var hero = HERO_CATALOGUE.findById(com.rpg.domain.hero.HeroId.of(heroId)).orElseThrow();
        otherLobby.selectHero(otherPlayer.pseudonym(), hero);
        hero.addItem(findHealingPotion());

        // Current player (Alice) tries to use potion on Bob's hero
        try (Response response = target("heroes/" + heroId + "/item-uses").request()
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + VALID_TOKEN)
                .post(jakarta.ws.rs.client.Entity.json(new UseItemRequest("healing-potion")))) {

            assertThat(response.getStatus()).isEqualTo(Response.Status.FORBIDDEN.getStatusCode());

            JsonObject body = Json.createReader(new StringReader(response.readEntity(String.class))).readObject();
            assertThat(body.getString("error")).isEqualTo("FORBIDDEN");
        }
    }

    @Test
    void useHealingPotion_unknownHero_returns404() {
        try (Response response = target("heroes/unknown-hero-id/item-uses").request()
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + VALID_TOKEN)
                .post(jakarta.ws.rs.client.Entity.json(new UseItemRequest("healing-potion")))) {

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

        try (Response response = target("heroes/" + heroId + "/item-uses").request()
                .post(jakarta.ws.rs.client.Entity.json(new UseItemRequest("healing-potion")))) {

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
    void useHealingPotion_heroEliminatedInGame_returns409() {
        String heroId = findHeroId("Aldric");
        var hero = HERO_CATALOGUE.findById(com.rpg.domain.hero.HeroId.of(heroId)).orElseThrow();

        // Start a game with this hero (host is the player from prepareRepositories)
        Lobby lobby = LOBBY_REGISTRY.findAll().stream().findFirst().orElseThrow();
        Pseudonym host = lobby.host();
        GAME_REGISTRY.addGame(lobby.startGame(host));

        // Reduce hero to 0 HP (eliminated)
        hero.takeDamage(hero.currentHp());

        // 2d4+2: rolls 4, 4 -> 4+4+2 = 10 (would heal, but hero is out of combat)
        DICE_ROLLER.setRolls(4, 4);

        try (Response response = target("heroes/" + heroId + "/item-uses").request()
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + VALID_TOKEN)
                .post(jakarta.ws.rs.client.Entity.json(new UseItemRequest("healing-potion")))) {

            assertThat(response.getStatus()).isEqualTo(Response.Status.CONFLICT.getStatusCode());

            JsonObject body = Json.createReader(new StringReader(response.readEntity(String.class))).readObject();
            assertThat(body.getString("error")).isEqualTo("HERO_OUT_OF_COMBAT");
        }
    }

    @Test
    void useHealingPotion_heroDoesNotHavePotion_returns409() {
        String heroId = findHeroId("Aldric");
        // Remove the potion from inventory
        var hero = HERO_CATALOGUE.findById(com.rpg.domain.hero.HeroId.of(heroId)).orElseThrow();
        var potion = findHealingPotion();
        hero.removeItem(potion);

        try (Response response = target("heroes/" + heroId + "/item-uses").request()
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + VALID_TOKEN)
                .post(jakarta.ws.rs.client.Entity.json(new UseItemRequest("healing-potion")))) {

            assertThat(response.getStatus()).isEqualTo(Response.Status.CONFLICT.getStatusCode());

            JsonObject body = Json.createReader(new StringReader(response.readEntity(String.class))).readObject();
            assertThat(body.getString("error")).isEqualTo("ITEM_NOT_IN_INVENTORY");
        }
    }

    @Test
    void useHealingPotion_usingWeapon_returns422() {
        String heroId = findHeroId("Aldric");

        try (Response response = target("heroes/" + heroId + "/item-uses").request()
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + VALID_TOKEN)
                .post(jakarta.ws.rs.client.Entity.json(new UseItemRequest("axe")))) {

            assertThat(response.getStatus()).isEqualTo(Response.Status.UNPROCESSABLE_ENTITY.getStatusCode());

            JsonObject body = Json.createReader(new StringReader(response.readEntity(String.class))).readObject();
            assertThat(body.getString("error")).isEqualTo("ITEM_NOT_USABLE");
        }
    }

    @Test
    void useHealingPotion_usingArmor_returns422() {
        String heroId = findHeroId("Aldric");

        try (Response response = target("heroes/" + heroId + "/item-uses").request()
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + VALID_TOKEN)
                .post(jakarta.ws.rs.client.Entity.json(new UseItemRequest("leather-armor")))) {

            assertThat(response.getStatus()).isEqualTo(Response.Status.UNPROCESSABLE_ENTITY.getStatusCode());

            JsonObject body = Json.createReader(new StringReader(response.readEntity(String.class))).readObject();
            assertThat(body.getString("error")).isEqualTo("ITEM_NOT_USABLE");
        }
    }

    private String findHeroId(String heroName) {
        return HERO_CATALOGUE.findByName(new com.rpg.domain.hero.HeroName(heroName))
                .map(hero -> hero.id().getValue())
                .orElseThrow(() -> new IllegalStateException("Hero not found: " + heroName));
    }

    private HealingPotion findHealingPotion() {
        return EQUIP_CATALOGUE.findAll().stream()
                .filter(eq -> eq.item() instanceof HealingPotion)
                .map(eq -> (HealingPotion) eq.item())
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Healing potion not found in catalogue"));
    }
}