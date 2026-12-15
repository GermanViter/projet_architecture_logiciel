package com.rpg.domain.hero;

import com.rpg.domain.dice.Dice;
import com.rpg.domain.dice.DiceRoller;

record Attack(Dice damage, int modifier) {
    private static final int ATTACK_DIE_SIDES = 20;
    private static final int PROFICIENCY_BONUS = 2;
    private static final int NATURAL_CRITICAL_MISS = 1;
    private static final int NATURAL_CRITICAL_HIT = ATTACK_DIE_SIDES;
    static final int KILL_EXPERIENCE_REWARD = 300;
    private static final int NO_EXPERIENCE_REWARD = 0;

    AttackResult against(Hero attacker, Hero target, DiceRoller roller) {
        int naturalRoll = roller.roll(ATTACK_DIE_SIDES);
        int attackTotal = naturalRoll + modifier + PROFICIENCY_BONUS;
        int targetArmorClass = target.armorClass();
        AttackOutcome outcome = outcomeOf(naturalRoll, attackTotal, targetArmorClass);
        int dealtDamage = outcome.rollDamage(damage, modifier, roller);
        target.takeDamage(dealtDamage);
        int experienceGained = NO_EXPERIENCE_REWARD;
        if (target.isDefeated()) {
            experienceGained = KILL_EXPERIENCE_REWARD;
            attacker.gainExperience(experienceGained);
        }
        return new AttackResult(
                naturalRoll,
                attackTotal,
                targetArmorClass,
                outcome,
                dealtDamage,
                target.isDefeated(),
                experienceGained
        );
    }

    private AttackOutcome outcomeOf(int naturalRoll, int attackTotal, int targetArmorClass) {
        if (naturalRoll == NATURAL_CRITICAL_MISS) {
            return AttackOutcome.CRITICAL_MISS;
        }
        if (naturalRoll == NATURAL_CRITICAL_HIT) {
            return AttackOutcome.CRITICAL_HIT;
        }
        return attackTotal >= targetArmorClass ? AttackOutcome.HIT : AttackOutcome.MISS;
    }
}