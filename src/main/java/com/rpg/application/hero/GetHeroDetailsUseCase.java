package com.rpg.application.hero;

import com.rpg.application.session.ConnectedPlayerFinder;
import com.rpg.domain.hero.Hero;
import com.rpg.domain.hero.HeroId;
import com.rpg.domain.hero.HeroRepository;
import com.rpg.domain.hero.exceptions.HeroNotFoundException;
import com.rpg.domain.hero.exceptions.HeroNotOwnedByPlayerException;
import com.rpg.domain.item.EquipmentRepository;
import com.rpg.domain.player.Player;

public final class GetHeroDetailsUseCase {
    private final ConnectedPlayerFinder connectedPlayers;
    private final HeroRepository heroes;
    private final EquipmentRepository equipment;

    public GetHeroDetailsUseCase(ConnectedPlayerFinder connectedPlayers,
                                 HeroRepository heroes,
                                 EquipmentRepository equipment) {
        this.connectedPlayers = connectedPlayers;
        this.heroes = heroes;
        this.equipment = equipment;
    }

    public HeroDetailsOutput execute(GetHeroDetailsCommand command) {
        Player requester = connectedPlayers.find(command.token());

        HeroId heroId = HeroId.of(command.heroId());
        Hero hero = heroes.findById(heroId)
                .orElseThrow(() -> new HeroNotFoundException(heroId));

        ensureHeroBelongsToRequester(requester, hero);

        return HeroDetailsOutput.from(hero, equipment);
    }

    private static void ensureHeroBelongsToRequester(Player requester, Hero hero) {
        if (!hero.ownerId().equals(requester.pseudonym().getValue())) {
            throw new HeroNotOwnedByPlayerException();
        }
    }
}