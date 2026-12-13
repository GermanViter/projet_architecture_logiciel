package com.rpg.domain.dice;

import java.util.ArrayDeque;
import java.util.Queue;

public final class FixedDiceRoller implements DiceRoller {
    private final Queue<Integer> rolls = new ArrayDeque<>();

    public FixedDiceRoller(int... rolls) {
        for (int roll : rolls) {
            this.rolls.add(roll);
        }
    }

    public void setRolls(int... rolls) {
        this.rolls.clear();
        for (int roll : rolls) {
            this.rolls.add(roll);
        }
    }

    @Override
    public int roll(int sides) {
        if (rolls.isEmpty()) {
            throw new IllegalStateException("No more fixed rolls available");
        }
        return rolls.poll();
    }
}