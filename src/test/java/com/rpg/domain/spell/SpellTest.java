package com.rpg.domain.spell;

import com.rpg.domain.dice.DiceRoller;
import com.rpg.domain.dice.fixtures.StubDiceRoller;
import com.rpg.domain.game.Game;
import com.rpg.domain.game.Participant;
import com.rpg.domain.lobby.LobbyId;
import com.rpg.domain.hero.Hero;
import com.rpg.domain.hero.HeroName;
import com.rpg.domain.hero.characteristics.Characteristic;
import com.rpg.domain.hero.characteristics.Characteristics;
import com.rpg.domain.hero.role.Cleric;
import com.rpg.domain.hero.role.Mage;
import com.rpg.domain.hero.species.Species;
import com.rpg.domain.creature.Creature;
import com.rpg.domain.creature.CreatureCategory;
import com.rpg.domain.player.Pseudonym;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SpellTest {
    private static final int D8_FACES = 8;
    private static final int LOWEST_ROLL = 1;
    private static final int LOWEST_CREATION_SCORE = 3;
    private static final int WOUND = 5;
    private static final int BLESS_AC_BONUS = 1;
    private static final int AVERAGE_SCORE = 10;

    private Hero mage;
    private Hero cleric;
    private Creature goblin;
    private Creature orc;
    private Game game;
    private DiceRoller roller;

    @BeforeEach
    void setUp() {
        var characteristics = List.of(
                new Characteristic(Characteristics.STRENGTH, 10),
                new Characteristic(Characteristics.DEXTERITY, 14),
                new Characteristic(Characteristics.CONSTITUTION, 12),
                new Characteristic(Characteristics.INTELLIGENCE, 16),
                new Characteristic(Characteristics.WISDOM, 14),
                new Characteristic(Characteristics.CHARISMA, 10)
        );

        mage = new Hero(
                new HeroName("Mage"),
                Species.HUMAN,
                characteristics,
                new Mage()
        );
        mage = mage.withOwnerId("player1");

        cleric = new Hero(
                new HeroName("Cleric"),
                Species.HUMAN,
                characteristics,
                new Cleric()
        );
        cleric = cleric.withOwnerId("player2");

        goblin = new Creature(CreatureCategory.GOBLIN);
        orc = new Creature(CreatureCategory.ORC);

        var participants = List.of(
                new Participant(new Pseudonym("player1"), mage),
                new Participant(new Pseudonym("player2"), cleric)
        );
        game = Game.startedFrom(LobbyId.of("lobby1"), participants);
    }

    @Test
    void magicMissile_dealsDamageToSingleEnemy() {
        var spell = new Spell(new MagicMissile());
        var context = CastContext.forSingleEnemy(mage, List.of(goblin, orc), List.of(mage, cleric), goblin);

        roller = StubDiceRoller.rolling(6, 3);
        spell.cast(mage, game, roller, context);

        assertThat(mage.currentMana()).isEqualTo(8); // 10 - 2
        // INT 16 = +3 mod, 1d6(3) + 3 = 6 damage, goblin 7 HP -> 1 HP
        assertThat(goblin.currentHealth()).isEqualTo(1);
    }

    @Test
    void magicMissile_throwsWhenInsufficientMana() {
        var spell = new Spell(new MagicMissile());
        var context = CastContext.forSingleEnemy(mage, List.of(goblin), List.of(mage, cleric), goblin);

        // Spend all mana
        mage.spendMana(10);

        InsufficientManaException exception = assertThrows(InsufficientManaException.class,
                () -> spell.cast(mage, game, roller, context));

        assertThat(exception.required()).isEqualTo(2);
        assertThat(exception.available()).isEqualTo(0);
    }

    @Test
    void magicMissile_throwsWhenNoTarget() {
        var spell = new Spell(new MagicMissile());
        var context = CastContext.forAllEnemies(mage, List.of(goblin), List.of(mage, cleric));

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> spell.cast(mage, game, roller, context));

        assertThat(exception).hasMessageThat().contains("single enemy target");
    }

    @Test
    void fireball_dealsDamageToAllEnemies() {
        var spell = new Spell(new Fireball());
        var context = CastContext.forAllEnemies(mage, List.of(goblin, orc), List.of(mage, cleric));

        // 2 creatures × 2d6 each = 4 d6 rolls: goblin(4,5), orc(2,3)
        roller = StubDiceRoller.rolling(6, 4, 5, 2, 3);
        spell.cast(mage, game, roller, context);

        assertThat(mage.currentMana()).isEqualTo(6); // 10 - 4
        // Goblin: 7 - (4+5 + 3) = 7 - 12 = 0 (min 0)
        // Orc: 15 - (2+3 + 3) = 15 - 8 = 7
        assertThat(goblin.currentHealth()).isEqualTo(0);
        assertThat(orc.currentHealth()).isEqualTo(7);
    }

    @Test
    void fireball_onlyAffectsLivingEnemies() {
        var spell = new Spell(new Fireball());
        goblin.takeDamage(10); // Defeat goblin
        var context = CastContext.forAllEnemies(mage, List.of(goblin, orc), List.of(mage, cleric));

        // Only orc is alive: 1 creature × 2d6 = 2 d6 rolls: orc(2,3)
        roller = StubDiceRoller.rolling(6, 2, 3);
        spell.cast(mage, game, roller, context);

        assertThat(goblin.currentHealth()).isEqualTo(0); // Already defeated
        // Orc: 15 - (2+3 + 3) = 15 - 8 = 7
        assertThat(orc.currentHealth()).isEqualTo(7);
    }

    @Test
    void fireball_throwsWhenNoEnemies() {
        var spell = new Spell(new Fireball());
        var context = CastContext.forAllEnemies(mage, List.of(), List.of(mage, cleric));

        roller = StubDiceRoller.rolling(6, 3);
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> spell.cast(mage, game, roller, context));

        assertThat(exception).hasMessageThat().contains("at least one enemy creature");
    }

    @Test
    void heal_restoresHpToAlly() {
        var spell = new Spell(new Heal());
        cleric.takeDamage(5);
        var context = CastContext.forSingleAlly(cleric, List.of(goblin), List.of(mage, cleric), cleric);

        roller = StubDiceRoller.rolling(8, 5);
        spell.cast(cleric, game, roller, context);

        assertThat(cleric.currentMana()).isEqualTo(5); // 8 - 3
        assertThat(cleric.currentHp()).isEqualTo(cleric.maxHp()); // Fully healed
    }

    @Test
    void heal_canTargetDefeatedHero() {
        var spell = new Spell(new Heal());
        cleric.takeDamage(cleric.maxHp()); // Defeat cleric
        var context = CastContext.forSingleAlly(mage, List.of(goblin), List.of(mage, cleric), cleric);

        roller = StubDiceRoller.rolling(8, 4);
        spell.cast(mage, game, roller, context);

        assertThat(cleric.currentHp()).isEqualTo(6); // 4 + 2 Wis mod
        assertThat(cleric.isDefeated()).isFalse();
    }

    @Test
    void heal_throwsWhenInsufficientMana() {
        var spell = new Spell(new Heal());
        cleric.spendMana(8); // Spend all mana
        var context = CastContext.forSingleAlly(cleric, List.of(goblin), List.of(mage, cleric), cleric);

        InsufficientManaException exception = assertThrows(InsufficientManaException.class,
                () -> spell.cast(cleric, game, roller, context));

        assertThat(exception.required()).isEqualTo(3);
        assertThat(exception.available()).isEqualTo(0);
    }

    @Test
    void bless_appliesAcBonusToAllAllies() {
        var spell = new Spell(new Bless());
        var context = CastContext.forAllAllies(cleric, List.of(goblin), List.of(mage, cleric));

        int mageBaseAc = mage.armorClass();
        int clericBaseAc = cleric.armorClass();
        spell.cast(cleric, game, roller, context);

        assertThat(cleric.currentMana()).isEqualTo(4); // 8 - 4
        assertThat(mage.armorClass()).isEqualTo(mageBaseAc + 1);
        assertThat(cleric.armorClass()).isEqualTo(clericBaseAc + 1);
    }

    @Test
    void bless_onlyAffectsLivingHeroes() {
        var spell = new Spell(new Bless());
        mage.takeDamage(mage.maxHp()); // Defeat mage
        var context = CastContext.forAllAllies(cleric, List.of(goblin), List.of(mage, cleric));

        int mageBaseAc = mage.armorClass();
        int clericBaseAc = cleric.armorClass();
        spell.cast(cleric, game, roller, context);

        assertThat(mage.armorClass()).isEqualTo(mageBaseAc); // No bonus for defeated
        assertThat(cleric.armorClass()).isEqualTo(clericBaseAc + 1); // Bonus applied
    }

    @Test
    void cast_strategyRefusesTheContext_keepsCasterMana() {
        var spell = new Spell(new MagicMissile());
        var context = CastContext.forAllEnemies(mage, List.of(goblin), List.of(mage, cleric));
        int manaBefore = mage.currentMana();

        assertThrows(IllegalArgumentException.class, () -> spell.cast(mage, game, roller, context));

        assertThat(mage.currentMana()).isEqualTo(manaBefore);
    }

    @Test
    void heal_casterWithLowestWisdomRollsLowest_neverLowersTargetHp() {
        Hero clumsyCleric = aClericWithWisdom(LOWEST_CREATION_SCORE);
        cleric.takeDamage(WOUND);
        int hpBefore = cleric.currentHp();
        var spell = new Spell(new Heal());
        var context = CastContext.forSingleAlly(clumsyCleric, List.of(goblin), List.of(clumsyCleric, cleric), cleric);

        spell.cast(clumsyCleric, game, StubDiceRoller.rolling(D8_FACES, LOWEST_ROLL), context);

        assertThat(cleric.currentHp()).isEqualTo(hpBefore);
    }

    @Test
    void bless_castTwiceOnTheSameAllies_doesNotStackTheBonus() {
        var spell = new Spell(new Bless());
        var context = CastContext.forAllAllies(cleric, List.of(goblin), List.of(mage, cleric));
        int mageBaseAc = mage.armorClass();

        spell.cast(cleric, game, roller, context);
        cleric.restoreMana();
        spell.cast(cleric, game, roller, context);

        assertThat(mage.armorClass()).isEqualTo(mageBaseAc + BLESS_AC_BONUS);
    }

    private static Hero aClericWithWisdom(int wisdom) {
        var characteristics = java.util.Arrays.stream(Characteristics.values())
                .map(type -> new Characteristic(type, type == Characteristics.WISDOM ? wisdom : AVERAGE_SCORE))
                .toList();
        return new Hero(new HeroName("Clumsy"), Species.HUMAN, characteristics, new Cleric());
    }
}
