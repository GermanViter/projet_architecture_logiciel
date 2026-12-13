package com.rpg.application.hero;

import com.rpg.application.session.ConnectedPlayerFinder;
import com.rpg.domain.dice.DiceRoller;
import com.rpg.domain.hero.Hero;
import com.rpg.domain.hero.HeroId;
import com.rpg.domain.hero.HeroRepository;
import com.rpg.domain.hero.exceptions.HeroNotFoundException;
import com.rpg.domain.hero.exceptions.HeroOutOfCombatException;
import com.rpg.domain.game.GameRepository;
import com.rpg.domain.item.Equipment;
import com.rpg.domain.item.EquipmentId;
import com.rpg.domain.item.EquipmentRepository;
import com.rpg.domain.item.HealingPotion;
import com.rpg.domain.item.Item;
import com.rpg.domain.item.exceptions.EquipmentNotFoundException;
import com.rpg.domain.item.exceptions.ItemNotOwnedException;
import com.rpg.domain.item.exceptions.ItemNotUsableException;
import com.rpg.domain.lobby.LobbyRepository;
import com.rpg.domain.player.Player;
import com.rpg.domain.player.Pseudonym;

import java.util.Optional;

public final class UseItemUseCase {
    private final ConnectedPlayerFinder connectedPlayers;
    private final HeroRepository heroes;
    private final EquipmentRepository equipment;
    private final LobbyRepository lobbies;
    private final GameRepository games;
    private final DiceRoller diceRoller;

    public UseItemUseCase(ConnectedPlayerFinder connectedPlayers,
                          HeroRepository heroes,
                          EquipmentRepository equipment,
                          LobbyRepository lobbies,
                          GameRepository games,
                          DiceRoller diceRoller) {
        this.connectedPlayers = connectedPlayers;
        this.heroes = heroes;
        this.equipment = equipment;
        this.lobbies = lobbies;
        this.games = games;
        this.diceRoller = diceRoller;
    }

    public UseItemOutput execute(UseItemCommand command) {
        Player player = connectedPlayers.find(command.token());

        HeroId heroId = HeroId.of(command.heroId());
        Hero hero = heroes.findById(heroId)
                .orElseThrow(() -> new HeroNotFoundException(heroId));

        ensurePlayerOwnsHero(player.pseudonym(), heroId);
        ensureHeroIsNotOutOfCombat(heroId);

        EquipmentId equipmentId = EquipmentId.of(command.equipmentId());
        Equipment equip = equipment.findById(equipmentId)
                .orElseThrow(() -> new EquipmentNotFoundException());

        ensureHeroHasItem(hero, equip.item());
        ensureItemIsHealingPotion(equip.item());

        @SuppressWarnings("unchecked")
        HealingPotion potion = (HealingPotion) equip.item();
        int healed = hero.use(potion, diceRoller);

        return new UseItemOutput(
                equip.id().value(),
                healed,
                new UseItemOutput.HitPoints(hero.currentHp(), hero.maxHp())
        );
    }

    private void ensurePlayerOwnsHero(Pseudonym playerPseudonym, HeroId heroId) {
        boolean heroOwnedByAnotherInLobby = lobbies.findAll().stream()
                .flatMap(lobby -> lobby.members().stream())
                .filter(member -> member.selectedHeroName().isPresent())
                .anyMatch(member -> {
                    String selectedHeroName = member.selectedHeroName().map(heroName -> heroName.getName()).orElse(null);
                    return selectedHeroName != null && !member.pseudonym().equals(playerPseudonym)
                            && heroes.findByName(new com.rpg.domain.hero.HeroName(selectedHeroName))
                                    .map(h -> h.id().equals(heroId))
                                    .orElse(false);
                });

        if (heroOwnedByAnotherInLobby) {
            throw new com.rpg.domain.hero.exceptions.HeroNotOwnedByPlayerException();
        }

        boolean heroOwnedByAnotherInGame = games.findAll().stream()
                .flatMap(game -> game.snapshot().participants().stream())
                .anyMatch(participant -> participant.heroId().equals(heroId)
                        && !participant.player().equals(playerPseudonym));

        if (heroOwnedByAnotherInGame) {
            throw new com.rpg.domain.hero.exceptions.HeroNotOwnedByPlayerException();
        }
    }

    private void ensureHeroIsNotOutOfCombat(HeroId heroId) {
        boolean heroEliminatedInGame = games.findAll().stream()
                .flatMap(game -> game.snapshot().participants().stream())
                .anyMatch(participant -> participant.heroId().equals(heroId)
                        && participant.currentHp() == 0);

        if (heroEliminatedInGame) {
            throw new HeroOutOfCombatException();
        }
    }

    private void ensureHeroHasItem(Hero hero, Item item) {
        if (!hero.hasItem(item)) {
            throw new ItemNotOwnedException(item);
        }
    }

    private void ensureItemIsHealingPotion(Item item) {
        if (!(item instanceof HealingPotion)) {
            throw new ItemNotUsableException();
        }
    }
}