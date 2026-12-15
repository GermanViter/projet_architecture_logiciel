package com.rpg.application.hero;

import com.rpg.application.session.ConnectedPlayerFinder;
import com.rpg.domain.hero.Hero;
import com.rpg.domain.hero.HeroId;
import com.rpg.domain.hero.HeroName;
import com.rpg.domain.hero.HeroRepository;
import com.rpg.domain.hero.exceptions.HeroNotFoundException;
import com.rpg.domain.item.Equipment;
import com.rpg.domain.item.EquipmentId;
import com.rpg.domain.item.EquipmentRepository;
import com.rpg.domain.item.exceptions.EquipmentNotFoundException;
import com.rpg.domain.item.exceptions.InventoryFullException;
import com.rpg.domain.lobby.Lobby;
import com.rpg.domain.lobby.LobbyRepository;
import com.rpg.domain.game.Game;
import com.rpg.domain.game.Participant;
import com.rpg.domain.hero.exceptions.HeroNotOwnedByPlayerException;
import com.rpg.domain.game.GameRepository;
import com.rpg.domain.player.Email;
import com.rpg.domain.player.PlayerRepository;
import com.rpg.domain.player.Pseudonym;
import com.rpg.domain.session.SessionRepository;
import com.rpg.domain.session.SessionToken;
import com.rpg.infrastructure.equipment.StarterEquipmentCatalogue;
import com.rpg.infrastructure.hero.StarterHeroCatalogue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static com.google.common.truth.Truth.assertThat;
import static com.rpg.domain.player.fixtures.EmailFixture.anEmail;
import static com.rpg.domain.player.fixtures.PlayerFixture.aPlayer;
import static com.rpg.domain.player.fixtures.PseudonymFixture.aPseudonym;
import static com.rpg.domain.player.fixtures.PseudonymFixture.anotherPseudonym;
import static com.rpg.domain.game.fixtures.GameFixture.aLobbyId;
import static com.rpg.domain.session.fixtures.SessionTokenFixture.VALID_TOKEN;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.when;

class AddItemToInventoryUseCaseTest {
    private static final int INVENTORY_SIZE_AFTER_ONE_ADDITION = 3;
    private static final String STARTER_SWORD_ID = "longsword";
    private static final String STARTER_CHAIN_MAIL_ID = "chain-mail";

    private final HeroRepository heroes = mock(HeroRepository.class);
    private final EquipmentRepository equipment = mock(EquipmentRepository.class);
    private final PlayerRepository players = mock(PlayerRepository.class);
    private final SessionRepository sessions = mock(SessionRepository.class);
    private final LobbyRepository lobbies = mock(LobbyRepository.class);
    private final GameRepository games = mock(GameRepository.class);
    private final ConnectedPlayerFinder connectedPlayers = new ConnectedPlayerFinder(sessions, players);
    private final AddItemToInventoryUseCase useCase = new AddItemToInventoryUseCase(
            connectedPlayers, heroes, equipment, lobbies, games);

    private Hero hero;
    private Equipment axe;
    private Email email;

    @BeforeEach
    void setUp() {
        reset(heroes, equipment, players, sessions, lobbies, games);

        email = anEmail();
        when(sessions.findEmailByToken(SessionToken.of(VALID_TOKEN))).thenReturn(Optional.of(email));
        when(players.findByEmail(email)).thenReturn(Optional.of(aPlayer()));

        hero = StarterHeroCatalogue.create().findByName(new HeroName("Aldric")).orElseThrow();
        axe = StarterEquipmentCatalogue.create().findById(EquipmentId.of("axe")).orElseThrow();

        when(heroes.findById(hero.id())).thenReturn(Optional.of(hero));
        when(equipment.findById(EquipmentId.of("axe"))).thenReturn(Optional.of(axe));
        when(equipment.findAll()).thenReturn(List.of(axe));
        when(lobbies.findAll()).thenReturn(List.of(aLobbyWhereThePlayerSelected(hero)));
    }

    @Test
    void execute_validRequest_addsItemAndReturnsUpdatedHero() {
        HeroInventoryOutput output = useCase.execute(new AddItemToInventoryCommand(
                VALID_TOKEN, hero.id().getValue(), "axe"));

        assertThat(output.heroId()).isEqualTo(hero.id().getValue());
        assertThat(output.name()).isEqualTo("Aldric");
        assertThat(output.level()).isEqualTo(1);
        assertThat(output.inventory()).hasSize(INVENTORY_SIZE_AFTER_ONE_ADDITION);

        boolean foundAxe = false;
        for (HeroInventoryOutput.InventoryItemOutput item : output.inventory()) {
            if ("axe".equals(item.equipmentId())) {
                foundAxe = true;
                assertThat(item.name()).isEqualTo("Hache");
                assertThat(item.type()).isEqualTo("WEAPON");
                break;
            }
        }
        assertThat(foundAxe).isTrue();
    }

    @Test
    void execute_heroWithStarterEquipment_reportsCatalogueIdsForStarterItems() {
        when(equipment.findAll()).thenReturn(StarterEquipmentCatalogue.create().findAll());

        HeroInventoryOutput output = useCase.execute(new AddItemToInventoryCommand(
                VALID_TOKEN, hero.id().getValue(), "axe"));

        assertThat(output.inventory().stream()
                .map(HeroInventoryOutput.InventoryItemOutput::equipmentId)
                .toList())
                .containsExactly(STARTER_SWORD_ID, STARTER_CHAIN_MAIL_ID, "axe");
    }

    @Test
    void execute_unknownHero_throwsHeroNotFoundException() {
        when(heroes.findById(HeroId.of("unknown"))).thenReturn(Optional.empty());

        assertThrows(HeroNotFoundException.class, () ->
                useCase.execute(new AddItemToInventoryCommand(VALID_TOKEN, "unknown", "axe")));
    }

    @Test
    void execute_unknownEquipment_throwsEquipmentNotFoundException() {
        when(equipment.findById(EquipmentId.of("unknown"))).thenReturn(Optional.empty());

        assertThrows(EquipmentNotFoundException.class, () ->
                useCase.execute(new AddItemToInventoryCommand(VALID_TOKEN, hero.id().getValue(), "unknown")));
    }

    @Test
    void execute_inventoryFull_throwsInventoryFullException() {
        Hero fullHero = StarterHeroCatalogue.create().findByName(new HeroName("Aldric")).orElseThrow();
        for (int i = 0; i < 8; i++) {
            fullHero.addItem(axe.item());
        }
        when(heroes.findById(fullHero.id())).thenReturn(Optional.of(fullHero));
        when(lobbies.findAll()).thenReturn(List.of(aLobbyWhereThePlayerSelected(fullHero)));

        assertThrows(InventoryFullException.class, () ->
                useCase.execute(new AddItemToInventoryCommand(VALID_TOKEN, fullHero.id().getValue(), "axe")));
    }

    @Test
    void execute_missingToken_throwsInvalidSessionException() {
        assertThrows(com.rpg.domain.session.exceptions.InvalidSessionException.class, () ->
                useCase.execute(new AddItemToInventoryCommand("", hero.id().getValue(), "axe")));
    }

    @Test
    void execute_heroSelectedByNobody_throwsHeroNotOwnedByPlayerException() {
        when(lobbies.findAll()).thenReturn(List.of());

        assertThrows(HeroNotOwnedByPlayerException.class, () ->
                useCase.execute(new AddItemToInventoryCommand(VALID_TOKEN, hero.id().getValue(), "axe")));
    }

    @Test
    void execute_heroSelectedByAnotherPlayer_throwsHeroNotOwnedByPlayerException() {
        Lobby lobby = Lobby.openedBy(anotherPseudonym());
        lobby.selectHero(anotherPseudonym(), hero);
        when(lobbies.findAll()).thenReturn(List.of(lobby));

        assertThrows(HeroNotOwnedByPlayerException.class, () ->
                useCase.execute(new AddItemToInventoryCommand(VALID_TOKEN, hero.id().getValue(), "axe")));
    }

    @Test
    void execute_heroPlayedByThePlayerInAGame_addsItem() {
        when(lobbies.findAll()).thenReturn(List.of());
        Game game = Game.startedFrom(aLobbyId(), List.of(new Participant(aPlayer().pseudonym(), hero)));
        when(games.findAll()).thenReturn(List.of(game));

        HeroInventoryOutput output = useCase.execute(new AddItemToInventoryCommand(
                VALID_TOKEN, hero.id().getValue(), "axe"));

        assertThat(output.inventory()).hasSize(INVENTORY_SIZE_AFTER_ONE_ADDITION);
    }

    private static Lobby aLobbyWhereThePlayerSelected(Hero selectedHero) {
        Lobby lobby = Lobby.openedBy(aPlayer().pseudonym());
        lobby.selectHero(aPlayer().pseudonym(), selectedHero);
        return lobby;
    }
}
