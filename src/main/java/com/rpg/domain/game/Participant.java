package com.rpg.domain.game;

import com.rpg.domain.hero.Hero;
import com.rpg.domain.hero.HeroId;
import com.rpg.domain.player.Pseudonym;

import java.util.Objects;

public final class Participant {
    private final Pseudonym player;
    private final Hero hero;

    public Participant(Pseudonym player, Hero hero) {
        this.player = Objects.requireNonNull(player);
        this.hero = Objects.requireNonNull(hero);
    }

    boolean plays(Pseudonym player, HeroId heroId) {
        return this.player.equals(player) && hero.id().equals(heroId);
    }

    ParticipantSnapshot snapshot() {
        return new ParticipantSnapshot(
                hero.id(), hero.name(), player, hero.level(), hero.currentHp(), hero.maxHp());
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof Participant participant)) return false;
        return player.equals(participant.player) && hero.equals(participant.hero);
    }

    @Override
    public int hashCode() {
        return Objects.hash(player, hero);
    }
}
