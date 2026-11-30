package com.rpg.domain.game;

import java.util.Objects;
import java.util.UUID;

public final class GameId {
    private final String value;

    private GameId(String value) {
        this.value = value;
    }

    public static GameId generate() {
        return new GameId(UUID.randomUUID().toString());
    }

    public static GameId of(String value) {
        return new GameId(value);
    }

    public String getValue() {
        return value;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof GameId gameId)) return false;
        return value.equals(gameId.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }
}
