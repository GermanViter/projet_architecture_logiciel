package com.rpg.domain.hero.fixtures;

import com.rpg.domain.hero.characteristics.Characteristics;

import java.util.EnumMap;
import java.util.Map;

public final class AbilityScoresFixture {
    public static final int MINIMUM_SCORE = 3;
    public static final int MAXIMUM_SCORE = 18;
    public static final int AVERAGE_SCORE = 10;

    private AbilityScoresFixture() {}

    public static Map<Characteristics, Integer> validScores() {
        Map<Characteristics, Integer> scores = new EnumMap<>(Characteristics.class);
        for (Characteristics type : Characteristics.values()) {
            scores.put(type, AVERAGE_SCORE);
        }
        return scores;
    }

    public static Map<Characteristics, Integer> scoresWithInvalid(Characteristics type, int invalidScore) {
        Map<Characteristics, Integer> scores = validScores();
        scores.put(type, invalidScore);
        return scores;
    }

    public static Map<Characteristics, Integer> incompleteScores() {
        Map<Characteristics, Integer> scores = new EnumMap<>(Characteristics.class);
        scores.put(Characteristics.STRENGTH, AVERAGE_SCORE);
        scores.put(Characteristics.DEXTERITY, AVERAGE_SCORE);
        return scores;
    }
}