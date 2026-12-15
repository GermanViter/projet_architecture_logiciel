package com.rpg.domain.lobby;

import com.rpg.domain.game.Game;
import com.rpg.domain.game.Participant;
import com.rpg.domain.hero.Hero;
import com.rpg.domain.hero.HeroId;
import com.rpg.domain.hero.HeroName;
import com.rpg.domain.lobby.exceptions.GameAlreadyStartedException;
import com.rpg.domain.lobby.exceptions.HeroAlreadyTakenException;
import com.rpg.domain.lobby.exceptions.LobbyFullException;
import com.rpg.domain.lobby.exceptions.LobbyNotOpenException;
import com.rpg.domain.lobby.exceptions.NotEnoughPlayersException;
import com.rpg.domain.lobby.exceptions.NotHostException;
import com.rpg.domain.lobby.exceptions.PlayerAlreadyMemberException;
import com.rpg.domain.lobby.exceptions.PlayerNotInLobbyException;
import com.rpg.domain.lobby.exceptions.PlayersNotReadyException;
import com.rpg.domain.player.Pseudonym;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class Lobby {
    private static final int MIN_PLAYERS_TO_START = 2;
    private static final int MAX_PLAYERS = 4;

    private final LobbyId id;
    private final List<LobbyMember> members = new ArrayList<>();
    private LobbyStatus status;

    private Lobby(LobbyId id, Pseudonym host) {
        this.id = id;
        this.status = LobbyStatus.OPEN;
        this.members.add(new LobbyMember(host));
    }

    public static Lobby openedBy(Pseudonym host) {
        return new Lobby(LobbyId.generate(), host);
    }

    public LobbyId id() {
        return id;
    }

    public synchronized LobbyStatus status() {
        return status;
    }

    public synchronized Pseudonym host() {
        return currentHost().orElseThrow();
    }

    public synchronized LobbySnapshot snapshot() {
        return new LobbySnapshot(id, currentHost(), status, List.copyOf(members),
                availableSeats(), capacity(), isJoinable());
    }

    public synchronized void join(Pseudonym player) {
        ensureIsOpen();
        if (hasMember(player)) {
            throw new PlayerAlreadyMemberException();
        }
        if (availableSeats() == 0) {
            throw new LobbyFullException();
        }
        members.add(new LobbyMember(player));
    }

    public synchronized void leave(Pseudonym player) {
        ensureIsOpen();
        LobbyMember member = findMember(player)
                .orElseThrow(PlayerNotInLobbyException::new);
        members.remove(member);
        closeWhenEmpty();
    }

    public synchronized void selectHero(Pseudonym player, Hero hero) {
        ensureIsOpen();
        LobbyMember member = findMember(player)
                .orElseThrow(PlayerNotInLobbyException::new);
        ensureHeroIsNotTakenByAnotherMember(member, hero.name());
        members.set(members.indexOf(member), member.withHero(hero));
    }

    public synchronized Game startGame(Pseudonym requester) {
        ensureIsHost(requester);
        ensureGameHasNotStarted();
        ensureIsOpen();
        ensureEnoughPlayers();
        ensureEveryMemberIsReady();
        Game game = Game.startedFrom(id, participants());
        status = LobbyStatus.STARTED;
        return game;
    }

    public synchronized boolean hasMember(Pseudonym pseudonym) {
        return findMember(pseudonym).isPresent();
    }

    public synchronized boolean hasPlayerSelectedHero(Pseudonym player, HeroId heroId) {
        return members.stream().anyMatch(member -> member.hasSelected(player, heroId));
    }

    public synchronized boolean isEmpty() {
        return members.isEmpty();
    }

    public synchronized List<LobbyMember> members() {
        return List.copyOf(members);
    }

    public synchronized int availableSeats() {
        return MAX_PLAYERS - members.size();
    }

    public int capacity() {
        return MAX_PLAYERS;
    }

    public synchronized boolean isJoinable() {
        return status == LobbyStatus.OPEN && availableSeats() > 0;
    }

    private List<Participant> participants() {
        return members.stream().map(LobbyMember::asParticipant).toList();
    }

    private Optional<Pseudonym> currentHost() {
        return members.stream().findFirst().map(LobbyMember::pseudonym);
    }

    private void closeWhenEmpty() {
        if (members.isEmpty()) {
            status = LobbyStatus.CLOSED;
        }
    }

    private void ensureIsOpen() {
        if (status != LobbyStatus.OPEN) {
            throw new LobbyNotOpenException();
        }
    }

    private void ensureGameHasNotStarted() {
        if (status == LobbyStatus.STARTED) {
            throw new GameAlreadyStartedException();
        }
    }

    private void ensureIsHost(Pseudonym requester) {
        if (!isHostedBy(requester)) {
            throw new NotHostException();
        }
    }

    private boolean isHostedBy(Pseudonym requester) {
        return !members.isEmpty() && host().equals(requester);
    }

    private void ensureEnoughPlayers() {
        if (members.size() < MIN_PLAYERS_TO_START) {
            throw new NotEnoughPlayersException();
        }
    }

    private void ensureEveryMemberIsReady() {
        if (!members.stream().allMatch(LobbyMember::isReady)) {
            throw new PlayersNotReadyException();
        }
    }

    private void ensureHeroIsNotTakenByAnotherMember(LobbyMember selector, HeroName heroName) {
        boolean takenByAnotherMember = members.stream()
                .filter(member -> !member.equals(selector))
                .anyMatch(member -> member.hasSelected(heroName));
        if (takenByAnotherMember) {
            throw new HeroAlreadyTakenException();
        }
    }

    private Optional<LobbyMember> findMember(Pseudonym pseudonym) {
        return members.stream()
                .filter(m -> m.pseudonym().equals(pseudonym))
                .findFirst();
    }
}
