package com.rpg.application.hero;

import com.rpg.application.session.ConnectedPlayerFinder;
import com.rpg.domain.hero.Hero;
import com.rpg.domain.hero.HeroId;
import com.rpg.domain.hero.HeroName;
import com.rpg.domain.hero.HeroRepository;
import com.rpg.domain.hero.exceptions.HeroNotFoundException;
import com.rpg.domain.hero.exceptions.HeroNotOwnedByPlayerException;
import com.rpg.domain.game.Game;
import com.rpg.domain.game.GameRepository;
import com.rpg.domain.item.Equipment;
import com.rpg.domain.item.EquipmentId;
import com.rpg.domain.item.EquipmentRepository;
import com.rpg.domain.item.Item;
import com.rpg.domain.item.exceptions.EquipmentNotFoundException;
import com.rpg.domain.item.exceptions.InventoryFullException;
import com.rpg.domain.lobby.Lobby;
import com.rpg.domain.lobby.LobbyRepository;
import com.rpg.domain.player.Player;
import com.rpg.domain.player.Pseudonym;

import java.util.Optional;

public final class AddItemToInventoryUseCase {
    private final ConnectedPlayerFinder connectedPlayers;
    private final HeroRepository heroes;
    private final EquipmentRepository equipment;
    private final LobbyRepository lobbies;
    private final GameRepository games;

    public AddItemToInventoryUseCase(ConnectedPlayerFinder connectedPlayers,
                                     HeroRepository heroes,
                                     EquipmentRepository equipment,
                                     LobbyRepository lobbies,
                                     GameRepository games) {
        this.connectedPlayers = connectedPlayers;
        this.heroes = heroes;
        this.equipment = equipment;
        this.lobbies = lobbies;
        this.games = games;
    }

    public HeroInventoryOutput execute(AddItemToInventoryCommand command) {
        // Authenticate player (throws if invalid)
        Player player = connectedPlayers.find(command.token());

        // Find hero by ID
        HeroId heroId = HeroId.of(command.heroId());
        Hero hero = heroes.findById(heroId)
                .orElseThrow(() -> new HeroNotFoundException(heroId));

        // Check ownership: hero must belong to this player in a lobby or game
        ensurePlayerOwnsHero(player.pseudonym(), heroId);

        // Find equipment by ID
        EquipmentId equipmentId = EquipmentId.of(command.equipmentId());
        Equipment equip = equipment.findById(equipmentId)
                .orElseThrow(() -> new EquipmentNotFoundException());

        // Add item to hero's inventory
        try {
            hero.addItem(equip.item());
        } catch (InventoryFullException e) {
            throw new InventoryFullException();
        }

        // Build output
        return buildOutput(hero);
    }

    private void ensurePlayerOwnsHero(Pseudonym playerPseudonym, HeroId heroId) {
        // Check if hero is selected in any lobby by another player
        boolean heroOwnedByAnotherInLobby = lobbies.findAll().stream()
                .flatMap(lobby -> lobby.members().stream())
                .filter(member -> member.selectedHeroName().isPresent())
                .anyMatch(member -> {
                    String selectedHeroName = member.selectedHeroName().map(HeroName::getName).orElse(null);
                    return selectedHeroName != null && !member.pseudonym().equals(playerPseudonym)
                            && heroes.findByName(new HeroName(selectedHeroName))
                                    .map(h -> h.id().equals(heroId))
                                    .orElse(false);
                });

        if (heroOwnedByAnotherInLobby) {
            throw new HeroNotOwnedByPlayerException();
        }

        // Check if hero is in a game with another player
        boolean heroOwnedByAnotherInGame = games.findAll().stream()
                .flatMap(game -> game.snapshot().participants().stream())
                .anyMatch(participant -> participant.heroId().equals(heroId)
                        && !participant.player().equals(playerPseudonym));

        if (heroOwnedByAnotherInGame) {
            throw new HeroNotOwnedByPlayerException();
        }
    }

    private HeroInventoryOutput buildOutput(Hero hero) {
        var items = hero.getInventoryItems().stream()
                .map(item -> findMatchingEquipment(item))
                .map(this::toOutput)
                .toList();

        return new HeroInventoryOutput(
                hero.id().getValue(),
                hero.name().getName(),
                hero.level(),
                items);
    }

    private Equipment findMatchingEquipment(Item item) {
        return equipment.findAll().stream()
                .filter(eq -> eq.item().equals(item))
                .findFirst()
                .orElseGet(() -> syntheticEquipment(item));
    }

    private Equipment syntheticEquipment(Item item) {
        // Fallback for items not in catalogue (e.g., starter equipment)
        return new Equipment(new EquipmentId("unknown-" + item.getName().toLowerCase().replace(" ", "-")), item);
    }

    private HeroInventoryOutput.InventoryItemOutput toOutput(Equipment equipment) {
        Item item = equipment.item();
        String details = switch (item) {
            case com.rpg.domain.item.Weapon weapon ->
                    weapon.getDamage().toString() + " (" + weapon.getCharacteristic().name() + ")";
            case com.rpg.domain.item.Armor armor ->
                    "AC " + armor.getCategory().baseProtection() +
                            (armor.getCategory().allowsDexterityBonus() ? " + DEX" : "");
            case com.rpg.domain.item.HealingPotion potion ->
                    potion.getHealing().toString();
            default -> "";
        };

        String type = switch (item) {
            case com.rpg.domain.item.Weapon ignored -> "WEAPON";
            case com.rpg.domain.item.Armor ignored -> "ARMOR";
            case com.rpg.domain.item.HealingPotion ignored -> "POTION";
            default -> "UNKNOWN";
        };

        return new HeroInventoryOutput.InventoryItemOutput(
                equipment.id().value(),
                item.getName(),
                type,
                details);
    }
}