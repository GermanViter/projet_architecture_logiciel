package com.rpg.domain.spell;

import com.rpg.domain.dice.DiceRoller;
import com.rpg.domain.game.Game;
import com.rpg.domain.hero.Hero;
import com.rpg.domain.creature.Creature;

import java.util.List;

public final class Bless implements SpellStrategy {
    private static final String NAME = "Bless";
    private static final int MANA_COST = 4;
    private static final int AC_BONUS = 1;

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
        List<Hero> alliedHeroes = context.alliedHeroes();
        if (alliedHeroes == null || alliedHeroes.isEmpty()) {
            throw new IllegalArgumentException("Bless requires at least one allied hero");
        }

        for (Hero hero : alliedHeroes) {
            if (hero.currentHp() > 0) {
                hero.grantTemporaryArmorClassBonus(AC_BONUS);
            }
        }
    }
}