package com.rpg.application.lobby;

import com.rpg.application.game.GameHeroOutput;
import com.rpg.application.game.GameOutput;
import com.rpg.application.session.ConnectedPlayerFinder;
import com.rpg.domain.game.Game;
import com.rpg.domain.game.GameRepository;
import com.rpg.domain.lobby.Lobby;
import com.rpg.domain.lobby.LobbyId;
import com.rpg.domain.lobby.LobbyRepository;
import com.rpg.domain.lobby.LobbyStatus;
import com.rpg.domain.lobby.exceptions.GameAlreadyStartedException;
import com.rpg.domain.lobby.exceptions.LobbyNotFoundException;
import com.rpg.domain.lobby.exceptions.NotEnoughPlayersException;
import com.rpg.domain.lobby.exceptions.NotHostException;
import com.rpg.domain.lobby.exceptions.PlayersNotReadyException;
import com.rpg.domain.player.PlayerRepository;
import com.rpg.domain.session.SessionRepository;
import com.rpg.domain.session.SessionToken;
import com.rpg.domain.session.exceptions.InvalidSessionException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import static com.google.common.truth.Truth.assertThat;
import static com.rpg.concurrency.ConcurrentAttempts.runAtOnce;
import static com.rpg.domain.hero.fixtures.HeroFixture.HERO_NAME;
import static com.rpg.domain.hero.fixtures.HeroFixture.OTHER_HERO_NAME;
import static com.rpg.domain.lobby.fixtures.LobbyFixture.MAX_PLAYERS;
import static com.rpg.domain.lobby.fixtures.LobbyFixture.MIN_PLAYERS;
import static com.rpg.domain.lobby.fixtures.LobbyFixture.UNKNOWN_LOBBY_ID;
import static com.rpg.domain.lobby.fixtures.LobbyFixture.aLobbyHostedBy;
import static com.rpg.domain.lobby.fixtures.LobbyFixture.aLobbyReadyToStartWithMembers;
import static com.rpg.domain.lobby.fixtures.LobbyFixture.aLobbyWithTwoReadyPlayers;
import static com.rpg.domain.player.fixtures.EmailFixture.anEmail;
import static com.rpg.domain.player.fixtures.PlayerFixture.aPlayer;
import static com.rpg.domain.player.fixtures.PseudonymFixture.OTHER_VALUE;
import static com.rpg.domain.player.fixtures.PseudonymFixture.VALID_VALUE;
import static com.rpg.domain.player.fixtures.PseudonymFixture.aPseudonym;
import static com.rpg.domain.player.fixtures.PseudonymFixture.anotherPseudonym;
import static com.rpg.domain.session.fixtures.SessionTokenFixture.VALID_TOKEN;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StartGameUseCaseTest {
    private static final long ONE_SUCCESS = 1;
    private static final long ONE_REFUSAL = 1;

    @Mock
    private SessionRepository sessions;

    @Mock
    private PlayerRepository players;

    @Mock
    private LobbyRepository lobbies;

    @Mock
    private GameRepository games;

    @Captor
    private ArgumentCaptor<Game> savedGame;

    private StartGameUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new StartGameUseCase(new ConnectedPlayerFinder(sessions, players), lobbies, games);
    }

    @Test
    void execute_hostOfAReadyLobby_returnsTheSelectedHeroesWithTheirPlayers() {
        Lobby lobby = aLobbyWithTwoReadyPlayers();
        whenTokenBelongsToAPlayer();
        whenLobbyIsStored(lobby);

        GameOutput output = useCase.execute(startCommandFor(lobby));

        assertThat(output.lobbyId()).isEqualTo(lobby.id().getValue());
        assertThat(heroNamesByPlayer(output))
                .containsExactly(VALID_VALUE, HERO_NAME, OTHER_VALUE, OTHER_HERO_NAME);
    }

    @Test
    void execute_hostOfAFullLobby_returnsOneHeroPerPlayer() {
        Lobby fullLobby = aLobbyReadyToStartWithMembers(MAX_PLAYERS);
        whenTokenBelongsToAPlayer();
        whenLobbyIsStored(fullLobby);

        GameOutput output = useCase.execute(startCommandFor(fullLobby));

        assertThat(output.heroes()).hasSize(MAX_PLAYERS);
        assertThat(heroNamesByPlayer(output)).isEqualTo(selectedHeroNamesByPlayer(fullLobby));
    }

    @Test
    void execute_hostOfAReadyLobby_savesTheReturnedGame() {
        Lobby lobby = aLobbyWithTwoReadyPlayers();
        whenTokenBelongsToAPlayer();
        whenLobbyIsStored(lobby);

        GameOutput output = useCase.execute(startCommandFor(lobby));

        verify(games).addGame(savedGame.capture());
        assertThat(GameOutput.from(savedGame.getValue())).isEqualTo(output);
    }

    @Test
    void execute_hostOfAReadyLobby_startsTheLobby() {
        Lobby lobby = aLobbyWithTwoReadyPlayers();
        whenTokenBelongsToAPlayer();
        whenLobbyIsStored(lobby);

        useCase.execute(startCommandFor(lobby));

        assertThat(lobby.status()).isEqualTo(LobbyStatus.STARTED);
    }

    @Test
    void execute_gameAlreadyStarted_isRefusedAndNoSecondGameIsSaved() {
        Lobby lobby = aLobbyWithTwoReadyPlayers();
        whenTokenBelongsToAPlayer();
        whenLobbyIsStored(lobby);
        useCase.execute(startCommandFor(lobby));

        assertThrows(GameAlreadyStartedException.class, () -> useCase.execute(startCommandFor(lobby)));

        verify(games).addGame(any());
    }

    @Test
    void execute_hostLaunchingTwiceAtOnce_savesExactlyOneGame() throws InterruptedException {
        Lobby lobby = aLobbyWithTwoReadyPlayers();
        whenTokenBelongsToAPlayer();
        whenLobbyIsStored(lobby);

        List<Throwable> outcomes = runAtOnce(
                () -> useCase.execute(startCommandFor(lobby)),
                () -> useCase.execute(startCommandFor(lobby)));

        assertThat(outcomes.stream().filter(Objects::isNull).count()).isEqualTo(ONE_SUCCESS);
        assertThat(outcomes.stream().filter(GameAlreadyStartedException.class::isInstance).count())
                .isEqualTo(ONE_REFUSAL);
        verify(games).addGame(any());
    }

    @Test
    void execute_memberWithoutAHero_isRefusedAndNoGameIsSaved() {
        Lobby lobbyWithAnUnreadyMember = aLobbyReadyToStartWithMembers(MIN_PLAYERS - 1);
        lobbyWithAnUnreadyMember.join(anotherPseudonym());
        whenTokenBelongsToAPlayer();
        whenLobbyIsStored(lobbyWithAnUnreadyMember);

        assertThrows(PlayersNotReadyException.class,
                () -> useCase.execute(startCommandFor(lobbyWithAnUnreadyMember)));

        assertThat(lobbyWithAnUnreadyMember.status()).isEqualTo(LobbyStatus.OPEN);
        verify(games, never()).addGame(any());
    }

    @Test
    void execute_memberWhoIsNotTheHost_isForbiddenAndNoGameIsSaved() {
        Lobby lobbyHostedByAnotherPlayer = aLobbyHostedBy(OTHER_VALUE);
        lobbyHostedByAnotherPlayer.join(aPseudonym());
        whenTokenBelongsToAPlayer();
        whenLobbyIsStored(lobbyHostedByAnotherPlayer);

        assertThrows(NotHostException.class,
                () -> useCase.execute(startCommandFor(lobbyHostedByAnotherPlayer)));

        assertThat(lobbyHostedByAnotherPlayer.status()).isEqualTo(LobbyStatus.OPEN);
        verify(games, never()).addGame(any());
    }

    @Test
    void execute_hostAlone_isRefusedAndNoGameIsSaved() {
        Lobby lobbyWithOnlyItsHost = aLobbyReadyToStartWithMembers(MIN_PLAYERS - 1);
        whenTokenBelongsToAPlayer();
        whenLobbyIsStored(lobbyWithOnlyItsHost);

        assertThrows(NotEnoughPlayersException.class,
                () -> useCase.execute(startCommandFor(lobbyWithOnlyItsHost)));

        assertThat(lobbyWithOnlyItsHost.status()).isEqualTo(LobbyStatus.OPEN);
        verify(games, never()).addGame(any());
    }

    @Test
    void execute_unknownLobby_isRefusedAndNoGameIsSaved() {
        whenTokenBelongsToAPlayer();
        when(lobbies.findById(LobbyId.of(UNKNOWN_LOBBY_ID))).thenReturn(Optional.empty());

        assertThrows(LobbyNotFoundException.class,
                () -> useCase.execute(new StartGameCommand(VALID_TOKEN, UNKNOWN_LOBBY_ID)));

        verify(games, never()).addGame(any());
    }

    @Test
    void execute_unknownToken_isRefusedAndNothingIsTouched() {
        Lobby lobby = aLobbyReadyToStartWithMembers(MIN_PLAYERS);
        when(sessions.findEmailByToken(any())).thenReturn(Optional.empty());

        assertThrows(InvalidSessionException.class, () -> useCase.execute(startCommandFor(lobby)));

        verifyNoInteractions(lobbies, games);
    }

    private void whenTokenBelongsToAPlayer() {
        when(sessions.findEmailByToken(SessionToken.of(VALID_TOKEN))).thenReturn(Optional.of(anEmail()));
        when(players.findByEmail(anEmail())).thenReturn(Optional.of(aPlayer()));
    }

    private void whenLobbyIsStored(Lobby lobby) {
        when(lobbies.findById(lobby.id())).thenReturn(Optional.of(lobby));
    }

    private static Map<String, String> heroNamesByPlayer(GameOutput output) {
        return output.heroes().stream()
                .collect(Collectors.toMap(GameHeroOutput::playerId, GameHeroOutput::name));
    }

    private static Map<String, String> selectedHeroNamesByPlayer(Lobby lobby) {
        return lobby.members().stream()
                .collect(Collectors.toMap(
                        member -> member.pseudonym().getValue(),
                        member -> member.selectedHeroName().orElseThrow().getName()));
    }

    private static StartGameCommand startCommandFor(Lobby lobby) {
        return new StartGameCommand(VALID_TOKEN, lobby.id().getValue());
    }
}
