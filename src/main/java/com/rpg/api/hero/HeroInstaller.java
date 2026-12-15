package com.rpg.api.hero;

import com.rpg.api.equipment.EquipmentNotFoundExceptionMapper;
import com.rpg.application.hero.AddItemToInventoryUseCase;
import com.rpg.application.hero.CreateHeroUseCase;
import com.rpg.application.hero.GetHeroDetailsUseCase;
import com.rpg.application.hero.ListHeroesUseCase;
import com.rpg.application.hero.UseItemUseCase;
import com.rpg.application.session.ConnectedPlayerFinder;
import com.rpg.domain.dice.DiceRoller;
import com.rpg.domain.game.GameRepository;
import com.rpg.domain.hero.HeroFactory;
import com.rpg.domain.hero.HeroRepository;
import com.rpg.domain.item.EquipmentRepository;
import com.rpg.domain.lobby.LobbyRepository;
import com.rpg.domain.player.PlayerRepository;
import com.rpg.domain.session.SessionRepository;
import org.glassfish.hk2.utilities.binding.AbstractBinder;
import org.glassfish.jersey.server.ResourceConfig;

public final class HeroInstaller {
    private final HeroRepository heroRepository;        // For creating player heroes
    private final HeroRepository heroCatalogue;         // For listing/getting starter heroes
    private final EquipmentRepository equipment;
    private final PlayerRepository players;
    private final SessionRepository sessions;
    private final LobbyRepository lobbies;
    private final GameRepository games;
    private final DiceRoller diceRoller;

    // Full constructor for complete feature set
    public HeroInstaller(HeroRepository heroCatalogue, HeroRepository heroRepository,
                         EquipmentRepository equipment, PlayerRepository players,
                         SessionRepository sessions, LobbyRepository lobbies,
                         GameRepository games, DiceRoller diceRoller) {
        this.heroCatalogue = heroCatalogue;
        this.heroRepository = heroRepository;
        this.equipment = equipment;
        this.players = players;
        this.sessions = sessions;
        this.lobbies = lobbies;
        this.games = games;
        this.diceRoller = diceRoller;
    }

    // Constructor without dice roller (uses default)
    public HeroInstaller(HeroRepository heroCatalogue, HeroRepository heroRepository,
                         EquipmentRepository equipment, PlayerRepository players,
                         SessionRepository sessions, LobbyRepository lobbies,
                         GameRepository games) {
        this(heroCatalogue, heroRepository, equipment, players, sessions, lobbies, games,
                new com.rpg.domain.dice.RandomDiceRoller());
    }

    // Constructor for create hero only (no catalogue features)
    public HeroInstaller(HeroRepository heroRepository) {
        this.heroCatalogue = null;
        this.heroRepository = heroRepository;
        this.equipment = null;
        this.players = null;
        this.sessions = null;
        this.lobbies = null;
        this.games = null;
        this.diceRoller = null;
    }

    public void install(ResourceConfig config) {
        CreateHeroUseCase createHeroUseCase = new CreateHeroUseCase(heroRepository, heroCatalogueOrRegistry(), new HeroFactory());

        config.register(new AbstractBinder() {
            @Override
            protected void configure() {
                bind(createHeroUseCase).to(CreateHeroUseCase.class);
            }
        });

        config.register(new DuplicateHeroNameExceptionMapper());
        config.register(new CharacterNameNotValidExceptionMapper());
        config.register(new InvalidCharacteristicExceptionMapper());
        config.register(new IncompleteCharacteristicsExceptionMapper());
        config.register(new InvalidHeroParameterExceptionMapper());

        // Only register catalogue features (list/get heroes) if heroCatalogue is available
        if (heroCatalogue != null) {
            config.register(HeroResource.class);

            // If full dependencies available, register advanced features
            if (equipment != null && players != null && sessions != null && lobbies != null && games != null && diceRoller != null) {
                ConnectedPlayerFinder connectedPlayers = new ConnectedPlayerFinder(sessions, players);
                ListHeroesUseCase listHeroes = new ListHeroesUseCase(connectedPlayers, heroCatalogue);
                GetHeroDetailsUseCase getHeroDetails = new GetHeroDetailsUseCase(connectedPlayers, heroCatalogue, equipment);
                AddItemToInventoryUseCase addItemToInventory = new AddItemToInventoryUseCase(
                        connectedPlayers, heroCatalogue, equipment, lobbies, games);
                UseItemUseCase useItem = new UseItemUseCase(
                        connectedPlayers, heroCatalogue, equipment, lobbies, games, diceRoller);

                config.register(new AbstractBinder() {
                    @Override
                    protected void configure() {
                        bind(connectedPlayers).to(ConnectedPlayerFinder.class);
                        bind(listHeroes).to(ListHeroesUseCase.class);
                        bind(getHeroDetails).to(GetHeroDetailsUseCase.class);
                        bind(addItemToInventory).to(AddItemToInventoryUseCase.class);
                        bind(useItem).to(UseItemUseCase.class);
                    }
                });
                config.register(HeroInventoryResource.class);
                config.register(UseItemResource.class);
                config.register(new HeroNotFoundExceptionMapper());
                config.register(new InventoryFullExceptionMapper());
                config.register(new EquipmentNotFoundExceptionMapper());
                config.register(new ValidationExceptionMapper());
                config.register(new HeroNotOwnedByPlayerExceptionMapper());
                config.register(new HeroOutOfCombatExceptionMapper());
                config.register(new ItemNotUsableExceptionMapper());
                config.register(new ItemNotInInventoryExceptionMapper());
            }
        }
    }

    private HeroRepository heroCatalogueOrRegistry() {
        return heroCatalogue != null ? heroCatalogue : heroRepository;
    }
}
