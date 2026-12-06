package domain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.OptionalInt;
import java.util.Random;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public final class TurnEngine implements TurnActions, CommandPlayActions, FavorActions, NopeActions {
    static final int DEFUSES_TO_WIN = 4;

    private final GameState state;
    private final DiscardPile discardPile;
    private final ExplodingKittenResolver resolver;
    private final Map<CardType, CardEffect> effects;
    private final RandomSource random;
    private PendingAction pendingAction;
    private int remainingTurns = 1;
    private boolean attackTurnsActive;
    private boolean gameOver;
    private WinReason winReason;
    private final Map<Player, Integer> defuseCounts = new HashMap<>();

    public TurnEngine(
            GameState state,
            DiscardPile discardPile,
            ExplodingKittenResolver resolver,
            Map<CardType, CardEffect> effects
    ) {
        this(state, discardPile, resolver, effects, new Random()::nextInt);
    }

    TurnEngine(
            GameState state,
            DiscardPile discardPile,
            ExplodingKittenResolver resolver,
            Map<CardType, CardEffect> effects,
            RandomSource random
    ) {
        this.state = Objects.requireNonNull(
                state,
                "Game state must not be null."
        );
        this.discardPile = Objects.requireNonNull(
                discardPile,
                "Discard pile must not be null."
        );
        this.resolver = Objects.requireNonNull(
                resolver,
                "Exploding Kitten resolver must not be null."
        );
        Map<CardType, CardEffect> checkedEffects = Objects.requireNonNull(
                effects,
                "Card effects must not be null."
        );

        for (CardType type : checkedEffects.keySet()) {
            Objects.requireNonNull(
                    type,
                    "Card effect type must not be null."
            );
        }

        for (CardEffect effect : checkedEffects.values()) {
            Objects.requireNonNull(
                    effect,
                    "Card effect must not be null."
            );
        }

        this.effects = Map.copyOf(checkedEffects);
        this.random = Objects.requireNonNull(random, "Random source must not be null.");
    }

    @Override
    public GameSnapshot getSnapshot() {
        Player currentPlayer = state.getCurrentPlayer();
        List<CardType> hand = currentPlayer.getHand().stream()
                .map(Card::getType)
                .collect(Collectors.toList());
        List<Player> players = state.getPlayers();
        List<PlayerSummary> summaries = IntStream.range(0, players.size())
                .mapToObj(index -> playerSummary(index, players.get(index)))
                .collect(Collectors.toList());
        long alivePlayers = summaries.stream()
                .filter(summary -> !summary.isEliminated())
                .count();

        return GameSnapshot.create(currentPlayer.getName(), hand, state.getDeck().size(),
                discardPile.size(), Math.toIntExact(alivePlayers), getPhase())
                .withTurnDetails(summaries, players.indexOf(currentPlayer), remainingTurns)
                .withTopDiscard(discardPile.top().map(Card::getType).orElse(null))
                .withWinReason(winReason)
                .withPendingFavorTarget(pendingFavorTarget())
                .withPendingNopeResponder(nopeResponder());
    }

    private OptionalInt nopeResponder() {
        if (pendingAction instanceof NopeWindow) {
            return OptionalInt.of(((NopeWindow) pendingAction).getResponder());
        }
        return OptionalInt.empty();
    }

    private OptionalInt pendingFavorTarget() {
        if (pendingAction instanceof FavorFlow) {
            return OptionalInt.of(((FavorFlow) pendingAction).getTargetIndex());
        }
        return OptionalInt.empty();
    }

    private static PlayerSummary playerSummary(int seat, Player player) {
        return PlayerSummary.create(seat, player.getName(), player.getHand().size(),
                player.isEliminated());
    }

    @Override
    public TurnPhase getPhase() {
        if (gameOver) {
            return TurnPhase.GAME_OVER;
        }
        return pendingAction == null
                ? TurnPhase.ACTIONS_ALLOWED
                : pendingAction.getPhase();
    }

    @Override
    public DefuseResult resolveDefuse(int position) {
        if (getPhase() != TurnPhase.AWAITING_DEFUSE_POSITION) {
            return DefuseResult.NOT_AWAITING_DEFUSE;
        }
        Card kitten = ((PendingDefuse) pendingAction).getKitten();
        DefuseResult result = resolver.defuse(
                state.getCurrentPlayer(), kitten, state.getDeck(), position);
        if (result == DefuseResult.DEFUSED) {
            pendingAction = null;
            if (defuseCounts.merge(state.getCurrentPlayer(), 1, Integer::sum) >= DEFUSES_TO_WIN) {
                gameOver = true;
                winReason = WinReason.DEFUSE_MASTER;
                remainingTurns = 0;
            } else {
                finishOneTurn();
            }
        }
        return result;
    }

    @Override
    public DrawResult draw() {
        if (gameOver) {
            return DrawResult.gameOver();
        }
        if (pendingAction != null) {
            return getPhase() == TurnPhase.AWAITING_DEFUSE_POSITION
                    ? DrawResult.rejectedPendingDefuse()
                    : DrawResult.rejectedPendingAction();
        }
        Deck deck = state.getDeck();
        if (deck.size() == 0) {
            return DrawResult.emptyDeck();
        }
        Card topCard = deck.peekTop(1).get(0);
        if (topCard.getType() == CardType.EXPLODING_KITTEN) {
            return drawKitten(deck, topCard);
        }

        Card drawnCard = deck.drawCard();
        state.getCurrentPlayer().addCard(drawnCard);
        finishOneTurn();
        return DrawResult.normal(drawnCard.getType());
    }

    private DrawResult drawKitten(Deck deck, Card kitten) {
        ExplosionOutcome outcome = resolver.begin(state.getCurrentPlayer(), kitten);
        Card drawnKitten = deck.drawCard();
        if (outcome == ExplosionOutcome.DEFUSE_POSITION_REQUIRED) {
            pendingAction = new PendingDefuse(drawnKitten);
            return DrawResult.defuseRequired();
        }
        advanceAfterElimination();
        return DrawResult.playerEliminated();
    }

    @Override
    public PlayResult playCard(int handIndex) {
        if (gameOver) {
            return PlayResult.rejected(PlayFailure.GAME_OVER);
        }
        if (handIndex < 0) {
            PlayFailure failure = pendingAction != null
                    ? pendingFailure()
                    : PlayFailure.INVALID_HAND_INDEX;
            return PlayResult.rejected(failure);
        }
        return playCard(PlayCommand.single(handIndex));
    }

    private PlayResult playRegisteredEffect(Player currentPlayer, int handIndex) {
        Card selectedCard = currentPlayer.getHand().get(handIndex);
        CardEffect effect = effects.get(selectedCard.getType());
        if (effect == null) {
            return PlayResult.rejected(PlayFailure.CARD_NOT_PLAYABLE);
        }
        Deck deck = state.getDeck();
        if (!effect.canPlay(currentPlayer, deck)) {
            return PlayResult.rejected(PlayFailure.PRECONDITION_NOT_MET);
        }
        discardPile.discard(currentPlayer.removeCardAt(handIndex));
        return unlessNoped(() -> runEffect(currentPlayer, effect));
    }

    // Runs the action at once unless another player holds a Nope, then waits for their answers.
    private PlayResult unlessNoped(Supplier<PlayResult> action) {
        List<Integer> responders = nopeResponders(state.getPlayers().indexOf(state.getCurrentPlayer()));
        if (responders.isEmpty()) {
            return action.get();
        }
        pendingAction = new NopeWindow(action, responders);
        return PlayResult.awaitingNope();
    }

    private List<Integer> nopeResponders(int actor) {
        List<Player> players = state.getPlayers();
        return IntStream.range(1, players.size())
                .map(offset -> (actor + offset) % players.size())
                .filter(seat -> holdsNope(players.get(seat)))
                .boxed()
                .collect(Collectors.toList());
    }

    private static boolean holdsNope(Player player) {
        return !player.isEliminated()
                && player.getHand().stream().anyMatch(card -> card.getType() == CardType.NOPE);
    }

    private PlayResult runEffect(Player currentPlayer, CardEffect effect) {
        EffectOutcome outcome = effect.play(currentPlayer, state.getDeck());
        if (outcome.getTurnDirective()
                == TurnDirective.ATTACK_NEXT_PLAYER) {
            attackNextPlayer();
            return PlayResult.turnEnded();
        }
        if (outcome.endsTurn()) {
            finishOneTurn();
            return PlayResult.turnEnded();
        }
        return PlayResult.continueTurn(outcome.getRevealedCards());
    }

    @Override
    public PlayResult playCard(PlayCommand command) {
        Objects.requireNonNull(command, "Play command must not be null.");
        if (gameOver) {
            return PlayResult.rejected(PlayFailure.GAME_OVER);
        }
        if (pendingAction != null) {
            return PlayResult.rejected(pendingFailure());
        }
        if (command.getSecondHandIndex().isEmpty()) {
            return playSingleCommand(command);
        }
        if (command.getThirdHandIndex().isPresent()) {
            return playThreeOfAKind(command);
        }
        return playCatPair(command);
    }

    private PlayResult playThreeOfAKind(PlayCommand command) {
        Player player = state.getCurrentPlayer();
        List<Integer> picked = List.of(command.getFirstHandIndex(),
                command.getSecondHandIndex().getAsInt(), command.getThirdHandIndex().getAsInt());
        for (int index : picked) {
            if (index >= player.getHand().size()) {
                return PlayResult.rejected(PlayFailure.INVALID_HAND_INDEX);
            }
        }
        if (new HashSet<>(picked).size() != picked.size()) {
            return PlayResult.rejected(PlayFailure.INVALID_SELECTION);
        }
        CardType title = player.getHand().get(picked.get(0)).getType();
        for (int index : picked) {
            if (player.getHand().get(index).getType() != title) {
                return PlayResult.rejected(PlayFailure.INVALID_SELECTION);
            }
        }
        int seat = command.getTargetPlayerIndex().getAsInt();
        PlayFailure failure = targetFailure(player, seat);
        if (failure != PlayFailure.NONE) {
            return PlayResult.rejected(failure);
        }
        discardPile.discardAll(removeCards(player, picked));
        CardType requested = command.getRequestedCard().orElseThrow();
        return unlessNoped(() -> takeNamedCard(player, state.getPlayers().get(seat), requested));
    }

    private static PlayResult takeNamedCard(Player player, Player target, CardType requested) {
        List<Card> targetHand = target.getHand();
        for (int index = 0; index < targetHand.size(); index++) {
            if (targetHand.get(index).getType() == requested) {
                player.addCard(target.removeCardAt(index));
                return PlayResult.continueTurn(List.of(requested));
            }
        }
        return PlayResult.continueTurn(List.of());
    }

    // Removes the cards at the given hand indices and returns them in hand order.
    private static List<Card> removeCards(Player player, List<Integer> indices) {
        List<Integer> descending = new ArrayList<>(indices);
        descending.sort(Collections.reverseOrder());
        List<Card> removed = new ArrayList<>();
        for (int index : descending) {
            removed.add(0, player.removeCardAt(index));
        }
        return removed;
    }

    private PlayFailure pendingFailure() {
        return getPhase() == TurnPhase.AWAITING_DEFUSE_POSITION
                ? PlayFailure.DEFUSE_RESOLUTION_REQUIRED
                : PlayFailure.ACTION_PENDING;
    }

    private PlayResult playSingleCommand(PlayCommand command) {
        int handIndex = command.getFirstHandIndex();
        Player player = state.getCurrentPlayer();
        List<Card> hand = player.getHand();
        if (handIndex >= hand.size()) {
            return PlayResult.rejected(PlayFailure.INVALID_HAND_INDEX);
        }
        if (hand.get(handIndex).getType() == CardType.FAVOR) {
            OptionalInt target = command.getTargetPlayerIndex();
            if (target.isEmpty()) {
                return PlayResult.rejected(PlayFailure.INVALID_SELECTION);
            }
            return playFavor(player, handIndex, target.getAsInt());
        }
        if (hand.get(handIndex).getType().isCatCard()
                || command.getTargetPlayerIndex().isPresent()) {
            return PlayResult.rejected(PlayFailure.INVALID_SELECTION);
        }
        return playRegisteredEffect(player, handIndex);
    }

    private PlayResult playFavor(Player player, int handIndex, int seat) {
        PlayFailure failure = targetFailure(player, seat);
        if (failure != PlayFailure.NONE) {
            return PlayResult.rejected(failure);
        }
        discardPile.discard(player.removeCardAt(handIndex));
        return unlessNoped(() -> startFavor(player, seat));
    }

    private PlayResult startFavor(Player player, int seat) {
        Player target = state.getPlayers().get(seat);
        if (target.getHand().isEmpty()) {
            return PlayResult.continueTurn(List.of());
        }
        pendingAction = new FavorFlow(player, target, seat);
        return PlayResult.awaitingFavorGift();
    }

    // Returns NONE when the seat holds another player who is still in the game and has cards.
    private PlayFailure targetFailure(Player player, int seat) {
        List<Player> players = state.getPlayers();
        if (seat >= players.size()) {
            return PlayFailure.INVALID_TARGET;
        }
        Player target = players.get(seat);
        if (target == player || target.isEliminated()) {
            return PlayFailure.INVALID_TARGET;
        }
        if (target.getHand().isEmpty()) {
            return PlayFailure.TARGET_HAND_EMPTY;
        }
        return PlayFailure.NONE;
    }

    private PlayResult playCatPair(PlayCommand command) {
        Player player = state.getCurrentPlayer();
        int first = command.getFirstHandIndex();
        int second = command.getSecondHandIndex().getAsInt();
        List<Card> hand = player.getHand();
        if (first >= hand.size() || second >= hand.size()) {
            return PlayResult.rejected(PlayFailure.INVALID_HAND_INDEX);
        }
        Card firstCard = hand.get(first);
        Card secondCard = hand.get(second);
        if (first == second || !isMatchingCatPair(firstCard, secondCard)) {
            return PlayResult.rejected(PlayFailure.INVALID_SELECTION);
        }
        return transferCatPair(player, command.getTargetPlayerIndex().getAsInt(),
                first, second);
    }

    private static boolean isMatchingCatPair(Card first, Card second) {
        return first.getType().isCatCard() && first.getType() == second.getType();
    }

    private PlayResult transferCatPair(Player player, int seat, int first, int second) {
        PlayFailure failure = targetFailure(player, seat);
        if (failure != PlayFailure.NONE) {
            return PlayResult.rejected(failure);
        }
        Card higher = player.removeCardAt(Math.max(first, second));
        Card lower = player.removeCardAt(Math.min(first, second));
        discardPile.discardAll(List.of(lower, higher));
        return unlessNoped(() -> stealRandomCard(player, state.getPlayers().get(seat)));
    }

    private PlayResult stealRandomCard(Player player, Player target) {
        if (target.getHand().isEmpty()) {
            return PlayResult.continueTurn(List.of());
        }
        player.addCard(target.removeCardAt(random.nextInt(target.getHand().size())));
        return PlayResult.continueTurn(List.of());
    }

    @Override
    public List<CardType> getFavorChoices(int respondingPlayerIndex) {
        if (getPhase() != TurnPhase.AWAITING_FAVOR_GIFT) {
            return List.of();
        }
        return ((FavorFlow) pendingAction).getChoices(respondingPlayerIndex);
    }

    @Override
    public PlayResult submitFavorGift(int respondingPlayerIndex, int giftHandIndex) {
        if (gameOver) {
            return PlayResult.rejected(PlayFailure.GAME_OVER);
        }
        if (getPhase() != TurnPhase.AWAITING_FAVOR_GIFT) {
            return PlayResult.rejected(PlayFailure.NO_PENDING_ACTION);
        }
        PlayResult result = ((FavorFlow) pendingAction)
                .submitGift(respondingPlayerIndex, giftHandIndex);
        if (result.getStatus() == PlayStatus.CONTINUE_TURN) {
            pendingAction = null;
        }
        return result;
    }

    @Override
    public boolean canPlayNope(int respondingPlayerIndex) {
        return getPhase() == TurnPhase.AWAITING_NOPE
                && ((NopeWindow) pendingAction).getResponder() == respondingPlayerIndex;
    }

    @Override
    public PlayResult respondToNope(int respondingPlayerIndex, boolean playNope) {
        if (getPhase() != TurnPhase.AWAITING_NOPE) {
            return PlayResult.rejected(PlayFailure.NO_PENDING_ACTION);
        }
        NopeWindow window = (NopeWindow) pendingAction;
        if (respondingPlayerIndex != window.getResponder()) {
            return PlayResult.rejected(PlayFailure.INVALID_RESPONDER);
        }
        if (playNope) {
            Player responder = state.getPlayers().get(respondingPlayerIndex);
            discardPile.discard(responder.removeCardAt(indexOfNope(responder)));
            window.addNope(nopeResponders(respondingPlayerIndex));
        } else {
            window.pass();
        }
        if (window.isOpen()) {
            return PlayResult.awaitingNope();
        }
        pendingAction = null;
        return window.resolve();
    }

    private static int indexOfNope(Player player) {
        List<Card> hand = player.getHand();
        int index = 0;
        while (hand.get(index).getType() != CardType.NOPE) {
            index++;
        }
        return index;
    }

    private void finishOneTurn() {
        remainingTurns--;
        if (remainingTurns == 0) {
            state.advanceCurrentPlayer();
            remainingTurns = 1;
            attackTurnsActive = false;
        }
    }

    private void attackNextPlayer() {
        int turnsForNextPlayer = attackTurnsActive
                ? remainingTurns + 2
                : 2;
        state.advanceCurrentPlayer();
        remainingTurns = turnsForNextPlayer;
        attackTurnsActive = true;
    }

    private void advanceAfterElimination() {
        attackTurnsActive = false;
        gameOver = state.advanceCurrentPlayer() == AdvanceResult.ONE_PLAYER_REMAINS;
        if (gameOver) {
            winReason = WinReason.LAST_SURVIVOR;
        }
        remainingTurns = gameOver ? 0 : 1;
    }
}
