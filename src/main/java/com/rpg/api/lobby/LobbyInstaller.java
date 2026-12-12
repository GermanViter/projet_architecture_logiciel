package com.rpg.api.lobby;

import com.rpg.api.hero.CharacterNameNotValidExceptionMapper;
import com.rpg.api.hero.HeroNotFoundExceptionMapper;
import com.rpg.application.lobby.CreateLobbyUseCase;
import com.rpg.application.lobby.GetLobbyDetailsUseCase;
import com.rpg.application.lobby.JoinLobbyUseCase;
import com.rpg.application.lobby.LeaveLobbyUseCase;
import com.rpg.application.lobby.ListLobbiesUseCase;
import com.rpg.application.lobby.SelectHeroUseCase;
import com.rpg.application.lobby.StartGameUseCase;
import com.rpg.application.session.ConnectedPlayerFinder;
import com.rpg.domain.game.GameRepository;
import com.rpg.domain.hero.HeroRepository;
import com.rpg.domain.lobby.LobbyRepository;
import com.rpg.domain.player.PlayerRepository;
import com.rpg.domain.session.SessionRepository;
import org.glassfish.hk2.utilities.binding.AbstractBinder;
import org.glassfish.jersey.server.ResourceConfig;

public final class LobbyInstaller {
    private final PlayerRepository players;
    private final SessionRepository sessions;
    private final HeroRepository heroes;
    private final GameRepository games;
    private final LobbyRepository lobbies;

    public LobbyInstaller(PlayerRepository players, SessionRepository sessions, HeroRepository heroes,
                          GameRepository games, LobbyRepository lobbies) {
        this.players = players;
        this.sessions = sessions;
        this.heroes = heroes;
        this.games = games;
        this.lobbies = lobbies;
    }

    public void install(ResourceConfig config) {
        ConnectedPlayerFinder connectedPlayers = new ConnectedPlayerFinder(sessions, players);
        CreateLobbyUseCase createLobby = new CreateLobbyUseCase(connectedPlayers, lobbies);
        JoinLobbyUseCase joinLobby = new JoinLobbyUseCase(connectedPlayers, lobbies);
        LeaveLobbyUseCase leaveLobby = new LeaveLobbyUseCase(connectedPlayers, lobbies);
        ListLobbiesUseCase listLobbies = new ListLobbiesUseCase(lobbies);
        GetLobbyDetailsUseCase getLobbyDetails = new GetLobbyDetailsUseCase(lobbies);
        SelectHeroUseCase selectHero = new SelectHeroUseCase(connectedPlayers, lobbies, heroes);
        StartGameUseCase startGame = new StartGameUseCase(connectedPlayers, lobbies, games);

        config.register(new AbstractBinder() {
            @Override
            protected void configure() {
                bind(createLobby).to(CreateLobbyUseCase.class);
                bind(joinLobby).to(JoinLobbyUseCase.class);
                bind(leaveLobby).to(LeaveLobbyUseCase.class);
                bind(listLobbies).to(ListLobbiesUseCase.class);
                bind(getLobbyDetails).to(GetLobbyDetailsUseCase.class);
                bind(selectHero).to(SelectHeroUseCase.class);
                bind(startGame).to(StartGameUseCase.class);
            }
        });
        config.register(LobbyResource.class);
        config.register(new LobbyNotFoundExceptionMapper());
        config.register(new LobbyExceptionMapper());
        config.register(new CannotRemoveAnotherPlayerExceptionMapper());
        config.register(new PlayerNotInLobbyExceptionMapper());
        config.register(new CannotSelectHeroForAnotherPlayerExceptionMapper());
        config.register(new HeroNotFoundExceptionMapper());
        config.register(new CharacterNameNotValidExceptionMapper());
        config.register(new NotHostExceptionMapper());
    }
}
