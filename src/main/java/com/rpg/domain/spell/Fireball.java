package com.rpg.domain.spell;

import com.rpg.domain.dice.Dice;
import com.rpg.domain.dice.DiceRoller;
import com.rpg.domain.game.Game;
import com.rpg.domain.hero.Hero;
import com.rpg.domain.creature.Creature;
import com.rpg.domain.hero.characteristics.Characteristics;

import java.util.List;

public final class Fireball implements SpellStrategy {
    private static final String NAME = "Fireball";
    private static final int MANA_COST = 4;
    private static final Dice DAMAGE_DICE = new Dice(2, 6, 0);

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
        List<Creature> enemyCreatures = context.enemyCreatures();
        if (enemyCreatures == null || enemyCreatures.isEmpty()) {
            throw new IllegalArgumentException("Fireball requires at least one enemy creature");
        }

        Hero caster = context.caster();
        int intelligenceModifier = caster.getCharacteristic(Characteristics.INTELLIGENCE)
                .map(c -> c.modifier())
                .orElse(0);

        for (Creature creature : enemyCreatures) {
            if (creature.isAlive()) {
                int damage = DAMAGE_DICE.roll(roller) + intelligenceModifier;
                creature.takeDamage(damage);
            }
        }
    }
}