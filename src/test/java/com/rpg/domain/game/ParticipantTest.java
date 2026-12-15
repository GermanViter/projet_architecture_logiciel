package com.rpg.domain.game;

import com.rpg.domain.hero.Hero;
import org.junit.jupiter.api.Test;

import static com.google.common.truth.Truth.assertThat;
import static com.rpg.domain.hero.fixtures.HeroFixture.aHero;
import static com.rpg.domain.hero.fixtures.HeroFixture.anotherHero;
import static com.rpg.domain.player.fixtures.PseudonymFixture.aPseudonym;
import static com.rpg.domain.player.fixtures.PseudonymFixture.anotherPseudonym;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ParticipantTest {

    @Test
    void constructor_withoutAPlayer_isRefused() {
        Hero hero = aHero();

        assertThrows(NullPointerException.class, () -> new Participant(null, hero));
    }

    @Test
    void constructor_withoutAHero_isRefused() {
        assertThrows(NullPointerException.class, () -> new Participant(aPseudonym(), null));
    }

    @Test
    void equals_samePlayerAndHero_isTrue() {
        Hero hero = aHero();
        Participant participant = new Participant(aPseudonym(), hero);

        Participant sameParticipant = new Participant(aPseudonym(), hero);

        assertThat(participant).isEqualTo(sameParticipant);
        assertThat(participant.hashCode()).isEqualTo(sameParticipant.hashCode());
    }

    @Test
    void equals_samePlayerWithAnotherHero_isFalse() {
        Participant participant = new Participant(aPseudonym(), aHero());

        Participant participantWithAnotherHero = new Participant(aPseudonym(), anotherHero());

        assertThat(participant).isNotEqualTo(participantWithAnotherHero);
    }

    @Test
    void equals_sameHeroWithAnotherPlayer_isFalse() {
        Hero hero = aHero();
        Participant participant = new Participant(aPseudonym(), hero);

        Participant participantWithAnotherPlayer = new Participant(anotherPseudonym(), hero);

        assertThat(participant).isNotEqualTo(participantWithAnotherPlayer);
    }
}
