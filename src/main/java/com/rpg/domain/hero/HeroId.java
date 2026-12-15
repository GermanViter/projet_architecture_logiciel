package com.rpg.domain.hero;

import java.util.Objects;
import java.util.UUID;

public final class HeroId {
    private final String value;

    private HeroId(String value) {
        this.value = Objects.requireNonNull(value);
    }

    public static HeroId generate() {
        return new HeroId(UUID.randomUUID().toString());
    }

    public static HeroId of(String value) {
        return new HeroId(value);
    }

    public String getValue() {
        return value;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof HeroId heroId)) return false;
        return value.equals(heroId.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public String toString() {
        return value;
    }
}