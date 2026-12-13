package com.rpg.application.hero;

import com.rpg.application.session.ConnectedPlayerFinder;
import com.rpg.domain.hero.Hero;
import com.rpg.domain.hero.HeroId;
import com.rpg.domain.hero.HeroName;
import com.rpg.domain.hero.HeroRepository;
import com.rpg.domain.hero.characteristics.Characteristic;
import com.rpg.domain.hero.characteristics.Characteristics;
import com.rpg.domain.hero.exceptions.HeroNotFoundException;
import com.rpg.domain.hero.exceptions.HeroNotOwnedByPlayerException;
import com.rpg.domain.hero.role.Warrior;
import com.rpg.domain.hero.species.Species;
import com.rpg.domain.item.EquipmentRepository;
import com.rpg.domain.player.PlayerRepository;
import com.rpg.domain.session.SessionRepository;
import com.rpg.domain.session.SessionToken;
import com.rpg.domain.session.exceptions.InvalidSessionException;
import com.rpg.infrastructure.equipment.StarterEquipmentCatalogue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static com.google.common.truth.Truth.assertThat;
import static com.rpg.domain.player.fixtures.EmailFixture.anEmail;
import static com.rpg.domain.player.fixtures.PlayerFixture.aPlayer;
import static com.rpg.domain.player.fixtures.PseudonymFixture.OTHER_VALUE;
import static com.rpg.domain.player.fixtures.PseudonymFixture.VALID_VALUE;
import static com.rpg.domain.session.fixtures.SessionTokenFixture.VALID_TOKEN;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GetHeroDetailsUseCaseTest {
    private static final String HERO_ID = "h-3";
    private static final int DAMAGE_TAKEN = 4;

    @Mock
    private SessionRepository sessions;

    @Mock
    private PlayerRepository players;

    @Mock
    private HeroRepository heroes;

    private EquipmentRepository equipment;
    private GetHeroDetailsUseCase useCase;

    @BeforeEach
    void setUp() {
        equipment = StarterEquipmentCatalogue.create();
        useCase = new GetHeroDetailsUseCase(
                new ConnectedPlayerFinder(sessions, players), heroes, equipment);
    }

    @Test
    void execute_ownedHero_returnsCompleteSheetWithCurrentHp() {
        whenPlayerIsAuthenticated();
        Hero hero = warriorOwnedBy(VALID_VALUE);
        hero.takeDamage(DAMAGE_TAKEN);
        when(heroes.findById(HeroId.of(HERO_ID))).thenReturn(Optional.of(hero));

        HeroDetailsOutput output = useCase.execute(new GetHeroDetailsCommand(VALID_TOKEN, HERO_ID));

        assertThat(output.id()).isEqualTo(HERO_ID);
        assertThat(output.playerId()).isEqualTo(VALID_VALUE);
        assertThat(output.name()).isEqualTo("Thorin");
        assertThat(output.species()).isEqualTo("DWARF");
        assertThat(output.heroClass()).isEqualTo("WARRIOR");
        assertThat(output.level()).isEqualTo(1);
        assertThat(output.experience()).isEqualTo(0);
        assertThat(output.hitPoints().current()).isEqualTo(hero.maxHp() - DAMAGE_TAKEN);
        assertThat(output.hitPoints().max()).isEqualTo(hero.maxHp());
        assertThat(output.abilities().strength().score()).isEqualTo(16);
        assertThat(output.abilities().strength().modifier()).isEqualTo(3);
        assertThat(output.inventory()).hasSize(2);
    }

    @Test
    void execute_heroOwnedByAnotherPlayer_throwsForbidden() {
        whenPlayerIsAuthenticated();
        Hero otherHero = warriorOwnedBy(OTHER_VALUE);
        when(heroes.findById(HeroId.of(HERO_ID))).thenReturn(Optional.of(otherHero));

        assertThrows(HeroNotOwnedByPlayerException.class,
                () -> useCase.execute(new GetHeroDetailsCommand(VALID_TOKEN, HERO_ID)));
    }

    @Test
    void execute_unknownHero_throwsHeroNotFound() {
        whenPlayerIsAuthenticated();
        when(heroes.findById(HeroId.of(HERO_ID))).thenReturn(Optional.empty());

        assertThrows(HeroNotFoundException.class,
                () -> useCase.execute(new GetHeroDetailsCommand(VALID_TOKEN, HERO_ID)));
    }

    @Test
    void execute_invalidToken_throwsInvalidSession() {
        when(sessions.findEmailByToken(SessionToken.of(VALID_TOKEN))).thenReturn(Optional.empty());

        assertThrows(InvalidSessionException.class,
                () -> useCase.execute(new GetHeroDetailsCommand(VALID_TOKEN, HERO_ID)));
    }

    private void whenPlayerIsAuthenticated() {
        when(sessions.findEmailByToken(SessionToken.of(VALID_TOKEN))).thenReturn(Optional.of(anEmail()));
        when(players.findByEmail(anEmail())).thenReturn(Optional.of(aPlayer()));
    }

    private Hero warriorOwnedBy(String ownerId) {
        List<Characteristic> stats = List.of(
                new Characteristic(Characteristics.STRENGTH, 16),
                new Characteristic(Characteristics.DEXTERITY, 12),
                new Characteristic(Characteristics.CONSTITUTION, 16),
                new Characteristic(Characteristics.INTELLIGENCE, 8),
                new Characteristic(Characteristics.WISDOM, 10),
                new Characteristic(Characteristics.CHARISMA, 10)
        );
        return new Hero(HeroId.of(HERO_ID), ownerId, new HeroName("Thorin"),
                Species.DWARF, stats, new Warrior());
    }
}