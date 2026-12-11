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
import static com.rpg.domain.player.fixtures.EmailFixture.anEmail;
import static com.rpg.domain.player.fixtures.PlayerFixture.aPlayer;
import static com.rpg.domain.player.fixtures.PseudonymFixture.OTHER_VALUE;
import static com.rpg.domain.player.fixtures.PseudonymFixture.VALID_VALUE;
import static com.rpg.domain.session.fixtures.SessionTokenFixture.VALID_TOKEN;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ListHeroesUseCaseTest {
    private static final int DEFAULT_SCORE = 10;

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
        whenPlayerIsAuthenticated();

        List<HeroSummaryOutput> result = useCase.execute(new ListHeroesCommand(VALID_TOKEN));

        assertThat(result).isEmpty();
    }

    @Test
    void execute_multipleHeroes_returnsOnlyConnectedPlayersHeroesOldestToNewest() {
        whenPlayerIsAuthenticated();

        registry.addHero(hero("h-1", VALID_VALUE, "Aldric"));
        registry.addHero(hero("h-3", OTHER_VALUE, "Elowen"));
        registry.addHero(hero("h-2", VALID_VALUE, "Brunhild"));

        List<HeroSummaryOutput> result = useCase.execute(new ListHeroesCommand(VALID_TOKEN));

        assertThat(result).hasSize(2);
        assertThat(result.get(0).id()).isEqualTo("h-1");
        assertThat(result.get(1).id()).isEqualTo("h-2");
    }

    private void whenPlayerIsAuthenticated() {
        when(sessions.findEmailByToken(SessionToken.of(VALID_TOKEN))).thenReturn(Optional.of(anEmail()));
        when(players.findByEmail(anEmail())).thenReturn(Optional.of(aPlayer()));
    }

    private Hero hero(String id, String ownerId, String name) {
        List<Characteristic> stats = Arrays.stream(Characteristics.values())
                .map(type -> new Characteristic(type, DEFAULT_SCORE))
                .toList();
        return new Hero(HeroId.of(id), ownerId, new HeroName(name), stats, new Warrior());
    }
}