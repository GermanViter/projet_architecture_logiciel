package com.rpg.api.hero;

import com.rpg.api.equipment.EquipmentNotFoundExceptionMapper;
import com.rpg.application.hero.AddItemToInventoryUseCase;
import com.rpg.application.hero.GetHeroDetailsUseCase;
import com.rpg.application.hero.ListHeroesUseCase;
import com.rpg.application.hero.UseItemUseCase;
import com.rpg.application.session.ConnectedPlayerFinder;
import com.rpg.domain.dice.DiceRoller;
import com.rpg.domain.game.GameRepository;
import com.rpg.domain.hero.HeroRepository;
import com.rpg.domain.item.EquipmentRepository;
import com.rpg.domain.lobby.LobbyRepository;
import com.rpg.domain.player.PlayerRepository;
import com.rpg.domain.session.SessionRepository;
import org.glassfish.hk2.utilities.binding.AbstractBinder;
import org.glassfish.jersey.server.ResourceConfig;

public final class HeroInstaller {
    private final HeroRepository heroes;
    private final EquipmentRepository equipment;
    private final PlayerRepository players;
    private final SessionRepository sessions;
    private final LobbyRepository lobbies;
    private final GameRepository games;
    private final DiceRoller diceRoller;

    public HeroInstaller(HeroRepository heroes, EquipmentRepository equipment,
                         PlayerRepository players, SessionRepository sessions,
                         LobbyRepository lobbies, GameRepository games,
                         DiceRoller diceRoller) {
        this.heroes = heroes;
        this.equipment = equipment;
        this.players = players;
        this.sessions = sessions;
        this.lobbies = lobbies;
        this.games = games;
        this.diceRoller = diceRoller;
    }

    public HeroInstaller(HeroRepository heroes, EquipmentRepository equipment,
                         PlayerRepository players, SessionRepository sessions,
                         LobbyRepository lobbies, GameRepository games) {
        this(heroes, equipment, players, sessions, lobbies, games, new com.rpg.domain.dice.RandomDiceRoller());
    }

    public void install(ResourceConfig config) {
        ConnectedPlayerFinder connectedPlayers = new ConnectedPlayerFinder(sessions, players);
        ListHeroesUseCase listHeroes = new ListHeroesUseCase(connectedPlayers, heroes);
        GetHeroDetailsUseCase getHeroDetails = new GetHeroDetailsUseCase(connectedPlayers, heroes, equipment);
        AddItemToInventoryUseCase addItemToInventory = new AddItemToInventoryUseCase(
                connectedPlayers, heroes, equipment, lobbies, games);
        UseItemUseCase useItem = new UseItemUseCase(
                connectedPlayers, heroes, equipment, lobbies, games, diceRoller);

        config.register(new AbstractBinder() {
            @Override
            protected void configure() {
                bind(listHeroes).to(ListHeroesUseCase.class);
                bind(getHeroDetails).to(GetHeroDetailsUseCase.class);
                bind(addItemToInventory).to(AddItemToInventoryUseCase.class);
                bind(useItem).to(UseItemUseCase.class);
            }
        });
        config.register(HeroResource.class);
        config.register(HeroInventoryResource.class);
        config.register(UseItemResource.class);
        config.register(new HeroNotFoundExceptionMapper());
        config.register(new CharacterNameNotValidExceptionMapper());
        config.register(new InventoryFullExceptionMapper());
        config.register(new EquipmentNotFoundExceptionMapper());
        config.register(new ValidationExceptionMapper());
        config.register(new HeroNotOwnedByPlayerExceptionMapper());
        config.register(new HeroOutOfCombatExceptionMapper());
        config.register(new ItemNotUsableExceptionMapper());
        config.register(new ItemNotInInventoryExceptionMapper());
    }
}