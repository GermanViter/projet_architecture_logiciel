package com.rpg.application.hero;

import com.rpg.application.session.ConnectedPlayerFinder;
import com.rpg.domain.hero.Hero;
import com.rpg.domain.hero.HeroId;
import com.rpg.domain.hero.HeroName;
import com.rpg.domain.hero.HeroRegistry;
import com.rpg.domain.hero.characteristics.Characteristic;
import com.rpg.domain.hero.characteristics.Characteristics;
import com.rpg.domain.hero.role.Warrior;
import com.rpg.domain.player.PlayerRepository;
import com.rpg.domain.session.SessionRepository;
import com.rpg.domain.session.SessionToken;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static com.google.common.truth.Truth.assertThat;
import static com.rpg.domain.hero.fixtures.HeroFixture.AVERAGE_SCORE;
import static com.rpg.domain.hero.fixtures.HeroFixture.DISTINCT_HERO_NAMES;
import static com.rpg.domain.hero.fixtures.HeroFixture.HERO_NAME;
import static com.rpg.domain.hero.fixtures.HeroFixture.OTHER_HERO_NAME;
import static com.rpg.domain.player.fixtures.EmailFixture.anEmail;
import static com.rpg.domain.player.fixtures.PlayerFixture.aPlayer;
import static com.rpg.domain.player.fixtures.PseudonymFixture.OTHER_VALUE;
import static com.rpg.domain.player.fixtures.PseudonymFixture.VALID_VALUE;
import static com.rpg.domain.session.fixtures.SessionTokenFixture.VALID_TOKEN;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ListHeroesUseCaseTest {

    private static final String FIRST_HERO_ID = "h-1";
    private static final String SECOND_HERO_ID = "h-2";
    private static final String OTHER_HERO_ID = "h-3";
    private static final String THIRD_HERO_NAME = DISTINCT_HERO_NAMES.get(2);
    private static final int SINGLE_HERO_COUNT = 1;
    private static final int EXPECTED_HERO_COUNT = 2;
    private static final int FIRST_INDEX = 0;
    private static final int SECOND_INDEX = 1;

    @Mock
    private SessionRepository sessions;

    @Mock
    private PlayerRepository players;

    private HeroRegistry registry;
    private ListHeroesUseCase useCase;

    @BeforeEach
    void setUp() {
        registry = new HeroRegistry();
        useCase = new ListHeroesUseCase(new ConnectedPlayerFinder(sessions, players), registry);
    }

    @Test
    void execute_playerWithNoHeroes_returnsEmptyList() {
        // Given
        whenPlayerIsAuthenticated();

        // When
        List<HeroSummaryOutput> result = useCase.execute(new ListHeroesCommand(VALID_TOKEN));

        // Then
        assertThat(result).isEmpty();
    }

    @Test
    void execute_singleHero_returnsOneHeroForConnectedPlayer() {
        // Given
        whenPlayerIsAuthenticated();
        registry.addHero(hero(FIRST_HERO_ID, VALID_VALUE, HERO_NAME));

        // When
        List<HeroSummaryOutput> result = useCase.execute(new ListHeroesCommand(VALID_TOKEN));

        // Then
        assertThat(result).hasSize(SINGLE_HERO_COUNT);
        assertThat(result.get(FIRST_INDEX).id()).isEqualTo(FIRST_HERO_ID);
    }

    @Test
    void execute_multipleHeroes_returnsOnlyConnectedPlayersHeroesOldestToNewest() {
        // Given
        whenPlayerIsAuthenticated();
        registry.addHero(hero(FIRST_HERO_ID, VALID_VALUE, HERO_NAME));
        registry.addHero(hero(OTHER_HERO_ID, OTHER_VALUE, OTHER_HERO_NAME));
        registry.addHero(hero(SECOND_HERO_ID, VALID_VALUE, THIRD_HERO_NAME));

        // When
        List<HeroSummaryOutput> result = useCase.execute(new ListHeroesCommand(VALID_TOKEN));

        // Then
        assertThat(result).hasSize(EXPECTED_HERO_COUNT);
        assertThat(result.get(FIRST_INDEX).id()).isEqualTo(FIRST_HERO_ID);
        assertThat(result.get(SECOND_INDEX).id()).isEqualTo(SECOND_HERO_ID);
    }

    private void whenPlayerIsAuthenticated() {
        when(sessions.findEmailByToken(SessionToken.of(VALID_TOKEN))).thenReturn(Optional.of(anEmail()));
        when(players.findByEmail(anEmail())).thenReturn(Optional.of(aPlayer()));
    }

    private Hero hero(String id, String ownerId, String name) {
        List<Characteristic> stats = Arrays.stream(Characteristics.values())
                .map(type -> new Characteristic(type, AVERAGE_SCORE))
                .toList();
        return new Hero(HeroId.of(id), ownerId, new HeroName(name), stats, new Warrior());
    }
}