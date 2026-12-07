package domain;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalInt;

public final class GameSnapshot {
    private final String currentPlayerName;
    private final List<CardType> currentPlayerHand;
    private final int deckSize;
    private final int discardPileSize;
    private final int alivePlayerCount;
    private final TurnPhase phase;
    private final List<PlayerSummary> players;
    private final int currentPlayerIndex;
    private final int remainingTurns;
    private final CardType topDiscard;
    private final WinReason winReason;
    private final OptionalInt pendingFavorTarget;
    private final List<Integer> pendingNopeRound;

    private GameSnapshot(
            String currentPlayerName,
            List<CardType> currentPlayerHand,
            int deckSize,
            int discardPileSize,
            int alivePlayerCount,
            TurnPhase phase
    ) {
        this.currentPlayerName = currentPlayerName;
        this.currentPlayerHand = List.copyOf(currentPlayerHand);
        this.deckSize = deckSize;
        this.discardPileSize = discardPileSize;
        this.alivePlayerCount = alivePlayerCount;
        this.phase = phase;
        this.players = List.of();
        this.currentPlayerIndex = 0;
        this.remainingTurns = phase == TurnPhase.GAME_OVER ? 0 : 1;
        this.topDiscard = null;
        this.winReason = null;
        this.pendingFavorTarget = OptionalInt.empty();
        this.pendingNopeRound = List.of();
    }

    private GameSnapshot(GameSnapshot base, List<PlayerSummary> players,
                         int currentPlayerIndex, int remainingTurns) {
        this(base, players, currentPlayerIndex, remainingTurns, base.topDiscard);
    }

    private GameSnapshot(GameSnapshot base, List<PlayerSummary> players,
                         int currentPlayerIndex, int remainingTurns, CardType topDiscard) {
        this(base, players, currentPlayerIndex, remainingTurns, topDiscard, base.winReason);
    }

    private GameSnapshot(GameSnapshot base, List<PlayerSummary> players,
                         int currentPlayerIndex, int remainingTurns, CardType topDiscard,
                         WinReason winReason) {
        this.currentPlayerName = base.currentPlayerName;
        this.currentPlayerHand = base.currentPlayerHand;
        this.deckSize = base.deckSize;
        this.discardPileSize = base.discardPileSize;
        this.alivePlayerCount = base.alivePlayerCount;
        this.phase = base.phase;
        this.players = List.copyOf(players);
        this.currentPlayerIndex = currentPlayerIndex;
        this.remainingTurns = remainingTurns;
        this.topDiscard = topDiscard;
        this.winReason = winReason;
        this.pendingFavorTarget = base.pendingFavorTarget;
        this.pendingNopeRound = base.pendingNopeRound;
    }

    private GameSnapshot(GameSnapshot base, OptionalInt pendingFavorTarget,
                         List<Integer> pendingNopeRound) {
        this.currentPlayerName = base.currentPlayerName;
        this.currentPlayerHand = base.currentPlayerHand;
        this.deckSize = base.deckSize;
        this.discardPileSize = base.discardPileSize;
        this.alivePlayerCount = base.alivePlayerCount;
        this.phase = base.phase;
        this.players = base.players;
        this.currentPlayerIndex = base.currentPlayerIndex;
        this.remainingTurns = base.remainingTurns;
        this.topDiscard = base.topDiscard;
        this.winReason = base.winReason;
        this.pendingFavorTarget = pendingFavorTarget;
        this.pendingNopeRound = List.copyOf(pendingNopeRound);
    }

    GameSnapshot withTurnDetails(List<PlayerSummary> players, int currentPlayerIndex,
                                 int remainingTurns) {
        return new GameSnapshot(this, players, currentPlayerIndex, remainingTurns);
    }

    GameSnapshot withTopDiscard(CardType newestDiscard) {
        return new GameSnapshot(this, players, currentPlayerIndex, remainingTurns, newestDiscard);
    }

    GameSnapshot withPendingFavorTarget(OptionalInt target) {
        return new GameSnapshot(this, Objects.requireNonNull(
                target, "Pending Favor target must not be null."), pendingNopeRound);
    }

    GameSnapshot withPendingNopeResponder(OptionalInt responder) {
        Objects.requireNonNull(responder, "Pending Nope responder must not be null.");
        return withPendingNopeRound(responder.isPresent() ? List.of(responder.getAsInt()) : List.of());
    }

    GameSnapshot withPendingNopeRound(List<Integer> round) {
        return new GameSnapshot(this, pendingFavorTarget, round);
    }

    GameSnapshot withWinReason(WinReason reason) {
        return new GameSnapshot(this, players, currentPlayerIndex, remainingTurns, topDiscard, reason);
    }

    public static GameSnapshot create(
            String currentPlayerName,
            List<CardType> currentPlayerHand,
            int deckSize,
            int discardPileSize,
            int alivePlayerCount,
            TurnPhase phase
    ) {
        String checkedName = Objects.requireNonNull(
                currentPlayerName,
                "Current player name must not be null."
        );
        List<CardType> checkedHand = Objects.requireNonNull(
                currentPlayerHand,
                "Current player hand must not be null."
        );

        for (CardType card : checkedHand) {
            if (card == null) {
                throw new NullPointerException(
                        "Current player hand must not contain null."
                );
            }
        }

        if (deckSize < 0) {
            throw new IllegalArgumentException(
                    "Deck size must not be negative."
            );
        }

        if (discardPileSize < 0) {
            throw new IllegalArgumentException(
                    "Discard pile size must not be negative."
            );
        }

        if (alivePlayerCount < 1) {
            throw new IllegalArgumentException(
                    "Alive player count must be at least 1."
            );
        }

        return new GameSnapshot(
                checkedName,
                checkedHand,
                deckSize,
                discardPileSize,
                alivePlayerCount,
                Objects.requireNonNull(
                        phase,
                        "Turn phase must not be null."
                )
        );
    }

    public String getCurrentPlayerName() {
        return currentPlayerName;
    }

    public List<CardType> getCurrentPlayerHand() {
        return currentPlayerHand;
    }

    public int getDeckSize() {
        return deckSize;
    }

    public int getDiscardPileSize() {
        return discardPileSize;
    }

    public int getAlivePlayerCount() {
        return alivePlayerCount;
    }

    public TurnPhase getPhase() {
        return phase;
    }

    public List<PlayerSummary> getPlayers() {
        return players;
    }

    public int getCurrentPlayerIndex() {
        return currentPlayerIndex;
    }

    public OptionalInt getWinnerIndex() {
        return phase == TurnPhase.GAME_OVER && !players.isEmpty()
                ? OptionalInt.of(currentPlayerIndex) : OptionalInt.empty();
    }

    public Optional<CardType> getTopDiscard() {
        return Optional.ofNullable(topDiscard);
    }

    public Optional<WinReason> getWinReason() {
        return Optional.ofNullable(winReason);
    }

    public OptionalInt getPendingFavorTargetIndex() {
        return pendingFavorTarget;
    }

    public OptionalInt getNopeResponderIndex() {
        return pendingNopeRound.isEmpty() ? OptionalInt.empty() : OptionalInt.of(pendingNopeRound.get(0));
    }

    /** The Nope holders still to answer in this round, in the order they are asked. */
    public List<Integer> getNopeRound() {
        return pendingNopeRound;
    }

    public int getRemainingTurns() {
        return remainingTurns;
    }
}
