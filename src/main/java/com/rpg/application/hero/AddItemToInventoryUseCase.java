package com.rpg.application.hero;

import com.rpg.application.session.ConnectedPlayerFinder;
import com.rpg.domain.hero.Hero;
import com.rpg.domain.hero.HeroId;
import com.rpg.domain.hero.HeroRepository;
import com.rpg.domain.hero.exceptions.HeroNotFoundException;
import com.rpg.domain.hero.exceptions.HeroNotOwnedByPlayerException;
import com.rpg.domain.game.GameRepository;
import com.rpg.domain.item.Equipment;
import com.rpg.domain.item.EquipmentId;
import com.rpg.domain.item.EquipmentRepository;
import com.rpg.domain.item.Item;
import com.rpg.domain.item.exceptions.EquipmentNotFoundException;
import com.rpg.domain.lobby.LobbyRepository;
import com.rpg.domain.player.Player;
import com.rpg.domain.player.Pseudonym;

import java.util.Optional;
import java.util.function.Predicate;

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
        Player player = connectedPlayers.find(command.token());
        HeroId heroId = HeroId.of(command.heroId());
        EquipmentId equipmentId = EquipmentId.of(command.equipmentId());

        Equipment equip = equipment.findById(equipmentId)
                .orElseThrow(EquipmentNotFoundException::new);

        Hero updatedHero;
        synchronized (heroes) {
            Hero hero = heroes.findById(heroId)
                    .orElseThrow(() -> new HeroNotFoundException(heroId));

            ensurePlayerOwnsHero(player.pseudonym(), hero);

            hero.addItem(equip.item());
            heroes.save(hero);
            updatedHero = hero;
        }

        return buildOutput(updatedHero);
    }

    private void ensurePlayerOwnsHero(Pseudonym player, Hero hero) {
        boolean ownsDirectly = player.getValue().equals(hero.ownerId());
        boolean inLobbyOrGame = hasSelectedInALobby(player, hero.id()) || playsInAGame(player, hero.id());
        if (!ownsDirectly && !inLobbyOrGame) {
            throw new HeroNotOwnedByPlayerException();
        }
    }

    private boolean hasSelectedInALobby(Pseudonym player, HeroId heroId) {
        return lobbies.findAll().stream()
                .anyMatch(lobby -> lobby.hasPlayerSelectedHero(player, heroId));
    }

    private boolean playsInAGame(Pseudonym player, HeroId heroId) {
        return games.findAll().stream()
                .anyMatch(game -> game.hasPlayerPlayingHero(player, heroId));
    }

    private HeroInventoryOutput buildOutput(Hero hero) {
        var items = hero.getInventoryItems().stream()
                .map(this::findMatchingEquipment)
                .map(this::toOutput)
                .toList();

        return new HeroInventoryOutput(
                hero.id().getValue(),
                hero.name().getName(),
                hero.level(),
                items);
    }

    private Equipment findMatchingEquipment(Item item) {
        return findCatalogueEntry(catalogued -> catalogued.equals(item))
                .or(() -> findCatalogueEntry(item::isSameKindAs))
                .orElseGet(() -> syntheticEquipment(item));
    }

    private Optional<Equipment> findCatalogueEntry(Predicate<Item> matches) {
        return equipment.findAll().stream()
                .filter(entry -> matches.test(entry.item()))
                .findFirst();
    }

    private Equipment syntheticEquipment(Item item) {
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