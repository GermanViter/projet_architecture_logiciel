package com.rpg.domain.hero;

import com.rpg.domain.dice.DiceRoller;
import com.rpg.domain.hero.characteristics.Characteristic;
import com.rpg.domain.hero.characteristics.Characteristics;
import com.rpg.domain.hero.exceptions.ClassRestrictionException;
import com.rpg.domain.hero.exceptions.HeroOutOfCombatException;
import com.rpg.domain.hero.exceptions.InvalidTargetException;
import com.rpg.domain.hero.exceptions.TargetOutOfCombatException;
import com.rpg.domain.hero.role.CharacterRole;
import com.rpg.domain.hero.species.Species;
import com.rpg.domain.item.Armor;
import com.rpg.domain.item.ArmorCategory;
import com.rpg.domain.item.Equipable;
import com.rpg.domain.item.HealingPotion;
import com.rpg.domain.item.Inventory;
import com.rpg.domain.item.Item;
import com.rpg.domain.item.Potion;
import com.rpg.domain.item.Usable;
import com.rpg.domain.item.Weapon;
import com.rpg.domain.item.exceptions.ItemNotOwnedException;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class Hero {
    private static final int STARTING_LEVEL = 1;
    private static final int MAX_LEVEL = 5;
    private static final int LEVEL_TWO = 2;
    private static final int LEVEL_THREE = 3;
    private static final int LEVEL_FOUR = 4;
    private static final int STARTING_EXPERIENCE = 0;
    private static final int NO_EXPERIENCE_GAIN = 0;
    private static final int NO_MODIFIER = 0;
    private static final int NO_HIT_POINTS = 0;
    private static final int MIN_HP_GAIN_PER_LEVEL = 1;
    private static final int BASE_HP_LEVEL_UP_DIVISOR = 2;
    private static final int LEVEL_TWO_XP_THRESHOLD = 300;
    private static final int LEVEL_THREE_XP_THRESHOLD = 900;
    private static final int LEVEL_FOUR_XP_THRESHOLD = 2700;
    private static final int LEVEL_FIVE_XP_THRESHOLD = 6500;

    private final HeroId id;
    private final String ownerId;
    private final HeroName name;
    private final Species species;
    private final List<Characteristic> characteristics;
    private final Inventory inventory;
    private final CharacterRole role;
    private int level;
    private int experience;
    private int maxHp;
    private int currentHp;
    private int currentMana;
    private int temporaryArmorClassBonus;
    private Weapon equippedWeapon;
    private Armor equippedArmor;

    public Hero(HeroName name, List<Characteristic> characteristics, CharacterRole role) {
        this(HeroId.generate(), "", name, Species.HUMAN, characteristics, role);
    }

    public Hero(HeroName name, Species species, List<Characteristic> characteristics, CharacterRole role) {
        this(HeroId.generate(), "", name, species, characteristics, role);
    }

    public Hero(HeroId id, String ownerId, HeroName name, List<Characteristic> characteristics, CharacterRole role) {
        this(id, ownerId, name, Species.HUMAN, characteristics, role);
    }

    public Hero(HeroId id, String ownerId, HeroName name, Species species,
                List<Characteristic> characteristics, CharacterRole role) {
        this(id, ownerId, name, species, characteristics, role, true);
    }

    private Hero(HeroId id, String ownerId, HeroName name, Species species,
                 List<Characteristic> characteristics, CharacterRole role, boolean addInitialEquipment) {
        this.id = id;
        this.ownerId = ownerId != null ? ownerId : "";
        this.name = name;
        this.species = species != null ? species : Species.HUMAN;
        this.characteristics = characteristics != null ? new ArrayList<>(characteristics) : new ArrayList<>();
        this.role = role;
        this.inventory = new Inventory();
        this.level = STARTING_LEVEL;
        this.experience = STARTING_EXPERIENCE;
        this.equippedWeapon = null;
        this.equippedArmor = null;
        this.maxHp = initialMaxHp();
        this.currentHp = this.maxHp;
        this.currentMana = maxMana();
        this.temporaryArmorClassBonus = 0;
        if (addInitialEquipment && role != null) {
            for (Item item : role.initialEquipment()) {
                if (!inventory.isFull()) {
                    addItem(item);
                }
            }
        }
    }

    private int initialMaxHp() {
        if (role == null) {
            return MIN_HP_GAIN_PER_LEVEL;
        }
        int constitutionModifier = modifierOf(Characteristics.CONSTITUTION);
        return Math.max(MIN_HP_GAIN_PER_LEVEL, role.baseHp() + constitutionModifier);
    }

    public Hero withOwnerId(String newOwnerId) {
        Hero copy = new Hero(this.id, newOwnerId, this.name, this.species, this.characteristics, this.role, false);
        copy.level = this.level;
        copy.experience = this.experience;
        copy.maxHp = this.maxHp;
        copy.currentMana = this.currentMana;
        copy.temporaryArmorClassBonus = this.temporaryArmorClassBonus;
        for (Item item : this.getInventoryItems()) {
            if (!copy.inventory.isFull()) {
                copy.addItem(item);
            }
        }
        copy.equippedWeapon = this.equippedWeapon;
        copy.equippedArmor = this.equippedArmor;
        copy.currentHp = Math.min(copy.maxHp, this.currentHp);
        return copy;
    }

    public void gainExperience(int amount) {
        if (amount <= NO_EXPERIENCE_GAIN) {
            return;
        }
        this.experience += amount;
        int targetLevel = targetLevelForExperience(this.experience);
        while (this.level < targetLevel) {
            levelUpOnce();
        }
    }

    private void levelUpOnce() {
        this.level++;
        int hpGain = hpGainOnLevelUp();
        this.maxHp += hpGain;
        this.currentHp += hpGain;
    }

    private int hpGainOnLevelUp() {
        if (role == null) {
            return MIN_HP_GAIN_PER_LEVEL;
        }
        int constitutionModifier = modifierOf(Characteristics.CONSTITUTION);
        int rawGain = (role.baseHp() / BASE_HP_LEVEL_UP_DIVISOR) + constitutionModifier;
        return Math.max(MIN_HP_GAIN_PER_LEVEL, rawGain);
    }

    private static int targetLevelForExperience(int totalXp) {
        if (totalXp >= LEVEL_FIVE_XP_THRESHOLD) {
            return MAX_LEVEL;
        }
        if (totalXp >= LEVEL_FOUR_XP_THRESHOLD) {
            return LEVEL_FOUR;
        }
        if (totalXp >= LEVEL_THREE_XP_THRESHOLD) {
            return LEVEL_THREE;
        }
        if (totalXp >= LEVEL_TWO_XP_THRESHOLD) {
            return LEVEL_TWO;
        }
        return STARTING_LEVEL;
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

    public void use(Usable item, DiceRoller roller) {
        if (!hasItem(item)) {
            throw new ItemNotOwnedException(item);
        }

        if (item instanceof Potion potion) {
            int healedAmount = potion.getHealing().roll(roller);
            heal(healedAmount);
            removeItem(item);
        } else {
            item.use();
        }
    }

    public int use(HealingPotion potion, DiceRoller roller) {
        if (!hasItem(potion)) {
            throw new ItemNotOwnedException(potion);
        }

        int rolledHeal = potion.getHealing().roll(roller);
        int missingHp = maxHp() - currentHp;
        int actualHealed = Math.min(rolledHeal, missingHp);

        if (actualHealed > NO_HIT_POINTS) {
            heal(actualHealed);
        }
        removeItem(potion);
        return actualHealed;
    }

    public void takeDamage(int amount) {
        this.currentHp = Math.max(NO_HIT_POINTS, this.currentHp - amount);
    }

    public void heal(int amount) {
        if (amount <= 0) {
            return;
        }
        this.currentHp = Math.min(maxHp(), this.currentHp + amount);
    }

    public int currentHp() {
        return currentHp;
    }

    public boolean isDefeated() {
        return currentHp == NO_HIT_POINTS;
    }

    public AttackResult attack(Hero target, DiceRoller roller) {
        ensureCanAttack(target);
        return wornAttack().against(this, target, roller);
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

    public boolean isOwnedBy(String playerId) {
        return ownerId.equals(playerId);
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

    private void removeItem(Item item) {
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

    public int maxHp() {
        return maxHp;
    }

    public int maxMana() {
        return role != null ? role.baseMana() : 0;
    }

    public int currentMana() {
        return currentMana;
    }

    public void spendMana(int amount) {
        if (amount <= 0) {
            return;
        }
        this.currentMana = Math.max(0, this.currentMana - amount);
    }

    public void restoreMana() {
        this.currentMana = maxMana();
    }

    public int armorClass() {
        int dexterityModifier = modifierOf(Characteristics.DEXTERITY);
        int baseArmorClass = equippedArmor()
                .map(armor -> armor.armorClass(dexterityModifier))
                .orElse(ArmorCategory.NONE.armorClass(dexterityModifier));
        return baseArmorClass + temporaryArmorClassBonus;
    }

    public void grantTemporaryArmorClassBonus(int bonus) {
        this.temporaryArmorClassBonus = Math.max(this.temporaryArmorClassBonus, bonus);
    }

    public void clearTemporaryArmorClassBonus() {
        this.temporaryArmorClassBonus = 0;
    }

    private int modifierOf(Characteristics type) {
        return getCharacteristic(type)
                .map(Characteristic::modifier)
                .orElse(NO_MODIFIER);
    }
}