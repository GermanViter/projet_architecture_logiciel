package com.rpg.application.hero;

import com.rpg.application.session.ConnectedPlayerFinder;
import com.rpg.domain.hero.Hero;
import com.rpg.domain.hero.HeroRepository;
import com.rpg.domain.hero.exceptions.HeroNotFoundException;
import com.rpg.domain.hero.exceptions.HeroNotOwnedByPlayerException;
import com.rpg.domain.hero.fixtures.HeroFixture;
import com.rpg.domain.item.EquipmentRepository;
import com.rpg.domain.player.Player;
import com.rpg.domain.player.PlayerRepository;
import com.rpg.domain.player.fixtures.PlayerFixture;
import com.rpg.domain.session.SessionRepository;
import com.rpg.domain.session.SessionToken;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.when;

class GetHeroDetailsUseCaseTest {
    private final SessionRepository sessions = mock(SessionRepository.class);
    private final PlayerRepository players = mock(PlayerRepository.class);
    private final HeroRepository heroes = mock(HeroRepository.class);
    private final EquipmentRepository equipment = mock(EquipmentRepository.class);
    private final GetHeroDetailsUseCase useCase = new GetHeroDetailsUseCase(
            new ConnectedPlayerFinder(sessions, players), heroes, equipment);

    private final SessionToken sessionToken = SessionToken.of("valid-session-token");
    private final Player requester = PlayerFixture.aPlayer();

    @BeforeEach
    void setUp() {
        reset(sessions, players, heroes, equipment);
        when(sessions.findEmailByToken(sessionToken)).thenReturn(Optional.of(requester.email()));
        when(players.findByEmail(requester.email())).thenReturn(Optional.of(requester));
    }

    @Test
    void execute_oddScoreJustBelowEvenThreshold_computesLowerModifier() {
        // Given
        Hero hero = HeroFixture.heroWith(
                HeroFixture.OWNED_HERO_ID_RAW,
                requester.pseudonym().getValue(),
                HeroFixture.OWNED_HERO_NAME_RAW,
                HeroFixture.ODD_SCORE_BELOW_BOUNDARY,
                HeroFixture.EVEN_SCORE_AT_BOUNDARY
        );
        when(heroes.findById(HeroFixture.ownedHeroId())).thenReturn(Optional.of(hero));
        GetHeroDetailsCommand command = new GetHeroDetailsCommand(sessionToken.getValue(), HeroFixture.OWNED_HERO_ID_RAW);

        // When
        HeroDetailsOutput output = useCase.execute(command);

        // Then
        assertThat(output).isNotNull();
        assertThat(output.abilities().strength().score()).isEqualTo(HeroFixture.ODD_SCORE_BELOW_BOUNDARY);
        assertThat(output.abilities().strength().modifier()).isEqualTo(2);
    }

    @Test
    void execute_evenScoreAtThreshold_computesNextModifier() {
        // Given
        Hero hero = HeroFixture.heroWith(
                HeroFixture.OWNED_HERO_ID_RAW,
                requester.pseudonym().getValue(),
                HeroFixture.OWNED_HERO_NAME_RAW,
                HeroFixture.ODD_SCORE_BELOW_BOUNDARY,
                HeroFixture.EVEN_SCORE_AT_BOUNDARY
        );
        when(heroes.findById(HeroFixture.ownedHeroId())).thenReturn(Optional.of(hero));
        GetHeroDetailsCommand command = new GetHeroDetailsCommand(sessionToken.getValue(), HeroFixture.OWNED_HERO_ID_RAW);

        // When
        HeroDetailsOutput output = useCase.execute(command);

        // Then
        assertThat(output).isNotNull();
        assertThat(output.abilities().constitution().score()).isEqualTo(HeroFixture.EVEN_SCORE_AT_BOUNDARY);
        assertThat(output.abilities().constitution().modifier()).isEqualTo(3);
    }

    @Test
    void execute_mismatchedOwner_throwsHeroNotOwnedByPlayerException() {
        // Given
        Hero hero = HeroFixture.anOtherPlayerHero();
        when(heroes.findById(HeroFixture.otherHeroId())).thenReturn(Optional.of(hero));
        GetHeroDetailsCommand command = new GetHeroDetailsCommand(sessionToken.getValue(), HeroFixture.OTHER_HERO_ID_RAW);

        // When / Then
        assertThrows(HeroNotOwnedByPlayerException.class, () -> useCase.execute(command));
    }

    @Test
    void execute_missingHero_throwsHeroNotFoundException() {
        // Given
        when(heroes.findById(HeroFixture.unknownHeroId())).thenReturn(Optional.empty());
        GetHeroDetailsCommand command = new GetHeroDetailsCommand(sessionToken.getValue(), HeroFixture.UNKNOWN_HERO_ID_RAW);

        // When / Then
        assertThrows(HeroNotFoundException.class, () -> useCase.execute(command));
    }
}