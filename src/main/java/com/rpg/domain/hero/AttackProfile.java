package com.rpg.domain.hero;

import com.rpg.domain.dice.Dice;
import com.rpg.domain.hero.characteristics.Characteristics;

public record AttackProfile(Dice damage, Characteristics characteristic) {
    public static final AttackProfile FISTS = new AttackProfile(new Dice(1, 4, 0), Characteristics.STRENGTH);
}
