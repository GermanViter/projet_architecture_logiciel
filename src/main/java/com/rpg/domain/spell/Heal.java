package com.rpg.domain.spell;

import com.rpg.domain.dice.Dice;
import com.rpg.domain.dice.DiceRoller;
import com.rpg.domain.game.Game;
import com.rpg.domain.hero.Hero;
import com.rpg.domain.creature.Creature;
import com.rpg.domain.hero.characteristics.Characteristics;

public final class Heal implements SpellStrategy {
    private static final String NAME = "Heal";
    private static final int MANA_COST = 3;
    private static final Dice HEAL_DICE = new Dice(1, 8, 0);

    @Override
    public String name() {
        return NAME;
    }

    @Override
    public int manaCost() {
        return MANA_COST;
    }

    @Override
    public void cast(Game game, DiceRoller roller, CastContext context) {
        Hero target = context.singleAllyTarget();
        if (target == null) {
            throw new IllegalArgumentException("Heal requires a single ally target");
        }

        Hero caster = context.caster();
        int wisdomModifier = caster.getCharacteristic(Characteristics.WISDOM)
                .map(c -> c.modifier())
                .orElse(0);

        int healAmount = HEAL_DICE.roll(roller) + wisdomModifier;
        target.heal(healAmount);
    }
}