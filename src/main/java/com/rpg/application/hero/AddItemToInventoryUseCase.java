package com.rpg.application.hero;

import com.rpg.application.session.ConnectedPlayerFinder;
import com.rpg.domain.hero.Hero;
import com.rpg.domain.hero.HeroId;
import com.rpg.domain.hero.HeroRepository;
import com.rpg.domain.hero.exceptions.HeroNotFoundException;
import com.rpg.domain.game.GameRepository;
import com.rpg.domain.item.Equipment;
import com.rpg.domain.item.EquipmentId;
import com.rpg.domain.item.EquipmentRepository;
import com.rpg.domain.item.Item;
import com.rpg.domain.item.exceptions.EquipmentNotFoundException;
import com.rpg.domain.lobby.LobbyRepository;
import com.rpg.domain.player.Player;


public final class AddItemToInventoryUseCase {
    private final ConnectedPlayerFinder connectedPlayers;
    private final HeroRepository heroes;
    private final EquipmentRepository equipment;
    private final HeroAccessPolicy heroAccess;

    public AddItemToInventoryUseCase(ConnectedPlayerFinder connectedPlayers,
                                     HeroRepository heroes,
                                     EquipmentRepository equipment,
                                     LobbyRepository lobbies,
                                     GameRepository games) {
        this.connectedPlayers = connectedPlayers;
        this.heroes = heroes;
        this.equipment = equipment;
        this.heroAccess = new HeroAccessPolicy(lobbies, games);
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

            heroAccess.ensureCanActOn(player.pseudonym(), hero);

            hero.addItem(equip.item());
            heroes.save(hero);
            updatedHero = hero;
        }

        return buildOutput(updatedHero);
    }

    private HeroInventoryOutput buildOutput(Hero hero) {
        CatalogueEquipmentResolver resolver = new CatalogueEquipmentResolver(equipment.findAll());
        var items = hero.getInventoryItems().stream()
                .map(resolver::resolve)
                .map(this::toOutput)
                .toList();

        return new HeroInventoryOutput(
                hero.id().getValue(),
                hero.name().getName(),
                hero.level(),
                items);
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