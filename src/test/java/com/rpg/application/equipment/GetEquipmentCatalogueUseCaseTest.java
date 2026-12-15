package com.rpg.application.equipment;

import com.rpg.application.session.ConnectedPlayerFinder;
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
import static com.rpg.domain.session.fixtures.SessionTokenFixture.VALID_TOKEN;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GetEquipmentCatalogueUseCaseTest {
    @Mock
    private SessionRepository sessions;

    @Mock
    private PlayerRepository players;

    @Mock
    private EquipmentRepository equipment;

    private GetEquipmentCatalogueUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new GetEquipmentCatalogueUseCase(new ConnectedPlayerFinder(sessions, players), equipment);
    }

    @Test
    void execute_authenticatedPlayer_returnsAllCatalogueEquipment() {
        whenPlayerIsAuthenticated();
        when(equipment.findAll()).thenReturn(StarterEquipmentCatalogue.create().findAll());

        List<EquipmentOutput> outputs = useCase.execute(new GetEquipmentCatalogueCommand(VALID_TOKEN));

        assertThat(outputs).containsExactly(
                new EquipmentOutput.WeaponOutput("longsword", "Épée longue", "WEAPON", "1d8", "STRENGTH"),
                new EquipmentOutput.WeaponOutput("axe", "Hache", "WEAPON", "1d10", "STRENGTH"),
                new EquipmentOutput.WeaponOutput("mace", "Masse", "WEAPON", "1d6", "STRENGTH"),
                new EquipmentOutput.WeaponOutput("dagger", "Dague", "WEAPON", "1d4", "DEXTERITY"),
                new EquipmentOutput.WeaponOutput("bow", "Arc", "WEAPON", "1d8", "DEXTERITY"),
                new EquipmentOutput.WeaponOutput("staff", "Bâton", "WEAPON", "1d6", "STRENGTH"),
                new EquipmentOutput.ArmorOutput("leather-armor", "Armure de cuir", "ARMOR",
                        "LIGHT", 11, "DEXTERITY"),
                new EquipmentOutput.ArmorOutput("chain-mail", "Armure de mailles", "ARMOR",
                        "HEAVY", 16, null),
                new EquipmentOutput.PotionOutput("healing-potion", "Potion de soin", "POTION", "2d4 + 2"))
                .inOrder();
    }

    @Test
    void execute_invalidToken_doesNotReadCatalogue() {
        when(sessions.findEmailByToken(SessionToken.of(VALID_TOKEN))).thenReturn(Optional.empty());

        assertThrows(InvalidSessionException.class,
                () -> useCase.execute(new GetEquipmentCatalogueCommand(VALID_TOKEN)));
        verifyNoInteractions(players, equipment);
    }

    private void whenPlayerIsAuthenticated() {
        when(sessions.findEmailByToken(SessionToken.of(VALID_TOKEN))).thenReturn(Optional.of(anEmail()));
        when(players.findByEmail(anEmail())).thenReturn(Optional.of(aPlayer()));
    }
}