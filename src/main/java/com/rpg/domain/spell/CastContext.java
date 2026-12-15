package com.rpg.domain.spell;

import com.rpg.domain.hero.Hero;
import com.rpg.domain.creature.Creature;
import java.util.List;

public record CastContext(
        Hero caster,
        List<Creature> enemyCreatures,
        List<Hero> alliedHeroes,
        Creature singleEnemyTarget,
        Hero singleAllyTarget
) {
    public static CastContext forSingleEnemy(Hero caster, List<Creature> enemyCreatures, List<Hero> alliedHeroes, Creature target) {
        return new CastContext(caster, enemyCreatures, alliedHeroes, target, null);
    }

    public static CastContext forAllEnemies(Hero caster, List<Creature> enemyCreatures, List<Hero> alliedHeroes) {
        return new CastContext(caster, enemyCreatures, alliedHeroes, null, null);
    }

    public static CastContext forSingleAlly(Hero caster, List<Creature> enemyCreatures, List<Hero> alliedHeroes, Hero target) {
        return new CastContext(caster, enemyCreatures, alliedHeroes, null, target);
    }

    public static CastContext forAllAllies(Hero caster, List<Creature> enemyCreatures, List<Hero> alliedHeroes) {
        return new CastContext(caster, enemyCreatures, alliedHeroes, null, null);
    }

    public static CastContext forSelf(Hero caster, List<Creature> enemyCreatures, List<Hero> alliedHeroes) {
        return new CastContext(caster, enemyCreatures, alliedHeroes, null, caster);
    }
}