package com.rpg.application.equipment;

import com.rpg.application.session.ConnectedPlayerFinder;
import com.rpg.domain.item.Equipment;
import com.rpg.domain.item.EquipmentId;
import com.rpg.domain.item.EquipmentRepository;
import com.rpg.domain.item.exceptions.EquipmentNotFoundException;
import com.rpg.domain.player.PlayerRepository;
import com.rpg.domain.session.SessionRepository;
import com.rpg.domain.session.SessionToken;
import com.rpg.domain.session.exceptions.InvalidSessionException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static com.google.common.truth.Truth.assertThat;
import static com.rpg.domain.player.fixtures.EmailFixture.anEmail;
import static com.rpg.domain.player.fixtures.PlayerFixture.aPlayer;
import static com.rpg.domain.session.fixtures.SessionTokenFixture.VALID_TOKEN;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GetEquipmentDetailsUseCaseTest {
    private static final String EQUIPMENT_ID = "chain-mail";

    @Mock
    private SessionRepository sessions;

    @Mock
    private PlayerRepository players;

    @Mock
    private EquipmentRepository equipment;

    private GetEquipmentDetailsUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new GetEquipmentDetailsUseCase(new ConnectedPlayerFinder(sessions, players), equipment);
    }

    @Test
    void execute_knownEquipment_returnsItsDetails() {
        whenPlayerIsAuthenticated();
        Equipment chainMail = StarterEquipmentCatalogueTestSupport.chainMail();
        when(equipment.findById(new EquipmentId(EQUIPMENT_ID))).thenReturn(Optional.of(chainMail));

        EquipmentOutput output = useCase.execute(new GetEquipmentDetailsCommand(VALID_TOKEN, EQUIPMENT_ID));

        assertThat(output).isEqualTo(new EquipmentOutput.ArmorOutput(
                EQUIPMENT_ID, "Armure de mailles", "ARMOR", "HEAVY", 16, null));
    }

    @Test
    void execute_unknownEquipment_isNotFound() {
        whenPlayerIsAuthenticated();
        when(equipment.findById(new EquipmentId(EQUIPMENT_ID))).thenReturn(Optional.empty());

        assertThrows(EquipmentNotFoundException.class,
                () -> useCase.execute(new GetEquipmentDetailsCommand(VALID_TOKEN, EQUIPMENT_ID)));
    }

    @Test
    void execute_invalidToken_isNotAuthenticated() {
        when(sessions.findEmailByToken(SessionToken.of(VALID_TOKEN))).thenReturn(Optional.empty());

        assertThrows(InvalidSessionException.class,
                () -> useCase.execute(new GetEquipmentDetailsCommand(VALID_TOKEN, EQUIPMENT_ID)));
        verifyNoInteractions(players, equipment);
    }

    private void whenPlayerIsAuthenticated() {
        when(sessions.findEmailByToken(SessionToken.of(VALID_TOKEN))).thenReturn(Optional.of(anEmail()));
        when(players.findByEmail(anEmail())).thenReturn(Optional.of(aPlayer()));
    }
}