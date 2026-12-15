package com.rpg.domain.spell;

import com.rpg.domain.hero.role.CharacterRole;
import com.rpg.domain.hero.role.Mage;
import com.rpg.domain.hero.role.Cleric;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public final class SpellRegistry {
    private final Map<String, Spell> spellsByName = new ConcurrentHashMap<>();
    private final Map<Class<? extends CharacterRole>, Map<String, Spell>> spellsByClass = new ConcurrentHashMap<>();

    public SpellRegistry() {
        registerMageSpells();
        registerClericSpells();
    }

    private void registerMageSpells() {
        var mageSpells = Map.of(
                "Magic Missile", new Spell(new MagicMissile()),
                "Fireball", new Spell(new Fireball())
        );
        spellsByClass.put(Mage.class, new ConcurrentHashMap<>(mageSpells));
        mageSpells.values().forEach(spell -> spellsByName.put(spell.name().toLowerCase(), spell));
    }

    private void registerClericSpells() {
        var clericSpells = Map.of(
                "Heal", new Spell(new Heal()),
                "Bless", new Spell(new Bless())
        );
        spellsByClass.put(Cleric.class, new ConcurrentHashMap<>(clericSpells));
        clericSpells.values().forEach(spell -> spellsByName.put(spell.name().toLowerCase(), spell));
    }

    public Optional<Spell> findByName(String name) {
        return Optional.ofNullable(spellsByName.get(name.toLowerCase()));
    }

    public Optional<Spell> findByNameForClass(String name, Class<? extends CharacterRole> heroClass) {
        Map<String, Spell> classSpells = spellsByClass.get(heroClass);
        if (classSpells == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(classSpells.get(name));
    }

    public Map<String, Spell> getSpellsForClass(Class<? extends CharacterRole> heroClass) {
        Map<String, Spell> classSpells = spellsByClass.get(heroClass);
        return classSpells != null ? Map.copyOf(classSpells) : Map.of();
    }

    public boolean canCast(String spellName, Class<? extends CharacterRole> heroClass) {
        return findByNameForClass(spellName, heroClass).isPresent();
    }
}