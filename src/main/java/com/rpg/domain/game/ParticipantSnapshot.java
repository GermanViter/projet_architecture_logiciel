package com.rpg.domain.game;

import com.rpg.domain.hero.HeroId;
import com.rpg.domain.hero.HeroName;
import com.rpg.domain.player.Pseudonym;

public record ParticipantSnapshot(
        HeroId heroId,
        HeroName heroName,
        Pseudonym player,
        int level,
        int currentHp,
        int maxHp
) {}
