package com.rpg.domain.hero;

import com.rpg.domain.dice.Dice;
import com.rpg.domain.dice.DiceRoller;

public enum AttackOutcome {
    HIT {
        @Override
        int rollDamage(Dice damage, int modifier, DiceRoller roller) {
            return Math.max(NO_DAMAGE, damage.roll(roller) + modifier);
        }
    },
    MISS {
        @Override
        int rollDamage(Dice damage, int modifier, DiceRoller roller) {
            return NO_DAMAGE;
        }
    },
    CRITICAL_HIT {
        @Override
        int rollDamage(Dice damage, int modifier, DiceRoller roller) {
            return HIT.rollDamage(damage.doubled(), modifier, roller);
        }
    },
    CRITICAL_MISS {
        @Override
        int rollDamage(Dice damage, int modifier, DiceRoller roller) {
            return NO_DAMAGE;
        }
    };

    private static final int NO_DAMAGE = 0;

    abstract int rollDamage(Dice damage, int modifier, DiceRoller roller);
}
