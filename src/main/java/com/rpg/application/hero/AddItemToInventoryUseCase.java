package com.rpg.application.hero;

import com.rpg.application.session.ConnectedPlayerFinder;
import com.rpg.domain.hero.Hero;
import com.rpg.domain.hero.HeroId;
import com.rpg.domain.hero.HeroRepository;
import com.rpg.domain.hero.exceptions.HeroNotFoundException;
import com.rpg.domain.item.Equipment;
import com.rpg.domain.item.EquipmentId;
import com.rpg.domain.item.EquipmentRepository;
import com.rpg.domain.item.Item;
import com.rpg.domain.item.exceptions.EquipmentNotFoundException;
import com.rpg.domain.item.exceptions.InventoryFullException;

public final class AddItemToInventoryUseCase {
    private final ConnectedPlayerFinder connectedPlayers;
    private final HeroRepository heroes;
    private final EquipmentRepository equipment;

    public AddItemToInventoryUseCase(ConnectedPlayerFinder connectedPlayers,
                                     HeroRepository heroes,
                                     EquipmentRepository equipment) {
        this.connectedPlayers = connectedPlayers;
        this.heroes = heroes;
        this.equipment = equipment;
    }

    public HeroInventoryOutput execute(AddItemToInventoryCommand command) {
        // Authenticate player (throws if invalid)
        connectedPlayers.find(command.token());

        // Find hero by ID
        HeroId heroId = HeroId.of(command.heroId());
        Hero hero = heroes.findById(heroId)
                .orElseThrow(() -> new HeroNotFoundException(heroId));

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