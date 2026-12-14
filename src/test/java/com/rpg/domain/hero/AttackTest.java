package com.rpg.domain.hero;

import com.rpg.domain.dice.DiceRoller;
import org.junit.jupiter.api.Test;

import static com.google.common.truth.Truth.assertThat;
import static com.rpg.domain.dice.fixtures.StubDiceRoller.D20;
import static com.rpg.domain.dice.fixtures.StubDiceRoller.D8;
import static com.rpg.domain.dice.fixtures.StubDiceRoller.rolling;
import static com.rpg.domain.hero.fixtures.HeroFixture.AVERAGE_SCORE;
import static com.rpg.domain.hero.fixtures.HeroFixture.aHeroWithDexterityWearing;
import static com.rpg.domain.item.fixtures.ArmorFixture.aChainMail;
import static com.rpg.domain.item.fixtures.WeaponFixture.aLongsword;

class AttackTest {
    private static final int NATURAL_TWENTY = 20;
    private static final int PENALTY_KEEPING_A_TWENTY_BELOW_CHAIN_MAIL = -10;
    private static final int DAMAGE_ROLL = 5;

    @Test
    void against_naturalTwentyWithTotalBelowArmorClass_isStillACriticalHit() {
        Attack attack = new Attack(aLongsword().getDamage(), PENALTY_KEEPING_A_TWENTY_BELOW_CHAIN_MAIL);
        Hero attacker = aHeroWithDexterityWearing(AVERAGE_SCORE, aChainMail());
        Hero target = aHeroWithDexterityWearing(AVERAGE_SCORE, aChainMail());
        DiceRoller roller = rolling(D20, NATURAL_TWENTY).andRolling(D8, DAMAGE_ROLL, DAMAGE_ROLL);

        AttackResult result = attack.against(attacker, target, roller);

        assertThat(result.attackTotal()).isLessThan(result.targetArmorClass());
        assertThat(result.outcome()).isEqualTo(AttackOutcome.CRITICAL_HIT);
    }
}