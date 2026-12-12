package com.rpg.domain.lobby;

import com.rpg.domain.game.Participant;
import com.rpg.domain.hero.Hero;
import com.rpg.domain.hero.HeroId;
import com.rpg.domain.hero.HeroName;
import com.rpg.domain.player.Pseudonym;

import java.util.Objects;
import java.util.Optional;

public final class LobbyMember {
    private final Pseudonym pseudonym;
    private final Hero hero;

    public LobbyMember(Pseudonym pseudonym) {
        this(pseudonym, null);
    }

    private LobbyMember(Pseudonym pseudonym, Hero hero) {
        this.pseudonym = Objects.requireNonNull(pseudonym);
        this.hero = hero;
    }

    public Pseudonym pseudonym() {
        return pseudonym;
    }

    public Optional<HeroName> selectedHeroName() {
        return Optional.ofNullable(hero).map(Hero::name);
    }

    public boolean hasSelected(HeroName heroName) {
        return selectedHeroName().filter(heroName::equals).isPresent();
    }

    boolean hasSelected(Pseudonym player, HeroId heroId) {
        return pseudonym.equals(player) && hero != null && hero.id().equals(heroId);
    }

    public boolean isReady() {
        return hero != null;
    }

    public LobbyMember withHero(Hero newHero) {
        return new LobbyMember(this.pseudonym, newHero);
    }

    Participant asParticipant() {
        return new Participant(pseudonym, hero);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        LobbyMember that = (LobbyMember) o;
        return Objects.equals(pseudonym, that.pseudonym);
    }

    @Override
    public int hashCode() {
        return Objects.hash(pseudonym);
    }

    @Override
    public String toString() {
        return "LobbyMember{" +
                "pseudonym=" + pseudonym +
                ", hero=" + hero +
                '}';
    }
}
