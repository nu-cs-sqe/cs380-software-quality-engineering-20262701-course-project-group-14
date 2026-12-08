package controller;

import domain.CardType;
import domain.CommandPlayActions;
import domain.DefuseResult;
import domain.DrawResult;
import domain.DrawStatus;
import domain.FavorActions;
import domain.GameSnapshot;
import domain.NopeActions;
import domain.PlayCommand;
import domain.PlayFailure;
import domain.PlayResult;
import domain.PlayStatus;
import domain.PlayerSummary;
import domain.TurnActions;
import domain.TurnPhase;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public final class GamePlayController {
    private final TurnActions actions;
    private final GamePlayViewPort view;
    private Runnable onReturnToSetup = () -> { };

    public GamePlayController(
            TurnActions actions,
            GamePlayViewPort view
    ) {
        this.actions = Objects.requireNonNull(
                actions,
                "Turn actions must not be null."
        );
        this.view = Objects.requireNonNull(
                view,
                "Game play view must not be null."
        );
    }

    public void initialize() {
        view.setOnDraw(this::handleDraw);
        view.setOnPlayCard(this::handlePlayCard);
        view.setOnChooseDefusePosition(this::handleChooseDefusePosition);
        if (view instanceof GameOverViewPort) {
            ((GameOverViewPort) view).setOnReturnToSetup(this::handleReturnToSetup);
        }
        view.render(actions.getSnapshot());
    }

    public void setOnReturnToSetup(Runnable action) {
        onReturnToSetup = Objects.requireNonNull(action, "Return-to-setup action must not be null.");
    }

    public void handleReturnToSetup() {
        if (actions.getSnapshot().getPhase() == TurnPhase.GAME_OVER) {
            onReturnToSetup.run();
        }
    }

    public void handleDraw() {
        int previousSeat = actions.getSnapshot().getCurrentPlayerIndex();
        DrawResult result = actions.draw();
        view.showMessage(drawMessageKey(result));
        GameSnapshot snapshot = actions.getSnapshot();
        view.render(snapshot);
        showHandoffIfTurnPassed(previousSeat, snapshot);
        if (result.getStatus() == DrawStatus.DEFUSE_POSITION_REQUIRED) {
            requestDefusePosition(snapshot);
        }
        if (supportsFavor() && snapshot.getPhase() == TurnPhase.AWAITING_FAVOR_GIFT) {
            requestFavorGift(snapshot);
        }
    }

    public void handleChooseDefusePosition() {
        requestDefusePosition(actions.getSnapshot());
    }

    public void handlePlayCard(int handIndex) {
        if (resumeFavorGift() || requestThreeOfAKind(handIndex) || requestFavor(handIndex)
                || requestCatPair(handIndex)) {
            return;
        }

        GameSnapshot before = actions.getSnapshot();
        PlayResult result = settleNope(actions.playCard(handIndex));

        if (isCardAt(before, handIndex, CardType.SNIFF_TEST)
                && !result.getRevealedCards().isEmpty()) {
            presentSniffResult(result);
            return;
        }

        if (isCardAt(before, handIndex, CardType.CAT_TAX)) {
            presentCatTaxResult(result);
            return;
        }

        if (isCardAt(before, handIndex, CardType.NOPE)
                && result.getFailure() == PlayFailure.CARD_NOT_PLAYABLE) {
            view.showMessage("nope.not-now");
            view.render(actions.getSnapshot());
            return;
        }

        if ((isCardAt(before, handIndex, CardType.SEE_THE_FUTURE)
                || isCardAt(before, handIndex, CardType.TIME_REVERSAL))
                && result.getStatus() == PlayStatus.CONTINUE_TURN
                && result.getRevealedCards().isEmpty()) {
            view.showMessage("draw.empty-deck");
        }

        if (isCardAt(before, handIndex, CardType.SHUFFLE)
                && result.getStatus() == PlayStatus.CONTINUE_TURN) {
            view.showFutureCards(List.of());
            view.showMessage("shuffle.success");
        }

        presentPlayResult(before.getCurrentPlayerIndex(), result);
    }

    // Asks each Nope holder the engine names until the window closes, then returns the final result.
    private PlayResult settleNope(PlayResult result) {
        if (result.getStatus() != PlayStatus.AWAITING_NOPE) {
            return result;
        }
        PlayResult current = result;
        GameSnapshot opened = actions.getSnapshot();
        PlayerSummary cardPlayer = opened.getPlayers().get(opened.getCurrentPlayerIndex());
        CardType card = opened.getTopDiscard().orElseThrow();
        while (current.getStatus() == PlayStatus.AWAITING_NOPE) {
            GameSnapshot snapshot = actions.getSnapshot();
            List<Integer> round = snapshot.getNopeRound();
            int nopeSeat = chooseNopePlayer(snapshot, round, cardPlayer, card);
            current = passUntil(current, nopeSeat);
            if (nopeSeat >= 0) {
                current = ((NopeActions) actions).respondToNope(nopeSeat, true);
                cardPlayer = snapshot.getPlayers().get(nopeSeat);
                card = CardType.NOPE;
            }
        }
        if (current.getStatus() == PlayStatus.CANCELLED_BY_NOPE) {
            view.showMessage("nope.cancelled");
        }
        return current;
    }

    // Returns the seat that plays a Nope, or -1 when nobody in the round does.
    private int chooseNopePlayer(GameSnapshot snapshot, List<Integer> round,
                                 PlayerSummary cardPlayer, CardType card) {
        if (!(view instanceof NopeViewPort)) {
            return -1;
        }
        List<PlayerSummary> holders = round.stream()
                .map(seat -> snapshot.getPlayers().get(seat))
                .collect(Collectors.toUnmodifiableList());
        OptionalInt chosen = ((NopeViewPort) view).requestNope(holders, cardPlayer, card);
        return chosen.isPresent() && round.contains(chosen.getAsInt()) ? chosen.getAsInt() : -1;
    }

    // Passes for each responder ahead of the given seat; with -1 it passes for everyone left.
    private PlayResult passUntil(PlayResult result, int seat) {
        PlayResult current = result;
        while (current.getStatus() == PlayStatus.AWAITING_NOPE
                && actions.getSnapshot().getNopeResponderIndex().getAsInt() != seat) {
            current = ((NopeActions) actions).respondToNope(
                    actions.getSnapshot().getNopeResponderIndex().getAsInt(), false);
        }
        return current;
    }

    private void presentSniffResult(PlayResult result) {
        if (result.getRevealedCards().contains(CardType.EXPLODING_KITTEN)) {
            view.showMessage("sniff.kitten-moved");
        } else {
            showRevealedCards(result);
            view.showMessage("sniff.safe");
        }
        view.render(actions.getSnapshot());
    }

    // After a Nope chain the payer may have spent a card, so a played Cat Tax can collect nothing;
    // the engine reports the collected card.
    private void presentCatTaxResult(PlayResult result) {
        if (result.getStatus() == PlayStatus.CONTINUE_TURN) {
            view.showMessage(result.getRevealedCards().isEmpty() ? "cattax.no-payer" : "cattax.collected");
        } else if (result.getFailure() == PlayFailure.PRECONDITION_NOT_MET) {
            view.showMessage("cattax.no-payer");
        } else {
            showPlayFailure(result.getFailure());
        }
        view.render(actions.getSnapshot());
    }

    private static boolean isCardAt(GameSnapshot snapshot, int handIndex, CardType type) {
        List<CardType> hand = snapshot.getCurrentPlayerHand();
        return handIndex >= 0 && handIndex < hand.size()
                && hand.get(handIndex) == type;
    }

    private void presentPlayResult(int previousSeat, PlayResult result) {
        showRevealedCards(result);
        showPlayFailure(result.getFailure());
        GameSnapshot snapshot = actions.getSnapshot();
        view.render(snapshot);
        showHandoffIfTurnPassed(previousSeat, snapshot);
    }

    private boolean resumeFavorGift() {
        if (!supportsFavor()) {
            return false;
        }
        GameSnapshot snapshot = actions.getSnapshot();
        if (snapshot.getPhase() != TurnPhase.AWAITING_FAVOR_GIFT) {
            return false;
        }
        requestFavorGift(snapshot);
        return true;
    }

    private boolean supportsFavor() {
        return view instanceof FavorViewPort
                && actions instanceof CommandPlayActions
                && actions instanceof FavorActions;
    }

    private boolean requestFavor(int handIndex) {
        if (!supportsFavor()) {
            return false;
        }
        GameSnapshot snapshot = actions.getSnapshot();
        List<CardType> hand = snapshot.getCurrentPlayerHand();
        if (snapshot.getPhase() != TurnPhase.ACTIONS_ALLOWED
                || handIndex < 0 || handIndex >= hand.size()
                || hand.get(handIndex) != CardType.FAVOR) {
            return false;
        }
        List<PlayerSummary> targets = eligibleTargets(snapshot);
        if (targets.isEmpty()) {
            showPlayFailure(PlayFailure.TARGET_HAND_EMPTY);
            return true;
        }
        OptionalInt target = ((FavorViewPort) view).requestTargetPlayer(targets);
        if (target.isPresent() && includesSeat(targets, target.getAsInt())) {
            playFavor(snapshot, handIndex, target.getAsInt());
        }
        return true;
    }

    private void playFavor(GameSnapshot before, int handIndex, int seat) {
        CommandPlayActions commandActions = (CommandPlayActions) actions;
        PlayResult result = settleNope(commandActions.playCard(PlayCommand.targeted(handIndex, seat)));
        if (result.getStatus() == PlayStatus.CONTINUE_TURN) {
            view.showMessage("favor.no-cards");
        }
        if (result.getStatus() != PlayStatus.AWAITING_FAVOR_GIFT) {
            presentPlayResult(before.getCurrentPlayerIndex(), result);
            return;
        }
        GameSnapshot waiting = actions.getSnapshot();
        view.render(waiting);
        requestFavorGift(waiting);
    }

    private void requestFavorGift(GameSnapshot snapshot) {
        PlayerSummary giver = snapshot.getPlayers().get(
                snapshot.getPendingFavorTargetIndex().orElseThrow());
        handOffTo(giver.getName(), () -> askForGift(giver));
    }

    private void handOffTo(String playerName, Runnable onReady) {
        if (view instanceof HandoffViewPort) {
            ((HandoffViewPort) view).showHandoff(playerName, onReady);
        } else {
            onReady.run();
        }
    }

    private void askForGift(PlayerSummary giver) {
        FavorActions favorActions = (FavorActions) actions;
        int seat = giver.getPlayerIndex();
        OptionalInt gift = ((FavorViewPort) view).requestFavorGift(
                giver, favorActions.getFavorChoices(seat));
        if (gift.isEmpty()) {
            return;
        }
        PlayResult result = favorActions.submitFavorGift(seat, gift.getAsInt());
        showPlayFailure(result.getFailure());
        boolean given = result.getStatus() == PlayStatus.CONTINUE_TURN;
        if (given) {
            view.showMessage("favor.gift-given");
        }
        GameSnapshot after = actions.getSnapshot();
        view.render(after);
        if (given) {
            handOffTo(after.getCurrentPlayerName(), () -> { });
        }
    }

    private boolean requestThreeOfAKind(int handIndex) {
        if (!(view instanceof ThreeOfAKindViewPort) || !(actions instanceof CommandPlayActions)) {
            return false;
        }
        GameSnapshot snapshot = actions.getSnapshot();
        List<CardType> hand = snapshot.getCurrentPlayerHand();
        if (snapshot.getPhase() != TurnPhase.ACTIONS_ALLOWED
                || handIndex < 0 || handIndex >= hand.size()) {
            return false;
        }
        List<Integer> matches = matchingCards(hand, handIndex);
        if (matches.size() < 2) {
            return false;
        }
        ThreeOfAKindViewPort comboView = (ThreeOfAKindViewPort) view;
        Optional<List<Integer>> picked = comboView.requestMatchingCards(handIndex, matches);
        if (picked.isEmpty() || !matches.containsAll(picked.get())
                || new HashSet<>(picked.get()).size() != picked.get().size()) {
            return true;
        }
        boolean catCard = hand.get(handIndex).isCatCard();
        if (picked.get().isEmpty() && !catCard) {
            return false;
        }
        if (picked.get().isEmpty() || picked.get().size() == 1 && !catCard
                || picked.get().size() > 2) {
            showPlayFailure(PlayFailure.INVALID_SELECTION);
            return true;
        }
        if (picked.get().size() == 1) {
            chooseCatPairTarget(snapshot, handIndex, picked.get().get(0), comboView::requestTargetPlayer);
            return true;
        }
        playThreeOfAKind(snapshot, handIndex, picked.get());
        return true;
    }

    private void playThreeOfAKind(GameSnapshot snapshot, int handIndex, List<Integer> picked) {
        ThreeOfAKindViewPort comboView = (ThreeOfAKindViewPort) view;
        List<PlayerSummary> targets = eligibleTargets(snapshot);
        if (targets.isEmpty()) {
            showPlayFailure(PlayFailure.TARGET_HAND_EMPTY);
            return;
        }
        OptionalInt target = comboView.requestTargetPlayer(targets);
        if (target.isEmpty() || !includesSeat(targets, target.getAsInt())) {
            return;
        }
        int seat = target.getAsInt();
        Optional<CardType> name = comboView.requestCardName(
                snapshot.getPlayers().get(seat), nameableCards());
        if (name.isEmpty()) {
            return;
        }
        CommandPlayActions commandActions = (CommandPlayActions) actions;
        PlayResult result = settleNope(commandActions.playCard(
                PlayCommand.triple(handIndex, picked.get(0), picked.get(1), seat, name.get())));
        if (result.getStatus() == PlayStatus.CONTINUE_TURN) {
            view.showMessage(result.getRevealedCards().isEmpty() ? "triple.missed" : "triple.received");
        } else {
            showPlayFailure(result.getFailure());
        }
        view.render(actions.getSnapshot());
    }

    /** Every card a player can name for three of a kind; nobody holds an Exploding Kitten. */
    private static List<CardType> nameableCards() {
        return Arrays.stream(CardType.values())
                .filter(type -> type != CardType.EXPLODING_KITTEN)
                .collect(Collectors.toUnmodifiableList());
    }

    private boolean requestCatPair(int handIndex) {
        if (!(view instanceof CatPairViewPort) || !(actions instanceof CommandPlayActions)) {
            return false;
        }
        GameSnapshot snapshot = actions.getSnapshot();
        List<CardType> hand = snapshot.getCurrentPlayerHand();
        if (snapshot.getPhase() != TurnPhase.ACTIONS_ALLOWED
                || handIndex < 0 || handIndex >= hand.size()
                || !hand.get(handIndex).isCatCard()) {
            return false;
        }
        List<Integer> matchingIndices = matchingCards(hand, handIndex);
        if (matchingIndices.isEmpty()) {
            return false;
        }
        CatPairViewPort choiceView = (CatPairViewPort) view;
        choiceView.requestSecondCard(handIndex, matchingIndices, secondIndex -> {
            if (matchingIndices.contains(secondIndex)) {
                chooseCatPairTarget(snapshot, handIndex, secondIndex, choiceView::requestTargetPlayer);
            }
        });
        return true;
    }

    private void chooseCatPairTarget(GameSnapshot snapshot, int firstIndex, int secondIndex,
                                     Function<List<PlayerSummary>, OptionalInt> chooseTarget) {
        List<PlayerSummary> targets = eligibleTargets(snapshot);
        if (targets.isEmpty()) {
            showPlayFailure(PlayFailure.TARGET_HAND_EMPTY);
            return;
        }
        OptionalInt target = chooseTarget.apply(targets);
        if (target.isEmpty() || !includesSeat(targets, target.getAsInt())) {
            return;
        }
        CommandPlayActions commandActions = (CommandPlayActions) actions;
        PlayCommand command = PlayCommand.pair(firstIndex, secondIndex, target.getAsInt());
        presentPlayResult(snapshot.getCurrentPlayerIndex(), settleNope(commandActions.playCard(command)));
    }

    private static boolean includesSeat(List<PlayerSummary> targets, int seat) {
        return targets.stream().anyMatch(player -> player.getPlayerIndex() == seat);
    }

    private static List<PlayerSummary> eligibleTargets(GameSnapshot snapshot) {
        return snapshot.getPlayers().stream()
                .filter(player -> player.getPlayerIndex() != snapshot.getCurrentPlayerIndex())
                .filter(player -> !player.isEliminated() && player.getHandSize() > 0)
                .collect(Collectors.toUnmodifiableList());
    }

    private static List<Integer> matchingCards(List<CardType> hand, int selectedIndex) {
        CardType selected = hand.get(selectedIndex);
        return IntStream.range(0, hand.size())
                .filter(index -> index != selectedIndex && hand.get(index) == selected)
                .boxed().collect(Collectors.toUnmodifiableList());
    }

    private void showHandoffIfTurnPassed(int previousSeat, GameSnapshot snapshot) {
        if (view instanceof HandoffViewPort && snapshot.getPhase() != TurnPhase.GAME_OVER
                && snapshot.getCurrentPlayerIndex() != previousSeat) {
            ((HandoffViewPort) view).showHandoff(snapshot.getCurrentPlayerName(), () -> { });
        }
    }

    private void showRevealedCards(PlayResult result) {
        if (!result.getRevealedCards().isEmpty()) {
            view.showFutureCards(result.getRevealedCards());
        }
    }

    private void showPlayFailure(PlayFailure failure) {
        String messageKey = playFailureMessageKey(failure);
        if (messageKey != null) {
            view.showMessage(messageKey);
        }
    }

    private void requestDefusePosition(GameSnapshot snapshot) {
        int previousSeat = snapshot.getCurrentPlayerIndex();
        OptionalInt position = view.requestDefusePosition(
                0,
                snapshot.getDeckSize()
        );
        if (position.isEmpty()) {
            return;
        }
        DefuseResult result = actions.resolveDefuse(position.getAsInt());
        view.showMessage(defuseMessageKey(result));
        GameSnapshot after = actions.getSnapshot();
        view.render(after);
        showHandoffIfTurnPassed(previousSeat, after);
    }

    private String drawMessageKey(DrawResult result) {
        switch (result.getStatus()) {
            case GAME_OVER:
                return "game.over";
            case EMPTY_DECK:
                return "draw.empty-deck";
            case REJECTED_PENDING_DEFUSE:
                return "draw.pending-defuse";
            case REJECTED_PENDING_ACTION:
                return "draw.pending-action";
            case PLAYER_ELIMINATED:
                return "draw.player-eliminated";
            case DEFUSE_POSITION_REQUIRED:
                return "draw.defuse-position-required";
            case NORMAL_CARD_DRAWN:
                return "draw.normal-card";
            default:
                throw new IllegalStateException("Unknown draw status.");
        }
    }

    private String playFailureMessageKey(PlayFailure failure) {
        switch (failure) {
            case GAME_OVER:
                return "game.over";
            case INVALID_HAND_INDEX:
                return "play.invalid-hand-index";
            case CARD_NOT_PLAYABLE:
            case INVALID_SELECTION:
            case INVALID_TARGET:
            case TARGET_HAND_EMPTY:
            case NO_PENDING_ACTION:
            case INVALID_RESPONDER:
                return "play.card-not-playable";
            case PRECONDITION_NOT_MET:
                return "play.precondition-not-met";
            case DEFUSE_RESOLUTION_REQUIRED:
                return "play.defuse-required";
            case ACTION_PENDING:
                return "play.action-pending";
            case NONE:
                return null;
            default:
                throw new IllegalStateException("Unknown play failure.");
        }
    }

    private String defuseMessageKey(DefuseResult result) {
        switch (result) {
            case DEFUSED:
                return "defuse.success";
            case INVALID_POSITION:
                return "defuse.invalid-position";
            case NOT_AWAITING_DEFUSE:
                return "defuse.not-awaiting";
            case DEFUSE_NOT_FOUND:
                return "defuse.not-found";
            default:
                throw new IllegalStateException("Unknown defuse result.");
        }
    }
}
