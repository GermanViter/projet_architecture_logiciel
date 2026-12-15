package com.rpg.application.lobby;

import com.rpg.application.game.GameOutput;
import com.rpg.application.session.ConnectedPlayerFinder;
import com.rpg.domain.game.Game;
import com.rpg.domain.game.GameRepository;
import com.rpg.domain.lobby.Lobby;
import com.rpg.domain.lobby.LobbyId;
import com.rpg.domain.lobby.LobbyRepository;
import com.rpg.domain.lobby.exceptions.LobbyNotFoundException;
import com.rpg.domain.player.Pseudonym;

public final class StartGameUseCase {
    private final ConnectedPlayerFinder connectedPlayers;
    private final LobbyRepository lobbies;
    private final GameRepository games;

    public StartGameUseCase(ConnectedPlayerFinder connectedPlayers, LobbyRepository lobbies,
                            GameRepository games) {
        this.connectedPlayers = connectedPlayers;
        this.lobbies = lobbies;
        this.games = games;
    }

    public GameOutput execute(StartGameCommand command) {
        Pseudonym requester = connectedPlayers.find(command.token()).pseudonym();
        Lobby lobby = lobbies.findById(LobbyId.of(command.lobbyId()))
                .orElseThrow(LobbyNotFoundException::new);

        Game game = lobby.startGame(requester);
        games.addGame(game);

        return GameOutput.from(game);
    }
}
