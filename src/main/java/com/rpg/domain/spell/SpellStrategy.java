package com.rpg.domain.spell;

import com.rpg.domain.dice.DiceRoller;
import com.rpg.domain.game.Game;

public interface SpellStrategy {
    String name();
    int manaCost();
    void cast(Game game, DiceRoller roller, CastContext context);
}