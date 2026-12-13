package com.rpg.domain.hero;

import com.rpg.domain.dice.DiceRoller;
import com.rpg.domain.hero.characteristics.Characteristic;
import com.rpg.domain.hero.characteristics.Characteristics;
import com.rpg.domain.hero.exceptions.ClassRestrictionException;
import com.rpg.domain.hero.exceptions.HeroOutOfCombatException;
import com.rpg.domain.hero.exceptions.InvalidTargetException;
import com.rpg.domain.hero.exceptions.TargetOutOfCombatException;
import com.rpg.domain.hero.role.CharacterRole;
import com.rpg.domain.item.Armor;
import com.rpg.domain.item.ArmorCategory;
import com.rpg.domain.item.Equipable;
import com.rpg.domain.item.Inventory;
import com.rpg.domain.item.Item;
import com.rpg.domain.item.Potion;
import com.rpg.domain.item.Usable;
import com.rpg.domain.item.Weapon;
import com.rpg.domain.item.exceptions.ItemNotOwnedException;
import com.rpg.domain.item.exceptions.ItemNotUsableException;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class Hero {
    private static final int STARTING_LEVEL = 1;
    private static final int STARTING_EXPERIENCE = 0;
    private static final int NO_MODIFIER = 0;
    private static final int NO_HIT_POINTS = 0;

    private final HeroId id;
    private final String ownerId;
    private final HeroName name;
    private final List<Characteristic> characteristics;
    private final Inventory inventory;
    private final CharacterRole role;
    private final Species species;
    private int level;
    private int experience;
    private int currentHp;
    private Weapon equippedWeapon;
    private Armor equippedArmor;

    public Hero(HeroName name, List<Characteristic> characteristics, CharacterRole role) {
        this(HeroId.generate(), "", name, characteristics, role, Species.HUMAN);
    }

    public Hero(HeroId id, String ownerId, HeroName name, List<Characteristic> characteristics, CharacterRole role, Species species) {
        this.id = id;
        this.ownerId = ownerId != null ? ownerId : "";
        this.name = name;
        this.characteristics = characteristics != null ? new ArrayList<>(characteristics) : new ArrayList<>();
        this.role = role;
        this.species = species;
        this.inventory = new Inventory();
        this.level = STARTING_LEVEL;
        this.experience = STARTING_EXPERIENCE;
        this.equippedWeapon = null;
        this.equippedArmor = null;
        this.currentHp = maxHp();
        for (Item item : role.initialEquipment()) {
            if (!inventory.isFull()) {
                addItem(item);
            }
        }
    }

    public void equip(Equipable item) {
        item.equip(this);
    }

    public void equipWeapon(Weapon weapon) {
        ensureCanEquip(weapon);
        this.equippedWeapon = weapon;
    }

    public void equipArmor(Armor armor) {
        ensureCanEquip(armor);
        this.equippedArmor = armor;
    }

    public void unequipWeapon() {
        this.equippedWeapon = null;
    }

    public void unequipArmor() {
        this.equippedArmor = null;
    }

    private void ensureCanEquip(Equipable item) {
        if (!hasItem(item)) {
            throw new ItemNotOwnedException(item);
        }

        if (!item.canBeEquippedBy(role)) {
            throw new ClassRestrictionException(item.getName(), role);
        }
    }

    public Optional<Weapon> equippedWeapon() {
        return Optional.ofNullable(equippedWeapon);
    }

    public Optional<Armor> equippedArmor() {
        return Optional.ofNullable(equippedArmor);
    }

    public int use(Usable item, DiceRoller roller) {
        if (!hasItem(item)) {
            throw new ItemNotOwnedException(item);
        }

        if (item instanceof Potion potion) {
            int healedAmount = potion.getHealing().roll(roller);
            int actuallyHealed = heal(healedAmount);
            removeItem(item);
            return actuallyHealed;
        } else {
            throw new ItemNotUsableException();
        }
    }

    public void takeDamage(int amount) {
        this.currentHp = Math.max(NO_HIT_POINTS, this.currentHp - amount);
    }

    public int heal(int amount) {
        int maxHp = maxHp();
        int newHp = Math.min(maxHp, this.currentHp + amount);
        int actuallyHealed = newHp - this.currentHp;
        this.currentHp = newHp;
        return actuallyHealed;
    }

    public int currentHp() {
        return currentHp;
    }

    public boolean isDefeated() {
        return currentHp == NO_HIT_POINTS;
    }

    public AttackResult attack(Hero target, DiceRoller roller) {
        ensureCanAttack(target);
        return wornAttack().against(target, roller);
    }

    private void ensureCanAttack(Hero target) {
        if (isDefeated()) {
            throw new HeroOutOfCombatException(name);
        }
        if (target.isDefeated()) {
            throw new TargetOutOfCombatException(target.name);
        }
        if (id.equals(target.id)) {
            throw new InvalidTargetException(name);
        }
    }

    private Attack wornAttack() {
        AttackProfile profile = equippedWeapon()
                .map(Weapon::attackProfile)
                .orElse(AttackProfile.FISTS);
        return new Attack(profile.damage(), modifierOf(profile.characteristic()));
    }

    public HeroId id() {
        return id;
    }

    public String ownerId() {
        return ownerId;
    }

    public HeroName name() {
        return name;
    }

    public Species species() {
        return species;
    }

    public List<Characteristic> characteristics() {
        return List.copyOf(characteristics);
    }

    public Optional<Characteristic> getCharacteristic(Characteristics type) {
        return characteristics.stream()
                .filter(c -> c.type() == type)
                .findFirst();
    }

    public int level() {
        return level;
    }

    public int experience() {
        return experience;
    }

    public CharacterRole role() {
        return role;
    }

    public void addItem(Item item) {
        inventory.addItem(item);
    }

    public void removeItem(Item item) {
        inventory.removeItem(item);
    }

    public boolean hasItem(Item item) {
        return inventory.contains(item);
    }

    public int getInventorySize() {
        return inventory.size();
    }

    public List<Item> getInventoryItems() {
        return inventory.items();
    }

    public int armorClass() {
        int dexterityModifier = modifierOf(Characteristics.DEXTERITY);
        return equippedArmor()
                .map(armor -> armor.armorClass(dexterityModifier))
                .orElse(ArmorCategory.NONE.armorClass(dexterityModifier));
    }

    public int maxHp() {
        int constitutionModifier = modifierOf(Characteristics.CONSTITUTION);
        return Math.max(1, role.baseHp() + constitutionModifier);
    }

    private int modifierOf(Characteristics type) {
        return getCharacteristic(type)
                .map(Characteristic::modifier)
                .orElse(NO_MODIFIER);
    }
}
