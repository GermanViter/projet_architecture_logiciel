package com.rpg.domain.spell;

import com.rpg.domain.dice.DiceRoller;
import com.rpg.domain.game.Game;
import com.rpg.domain.hero.Hero;

public final class Spell {
    private final SpellStrategy strategy;

    public Spell(SpellStrategy strategy) {
        this.strategy = strategy;
    }

    public String name() {
        return strategy.name();
    }

    public int manaCost() {
        return strategy.manaCost();
    }

    public void cast(Hero caster, Game game, DiceRoller roller, CastContext context) {
        if (caster.currentMana() < manaCost()) {
            throw new InsufficientManaException(manaCost(), caster.currentMana());
        }
        strategy.cast(game, roller, context);
        caster.spendMana(manaCost());
    }
}