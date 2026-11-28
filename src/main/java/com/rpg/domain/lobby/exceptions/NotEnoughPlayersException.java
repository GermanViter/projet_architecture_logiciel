package com.rpg.domain.lobby.exceptions;

public final class NotEnoughPlayersException extends LobbyException {
    public NotEnoughPlayersException() {
        super("NOT_ENOUGH_PLAYERS", "At least two players are needed to start the game.");
    }
}
