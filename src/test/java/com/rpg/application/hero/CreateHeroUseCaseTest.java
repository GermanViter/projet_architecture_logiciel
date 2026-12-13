package com.rpg.application.hero;

import com.rpg.domain.hero.HeroFactory;
import com.rpg.domain.hero.HeroName;
import com.rpg.domain.hero.HeroRepository;
import com.rpg.domain.hero.characteristics.Characteristics;
import com.rpg.domain.hero.exceptions.DuplicateHeroNameException;
import com.rpg.domain.hero.exceptions.IncompleteCharacteristicsException;
import com.rpg.domain.hero.exceptions.InvalidCharacteristicException;
import com.rpg.domain.hero.species.Species;
import com.rpg.domain.hero.role.CharacterRole;
import com.rpg.domain.hero.role.Warrior;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static com.google.common.truth.Truth.assertThat;
import static com.rpg.domain.hero.fixtures.AbilityScoresFixture.AVERAGE_SCORE;
import static com.rpg.domain.hero.fixtures.AbilityScoresFixture.MAXIMUM_SCORE;
import static com.rpg.domain.hero.fixtures.AbilityScoresFixture.MINIMUM_SCORE;
import static com.rpg.domain.hero.fixtures.HeroFixture.aHero;
import static com.rpg.domain.hero.fixtures.HeroFixture.defaultStats;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CreateHeroUseCaseTest {

    @Mock
    private HeroRepository heroRepository;

    @Mock
    private HeroFactory heroFactory;

    @InjectMocks
    private CreateHeroUseCase useCase;

    @org.junit.jupiter.api.BeforeEach
    void setUp() {
        lenient().when(heroFactory.create(any(), any(), any(), any())).thenAnswer(invocation -> {
            HeroName name = invocation.getArgument(0);
            return new com.rpg.domain.hero.Hero(
                    name,
                    invocation.getArgument(1),
                    invocation.getArgument(3),
                    invocation.getArgument(2)
            );
        });
    }

    @Test
    void execute_validCommand_returnsHeroOutput() {
        CreateHeroCommand command = aCreateHeroCommand().build();

        CreateHeroOutput output = useCase.execute(command);

        assertThat(output.name().getName()).isEqualTo(command.name());
        assertThat(output.species()).isEqualTo(command.species());
        assertThat(output.role()).isEqualTo(command.role());
        assertThat(output.level()).isEqualTo(1);
        assertThat(output.experience()).isEqualTo(0);
        assertThat(output.playerId()).isEqualTo(command.playerId());
    }

    @Test
    void execute_validCommand_savesHeroInRepository() {
        useCase.execute(aCreateHeroCommand().build());

        verify(heroRepository).addHero(any());
    }

    @Test
    void execute_invalidNameEmpty_isRefusedAndNothingIsSaved() {
        CreateHeroCommand command = aCreateHeroCommand().withInvalidName().build();

        assertThrows(com.rpg.domain.hero.exceptions.CharacterNameNotValidException.class,
                () -> useCase.execute(command));

        verifyNoInteractions(heroRepository);
    }

    @Test
    void execute_invalidNameTooShort_isRefusedAndNothingIsSaved() {
        CreateHeroCommand command = aCreateHeroCommand().withNameTooShort().build();

        assertThrows(com.rpg.domain.hero.exceptions.CharacterNameNotValidException.class,
                () -> useCase.execute(command));

        verifyNoInteractions(heroRepository);
    }

    @Test
    void execute_invalidNameTooLong_isRefusedAndNothingIsSaved() {
        CreateHeroCommand command = aCreateHeroCommand().withNameTooLong().build();

        assertThrows(com.rpg.domain.hero.exceptions.CharacterNameNotValidException.class,
                () -> useCase.execute(command));

        verifyNoInteractions(heroRepository);
    }

    @Test
    void execute_invalidNameContainingDigits_isRefusedAndNothingIsSaved() {
        CreateHeroCommand command = aCreateHeroCommand().withNameContainingDigits().build();

        assertThrows(com.rpg.domain.hero.exceptions.CharacterNameNotValidException.class,
                () -> useCase.execute(command));

        verifyNoInteractions(heroRepository);
    }

    @Test
    void execute_duplicateName_isRefused() {
        CreateHeroCommand command = aCreateHeroCommand().build();
        doThrow(new DuplicateHeroNameException(new com.rpg.domain.hero.HeroName(command.name())))
                .when(heroRepository).addHero(any());

        assertThrows(DuplicateHeroNameException.class,
                () -> useCase.execute(command));
    }

    @Test
    void execute_abilityScoreBelowMinimum_isRefusedAndNothingIsSaved() {
        CreateHeroCommand command = aCreateHeroCommand()
                .withInvalidAbilityScores(Characteristics.STRENGTH, MINIMUM_SCORE - 1)
                .build();

        assertThrows(InvalidCharacteristicException.class,
                () -> useCase.execute(command));

        verifyNoInteractions(heroRepository);
    }

    @Test
    void execute_abilityScoreAtMinimum_isAccepted() {
        CreateHeroCommand command = aCreateHeroCommand()
                .withInvalidAbilityScores(Characteristics.STRENGTH, MINIMUM_SCORE)
                .build();

        CreateHeroOutput output = useCase.execute(command);

        assertThat(output.name().getName()).isEqualTo(command.name());
        verify(heroRepository).addHero(any());
    }

    @Test
    void execute_abilityScoreAtMaximum_isAccepted() {
        CreateHeroCommand command = aCreateHeroCommand()
                .withInvalidAbilityScores(Characteristics.STRENGTH, MAXIMUM_SCORE)
                .build();

        CreateHeroOutput output = useCase.execute(command);

        assertThat(output.name().getName()).isEqualTo(command.name());
        verify(heroRepository).addHero(any());
    }

    @Test
    void execute_abilityScoreAboveMaximum_isRefusedAndNothingIsSaved() {
        CreateHeroCommand command = aCreateHeroCommand()
                .withInvalidAbilityScores(Characteristics.STRENGTH, MAXIMUM_SCORE + 1)
                .build();

        assertThrows(InvalidCharacteristicException.class,
                () -> useCase.execute(command));

        verifyNoInteractions(heroRepository);
    }

    @Test
    void execute_incompleteAbilityScores_isRefusedAndNothingIsSaved() {
        CreateHeroCommand command = aCreateHeroCommand().withIncompleteAbilityScores().build();

        assertThrows(IncompleteCharacteristicsException.class,
                () -> useCase.execute(command));

        verifyNoInteractions(heroRepository);
    }

    @Test
    void execute_caseInsensitiveDuplicateName_isRefused() {
        CreateHeroCommand command = aCreateHeroCommand().build();
        com.rpg.domain.hero.Hero existingHero = new com.rpg.domain.hero.Hero(
                new com.rpg.domain.hero.HeroName("ALDRIC"),
                Species.HUMAN,
                defaultStats(AVERAGE_SCORE, AVERAGE_SCORE, AVERAGE_SCORE),
                new Warrior()
        );
        when(heroRepository.findByName(any())).thenReturn(java.util.Optional.of(existingHero));

        assertThrows(DuplicateHeroNameException.class,
                () -> useCase.execute(command));
    }

    private static CreateHeroCommandBuilder aCreateHeroCommand() {
        return CreateHeroCommandBuilder.aCreateHeroCommand();
    }
}