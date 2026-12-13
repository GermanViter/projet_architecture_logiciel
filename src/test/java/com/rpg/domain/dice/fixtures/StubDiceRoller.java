package com.rpg.domain.dice.fixtures;

import com.rpg.domain.dice.DiceRoller;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;

public final class StubDiceRoller implements DiceRoller {
    public static final int D4 = 4;
    public static final int D8 = 8;
    public static final int D20 = 20;

    private final Map<Integer, Deque<Integer>> plannedResultsBySides = new HashMap<>();

    private StubDiceRoller() {}

    public static StubDiceRoller rolling(int sides, int... results) {
        return new StubDiceRoller().andRolling(sides, results);
    }

    public StubDiceRoller andRolling(int sides, int... results) {
        Deque<Integer> plannedResults = plannedResultsBySides.computeIfAbsent(sides, unused -> new ArrayDeque<>());
        for (int result : results) {
            plannedResults.addLast(result);
        }
        return this;
    }

    @Override
    public int roll(int sides) {
        Deque<Integer> plannedResults = plannedResultsBySides.get(sides);
        if (plannedResults == null || plannedResults.isEmpty()) {
            throw new IllegalStateException("No result planned for a d" + sides + ".");
        }
        return plannedResults.removeFirst();
    }
}
