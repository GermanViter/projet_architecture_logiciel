package com.rpg.domain.hero;

public record AttackResult(
        int naturalRoll,
        int attackTotal,
        int targetArmorClass,
        AttackOutcome outcome,
        int damage,
        boolean targetDefeated,
        int experienceGained) {
}