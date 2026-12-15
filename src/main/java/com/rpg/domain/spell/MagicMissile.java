package com.rpg.domain.spell;

import com.rpg.domain.dice.Dice;
import com.rpg.domain.dice.DiceRoller;
import com.rpg.domain.game.Game;
import com.rpg.domain.hero.Hero;
import com.rpg.domain.creature.Creature;
import com.rpg.domain.hero.characteristics.Characteristics;

public final class MagicMissile implements SpellStrategy {
    private static final String NAME = "Magic Missile";
    private static final int MANA_COST = 2;
    private static final Dice DAMAGE_DICE = new Dice(1, 6, 0);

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
        Creature target = context.singleEnemyTarget();
        if (target == null) {
            throw new IllegalArgumentException("Magic Missile requires a single enemy target");
        }

        Hero caster = context.caster();
        int intelligenceModifier = caster.getCharacteristic(Characteristics.INTELLIGENCE)
                .map(c -> c.modifier())
                .orElse(0);

        int damage = DAMAGE_DICE.roll(roller) + intelligenceModifier;
        target.takeDamage(damage);
    }
}