package com.rpg.domain.hero.characteristics;

import com.rpg.domain.hero.exceptions.InvalidCharacteristicException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static com.google.common.truth.Truth.assertThat;
import static com.rpg.domain.hero.fixtures.AbilityScoresFixture.MAXIMUM_SCORE;
import static com.rpg.domain.hero.fixtures.AbilityScoresFixture.MINIMUM_SCORE;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CharacteristicTest {

    @ParameterizedTest
    @ValueSource(ints = {0, 1, 2})
    void characteristic_belowMinimum_isRefused(int invalidScore) {
        assertThrows(InvalidCharacteristicException.class,
                () -> new Characteristic(Characteristics.STRENGTH, invalidScore));
    }

    @Test
    void characteristic_atMinimum_isAccepted() {
        Characteristic score = new Characteristic(Characteristics.STRENGTH, MINIMUM_SCORE);
        assertThat(score.value()).isEqualTo(MINIMUM_SCORE);
    }

    @Test
    void characteristic_atMaximum_isAccepted() {
        Characteristic score = new Characteristic(Characteristics.STRENGTH, MAXIMUM_SCORE);
        assertThat(score.value()).isEqualTo(MAXIMUM_SCORE);
    }

    @ParameterizedTest
    @ValueSource(ints = {19, 20, 25, 100})
    void characteristic_aboveMaximum_isRefused(int invalidScore) {
        assertThrows(InvalidCharacteristicException.class,
                () -> new Characteristic(Characteristics.STRENGTH, invalidScore));
    }

    @Test
    void modifier_calculatedCorrectly() {
        assertThat(new Characteristic(Characteristics.STRENGTH, 3).modifier()).isEqualTo(-4);
        assertThat(new Characteristic(Characteristics.STRENGTH, 8).modifier()).isEqualTo(-1);
        assertThat(new Characteristic(Characteristics.STRENGTH, 10).modifier()).isEqualTo(0);
        assertThat(new Characteristic(Characteristics.STRENGTH, 12).modifier()).isEqualTo(+1);
        assertThat(new Characteristic(Characteristics.STRENGTH, 14).modifier()).isEqualTo(+2);
        assertThat(new Characteristic(Characteristics.STRENGTH, 16).modifier()).isEqualTo(+3);
        assertThat(new Characteristic(Characteristics.STRENGTH, 18).modifier()).isEqualTo(+4);
        // 20 can only be reached via applyBonus (species/class bonuses)
        assertThat(new Characteristic(Characteristics.STRENGTH, 18).applyBonus(2).modifier()).isEqualTo(+5);
    }

    @Test
    void applyBonus_capsAtTwenty() {
        Characteristic base = new Characteristic(Characteristics.STRENGTH, 18);
        Characteristic withBonus = base.applyBonus(5); // 18 + 5 = 23, capped at 20
        assertThat(withBonus.value()).isEqualTo(20);
    }

    @Test
    void applyBonus_negativeBonus_appliesCorrectly() {
        Characteristic base = new Characteristic(Characteristics.INTELLIGENCE, 10);
        Characteristic withPenalty = base.applyBonus(-1); // Orc penalty
        assertThat(withPenalty.value()).isEqualTo(9);
    }
}