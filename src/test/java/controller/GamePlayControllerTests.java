package controller;

import domain.Card;
import domain.CardType;
import domain.CommandPlayActions;
import domain.Deck;
import domain.DefuseResult;
import domain.DrawResult;
import domain.GameSnapshot;
import domain.GameState;
import domain.PlayCommand;
import domain.PlayFailure;
import domain.PlayResult;
import domain.Player;
import domain.PlayerSummary;
import domain.TurnActions;
import domain.TurnEngineFactory;
import domain.TurnPhase;
import java.util.ArrayList;
import java.util.List;
import java.util.OptionalInt;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import java.util.function.IntConsumer;

public class GamePlayControllerTests {

    @Test
    public void Constructor_WithNullActions_ThrowsNullPointerException() {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> new GamePlayController(null, new RecordingView())
        );

        assertEquals(
                "Turn actions must not be null.",
                exception.getMessage()
        );
    }

    @Test
    public void Constructor_WithNullView_ThrowsNullPointerException() {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> new GamePlayController(new StubActions(), null)
        );

        assertEquals(
                "Game play view must not be null.",
                exception.getMessage()
        );
    }

    @Test
    public void Initialize_RendersCurrentSnapshotOnce() {
        GameSnapshot snapshot = createSnapshot(10);
        StubActions actions = new StubActions(snapshot);
        RecordingView view = new RecordingView();
        GamePlayController controller = new GamePlayController(actions, view);

        controller.initialize();

        assertEquals(1, actions.snapshotCalls);
        assertEquals(1, view.renderCalls);
        assertSame(snapshot, view.renderedSnapshot);
    }

    @Test
    public void HandleDraw_NormalCard_ShowsMessageAndRenders() {
        GameSnapshot snapshot = createSnapshot(9);
        StubActions actions = new StubActions(
                snapshot,
                DrawResult.normal(CardType.ATTACK)
        );
        RecordingView view = new RecordingView();
        GamePlayController controller = new GamePlayController(actions, view);

        controller.handleDraw();

        assertEquals(1, actions.drawCalls);
        assertEquals("draw.normal-card", view.messageKey);
        assertEquals(1, view.renderCalls);
        assertSame(snapshot, view.renderedSnapshot);
    }

    @Test
    public void HandleDraw_EmptyDeck_ShowsEmptyDeckMessageAndRenders() {
        GameSnapshot snapshot = createSnapshot(0);
        StubActions actions = new StubActions(
                snapshot,
                DrawResult.emptyDeck()
        );
        RecordingView view = new RecordingView();
        GamePlayController controller = new GamePlayController(actions, view);

        controller.handleDraw();

        assertEquals(1, actions.drawCalls);
        assertEquals("draw.empty-deck", view.messageKey);
        assertEquals(1, view.renderCalls);
        assertSame(snapshot, view.renderedSnapshot);
    }

    @Test
    public void HandleDraw_PendingDefuse_ShowsRejectionAndRenders() {
        GameSnapshot snapshot = createSnapshot(5);
        StubActions actions = new StubActions(
                snapshot,
                DrawResult.rejectedPendingDefuse()
        );
        RecordingView view = new RecordingView();
        GamePlayController controller = new GamePlayController(actions, view);

        controller.handleDraw();

        assertEquals(1, actions.drawCalls);
        assertEquals("draw.pending-defuse", view.messageKey);
        assertEquals(1, view.renderCalls);
        assertSame(snapshot, view.renderedSnapshot);
    }

    @Test
    public void HandleDraw_PlayerEliminated_ShowsMessageAndRenders() {
        GameSnapshot snapshot = createSnapshot(4);
        StubActions actions = new StubActions(
                snapshot,
                DrawResult.playerEliminated()
        );
        RecordingView view = new RecordingView();
        GamePlayController controller = new GamePlayController(actions, view);

        controller.handleDraw();

        assertEquals(1, actions.drawCalls);
        assertEquals("draw.player-eliminated", view.messageKey);
        assertEquals(1, view.renderCalls);
        assertSame(snapshot, view.renderedSnapshot);
    }

    @Test
    public void HandleDraw_DefuseRequestCancelled_DoesNotResolve() {
        GameSnapshot snapshot = createSnapshot(6);
        StubActions actions = new StubActions(
                snapshot,
                DrawResult.defuseRequired()
        );
        RecordingView view = new RecordingView();
        GamePlayController controller = new GamePlayController(actions, view);

        controller.handleDraw();

        assertEquals("draw.defuse-position-required", view.messageKey);
        assertEquals(1, view.renderCalls);
        assertEquals(1, view.positionRequestCalls);
        assertEquals(0, view.requestedMinimum);
        assertEquals(6, view.requestedMaximum);
        assertEquals(0, actions.resolveDefuseCalls);
    }

    @Test
    public void HandleDraw_DefusePositionSupplied_DelegatesPosition() {
        GameSnapshot snapshot = createSnapshot(6);
        StubActions actions = new StubActions(
                snapshot,
                DrawResult.defuseRequired()
        );
        RecordingView view = new RecordingView();
        view.positionResponse = OptionalInt.of(3);
        GamePlayController controller = new GamePlayController(actions, view);

        controller.handleDraw();

        assertEquals(1, actions.resolveDefuseCalls);
        assertEquals(3, actions.resolvedPosition);
    }

    @Test
    public void HandlePlay_ContinueWithoutReveal_DelegatesAndRenders() {
        GameSnapshot snapshot = createSnapshot(8);
        StubActions actions = new StubActions(snapshot);
        actions.playResult = PlayResult.continueTurn(List.of());
        RecordingView view = new RecordingView();
        GamePlayController controller = new GamePlayController(actions, view);

        controller.handlePlayCard(2);

        assertEquals(1, actions.playCardCalls);
        assertEquals(2, actions.playedHandIndex);
        assertEquals(0, view.futureCardsCalls);
        assertEquals(1, view.renderCalls);
        assertSame(snapshot, view.renderedSnapshot);
    }

    @Test
    public void HandlePlay_ContinueWithReveal_ShowsCardsInOrder() {
        GameSnapshot snapshot = createSnapshot(8);
        List<CardType> revealed = List.of(
                CardType.SKIP,
                CardType.ATTACK
        );
        StubActions actions = new StubActions(snapshot);
        actions.playResult = PlayResult.continueTurn(revealed);
        RecordingView view = new RecordingView();
        GamePlayController controller = new GamePlayController(actions, view);

        controller.handlePlayCard(0);

        assertEquals(1, view.futureCardsCalls);
        assertEquals(revealed, view.futureCards);
        assertEquals(1, view.renderCalls);
    }

    @Test
    public void HandlePlay_SeeTheFutureWithEmptyDeck_ShowsEmptyDeckMessage() {
        GameSnapshot snapshot = GameSnapshot.create(
                "Player 1",
                List.of(CardType.SEE_THE_FUTURE),
                0,
                0,
                2,
                TurnPhase.ACTIONS_ALLOWED
        );
        StubActions actions = new StubActions(snapshot);
        actions.playResult = PlayResult.continueTurn(List.of());
        RecordingView view = new RecordingView();
        GamePlayController controller = new GamePlayController(actions, view);

        controller.handlePlayCard(0);

        assertEquals("draw.empty-deck", view.messageKey);
        assertEquals(0, view.futureCardsCalls);
        assertEquals(1, view.renderCalls);
    }

    @Test
    public void HandlePlay_TimeReversalWithEmptyDeck_ShowsEmptyDeckMessage() {
        GameSnapshot snapshot = GameSnapshot.create(
                "Player 1",
                List.of(CardType.TIME_REVERSAL),
                0,
                0,
                2,
                TurnPhase.ACTIONS_ALLOWED
        );
        StubActions actions = new StubActions(snapshot);
        actions.playResult = PlayResult.continueTurn(List.of());
        RecordingView view = new RecordingView();
        GamePlayController controller = new GamePlayController(actions, view);

        controller.handlePlayCard(0);

        assertEquals("draw.empty-deck", view.messageKey);
        assertEquals(0, view.futureCardsCalls);
        assertEquals(1, view.renderCalls);
    }

    @Test
    public void HandlePlay_ShuffleAfterSeeTheFuture_ClearsPreviousPreview() {
        Player first = new Player("Player 1");
        Player second = new Player("Player 2");
        first.addCard(new Card(CardType.SEE_THE_FUTURE));
        first.addCard(new Card(CardType.SHUFFLE));

        Deck deck = new Deck();
        for (CardType type : CardType.values()) {
            deck.removeCards(type, deck.countOf(type));
        }
        deck.addCards(List.of(
                new Card(CardType.ATTACK),
                new Card(CardType.SKIP),
                new Card(CardType.FAVOR)
        ));

        GameState state = new GameState(List.of(first, second), deck);
        RecordingView view = new RecordingView();
        GamePlayController controller = new GamePlayController(
                TurnEngineFactory.create(state),
                view
        );

        controller.handlePlayCard(0);

        assertEquals(
                List.of(CardType.ATTACK, CardType.SKIP, CardType.FAVOR),
                view.futureCards
        );

        controller.handlePlayCard(0);

        assertEquals(2, view.futureCardsCalls);
        assertEquals(List.of(), view.futureCards);
        assertSame(first, state.getCurrentPlayer());
        assertEquals("shuffle.success", view.messageKey);
    }

    @Test
    public void HandlePlay_RejectedShuffle_DoesNotClearPreviousPreview() {
        GameSnapshot snapshot = handSnapshot(CardType.SHUFFLE);
        StubActions actions = new StubActions(snapshot);
        actions.playResult = PlayResult.rejected(PlayFailure.CARD_NOT_PLAYABLE);
        RecordingView view = new RecordingView();
        view.futureCards = List.of(CardType.ATTACK, CardType.SKIP);
        GamePlayController controller = new GamePlayController(actions, view);

        controller.handlePlayCard(0);

        assertEquals(0, view.futureCardsCalls);
        assertEquals(List.of(CardType.ATTACK, CardType.SKIP), view.futureCards);
        assertEquals("play.card-not-playable", view.messageKey);
        assertEquals(1, view.renderCalls);
    }

    @Test
    public void HandlePlay_ShuffleCancelledByNope_DoesNotClearPreviousPreview() {
        GameSnapshot snapshot = handSnapshot(CardType.SHUFFLE);
        StubActions actions = new StubActions(snapshot);
        actions.playResult = PlayResult.cancelledByNope();
        RecordingView view = new RecordingView();
        view.futureCards = List.of(CardType.ATTACK, CardType.SKIP);
        GamePlayController controller = new GamePlayController(actions, view);

        controller.handlePlayCard(0);

        assertEquals(0, view.futureCardsCalls);
        assertEquals(List.of(CardType.ATTACK, CardType.SKIP), view.futureCards);
        assertEquals(1, view.renderCalls);
    }

    @Test
    public void HandlePlay_TurnEnded_RendersWithoutFailureMessage() {
        GameSnapshot snapshot = createSnapshot(7);
        StubActions actions = new StubActions(snapshot);
        actions.playResult = PlayResult.turnEnded();
        RecordingView view = new RecordingView();
        GamePlayController controller = new GamePlayController(actions, view);

        controller.handlePlayCard(0);

        assertEquals(1, view.renderCalls);
        assertSame(snapshot, view.renderedSnapshot);
        assertNull(view.messageKey);
        assertEquals(0, view.futureCardsCalls);
    }

    @Test
    public void HandlePlay_InvalidIndex_ShowsFailureAndRenders() {
        GameSnapshot snapshot = createSnapshot(7);
        StubActions actions = new StubActions(snapshot);
        actions.playResult = PlayResult.rejected(
                PlayFailure.INVALID_HAND_INDEX
        );
        RecordingView view = new RecordingView();
        GamePlayController controller = new GamePlayController(actions, view);

        controller.handlePlayCard(-1);

        assertEquals("play.invalid-hand-index", view.messageKey);
        assertEquals(1, view.renderCalls);
    }

    @Test
    public void HandlePlay_CardNotPlayable_ShowsFailureAndRenders() {
        GameSnapshot snapshot = createSnapshot(7);
        StubActions actions = new StubActions(snapshot);
        actions.playResult = PlayResult.rejected(
                PlayFailure.CARD_NOT_PLAYABLE
        );
        RecordingView view = new RecordingView();
        GamePlayController controller = new GamePlayController(actions, view);

        controller.handlePlayCard(0);

        assertEquals("play.card-not-playable", view.messageKey);
        assertEquals(1, view.renderCalls);
    }

    @Test
    public void HandlePlay_InvalidSelection_ShowsFailureAndRenders() {
        GameSnapshot snapshot = createSnapshot(7);
        StubActions actions = new StubActions(snapshot);
        actions.playResult = PlayResult.rejected(PlayFailure.INVALID_SELECTION);
        RecordingView view = new RecordingView();
        GamePlayController controller = new GamePlayController(actions, view);

        controller.handlePlayCard(0);

        assertEquals("play.card-not-playable", view.messageKey);
        assertEquals(1, view.renderCalls);
        assertSame(snapshot, view.renderedSnapshot);
    }

    @Test
    public void HandlePlay_PreconditionNotMet_ShowsFailureAndRenders() {
        GameSnapshot snapshot = createSnapshot(7);
        StubActions actions = new StubActions(snapshot);
        actions.playResult = PlayResult.rejected(
                PlayFailure.PRECONDITION_NOT_MET
        );
        RecordingView view = new RecordingView();
        GamePlayController controller = new GamePlayController(actions, view);

        controller.handlePlayCard(0);

        assertEquals("play.precondition-not-met", view.messageKey);
        assertEquals(1, view.renderCalls);
    }

    @Test
    public void HandlePlay_DefuseRequired_ShowsFailureAndRenders() {
        GameSnapshot snapshot = createSnapshot(7);
        StubActions actions = new StubActions(snapshot);
        actions.playResult = PlayResult.rejected(
                PlayFailure.DEFUSE_RESOLUTION_REQUIRED
        );
        RecordingView view = new RecordingView();
        GamePlayController controller = new GamePlayController(actions, view);

        controller.handlePlayCard(0);

        assertEquals("play.defuse-required", view.messageKey);
        assertEquals(1, view.renderCalls);
    }

    @Test
    public void HandleChooseDefuse_Cancelled_OnlyRequestsPosition() {
        StubActions actions = new StubActions(createSnapshot(4));
        RecordingView view = new RecordingView();
        GamePlayController controller = new GamePlayController(actions, view);

        controller.handleChooseDefusePosition();

        assertEquals(1, view.positionRequestCalls);
        assertEquals(0, view.requestedMinimum);
        assertEquals(4, view.requestedMaximum);
        assertEquals(0, actions.resolveDefuseCalls);
        assertNull(view.messageKey);
        assertEquals(0, view.renderCalls);
    }

    @Test
    public void HandleChooseDefuse_Success_ShowsMessageAndRenders() {
        GameSnapshot snapshot = createSnapshot(4);
        StubActions actions = new StubActions(snapshot);
        actions.defuseResult = DefuseResult.DEFUSED;
        RecordingView view = new RecordingView();
        view.positionResponse = OptionalInt.of(2);
        GamePlayController controller = new GamePlayController(actions, view);

        controller.handleChooseDefusePosition();

        assertEquals(2, actions.resolvedPosition);
        assertEquals("defuse.success", view.messageKey);
        assertEquals(1, view.renderCalls);
        assertSame(snapshot, view.renderedSnapshot);
    }

    @Test
    public void HandleChooseDefuse_InvalidPosition_ShowsMessageAndRenders() {
        GameSnapshot snapshot = createSnapshot(4);
        StubActions actions = new StubActions(snapshot);
        actions.defuseResult = DefuseResult.INVALID_POSITION;
        RecordingView view = new RecordingView();
        view.positionResponse = OptionalInt.of(5);
        GamePlayController controller = new GamePlayController(actions, view);

        controller.handleChooseDefusePosition();

        assertEquals("defuse.invalid-position", view.messageKey);
        assertEquals(1, view.renderCalls);
        assertSame(snapshot, view.renderedSnapshot);
    }

    @Test
    public void HandleChooseDefuse_NotAwaiting_ShowsMessageAndRenders() {
        GameSnapshot snapshot = createSnapshot(4);
        StubActions actions = new StubActions(snapshot);
        actions.defuseResult = DefuseResult.NOT_AWAITING_DEFUSE;
        RecordingView view = new RecordingView();
        view.positionResponse = OptionalInt.of(1);
        GamePlayController controller = new GamePlayController(actions, view);

        controller.handleChooseDefusePosition();

        assertEquals("defuse.not-awaiting", view.messageKey);
        assertEquals(1, view.renderCalls);
        assertSame(snapshot, view.renderedSnapshot);
    }

    @Test
    public void HandleChooseDefuse_NotFound_ShowsMessageAndRenders() {
        GameSnapshot snapshot = createSnapshot(4);
        StubActions actions = new StubActions(snapshot);
        actions.defuseResult = DefuseResult.DEFUSE_NOT_FOUND;
        RecordingView view = new RecordingView();
        view.positionResponse = OptionalInt.of(1);
        GamePlayController controller = new GamePlayController(actions, view);

        controller.handleChooseDefusePosition();

        assertEquals("defuse.not-found", view.messageKey);
        assertEquals(1, view.renderCalls);
        assertSame(snapshot, view.renderedSnapshot);
    }

    @Test
    public void Initialize_DrawEvent_DelegatesAndRefreshes() {
        GameSnapshot snapshot = createSnapshot(9);
        StubActions actions = new StubActions(
                snapshot, DrawResult.normal(CardType.ATTACK));
        RecordingView view = new RecordingView();
        GamePlayController controller = new GamePlayController(actions, view);
        controller.initialize();

        view.drawAction.run();

        assertEquals(1, actions.drawCalls);
        assertEquals("draw.normal-card", view.messageKey);
        assertEquals(2, view.renderCalls);
        assertSame(snapshot, view.renderedSnapshot);
    }

    @Test
    public void Initialize_PlayCardEvent_PreservesIndexAndRefreshes() {
        GameSnapshot snapshot = createSnapshot(9);
        StubActions actions = new StubActions(snapshot);
        actions.playResult = PlayResult.continueTurn(List.of());
        RecordingView view = new RecordingView();
        GamePlayController controller = new GamePlayController(actions, view);
        controller.initialize();

        view.playCardAction.accept(0);

        assertEquals(1, actions.playCardCalls);
        assertEquals(0, actions.playedHandIndex);
        assertEquals(2, view.renderCalls);
        assertSame(snapshot, view.renderedSnapshot);
    }

    @Test
    public void Initialize_DefusePositionEvent_RequestsPositionAndRefreshes() {
        GameSnapshot snapshot = createSnapshot(4);
        StubActions actions = new StubActions(snapshot);
        RecordingView view = new RecordingView();
        view.positionResponse = OptionalInt.of(2);
        GamePlayController controller = new GamePlayController(actions, view);
        controller.initialize();

        view.chooseDefusePositionAction.run();

        assertEquals(1, view.positionRequestCalls);
        assertEquals(0, view.requestedMinimum);
        assertEquals(4, view.requestedMaximum);
        assertEquals(1, actions.resolveDefuseCalls);
        assertEquals(2, actions.resolvedPosition);
        assertEquals("defuse.success", view.messageKey);
        assertEquals(2, view.renderCalls);
        assertSame(snapshot, view.renderedSnapshot);
    }


    @Test
    public void HandlePlay_CatCard_OffersOnlyItsMatchingOriginalHandIndex() {
        PairActions actions = new PairActions(catPairSnapshot());
        PairRecordingView view = new PairRecordingView();

        new GamePlayController(actions, view).handlePlayCard(0);

        assertEquals(List.of(2), view.matchingHandIndices);
    }

    @Test
    public void HandlePlay_CloseSecondCardChooser_SubmitsNoPlay() {
        PairActions actions = new PairActions(catPairSnapshot());
        PairRecordingView view = new PairRecordingView();

        new GamePlayController(actions, view).handlePlayCard(0);

        assertEquals(List.of(2), view.matchingHandIndices);
        assertEquals(0, ((StubActions) actions).playCardCalls);
        assertNull(view.targetCandidates);
    }

    @Test
    public void HandlePlay_CatPair_OffersOnlyEligibleTargetAtOriginalSeat() {
        Player eliminated = playerWith("Eliminated", CardType.FAVOR);
        eliminated.eliminate();
        Player empty = playerWith("Empty");
        Player target = playerWith("Target", CardType.ATTACK);
        PairActions actions = new PairActions(catPairSnapshot(eliminated, empty, target));
        PairRecordingView view = new PairRecordingView();
        view.secondCard = OptionalInt.of(2);

        new GamePlayController(actions, view).handlePlayCard(0);

        assertEquals(1, view.targetCandidates.size());
        PlayerSummary candidate = view.targetCandidates.get(0);
        assertEquals(3, candidate.getPlayerIndex());
        assertEquals("Target", candidate.getName());
        assertEquals(1, candidate.getHandSize());
    }

    @Test
    public void HandlePlay_CloseTargetChooser_SubmitsNoPlay() {
        Player target = playerWith("Target", CardType.ATTACK);
        PairActions actions = new PairActions(catPairSnapshot(target));
        PairRecordingView view = new PairRecordingView();
        view.secondCard = OptionalInt.of(2);

        new GamePlayController(actions, view).handlePlayCard(0);

        assertEquals(1, view.targetCandidates.size());
        assertEquals(0, ((StubActions) actions).playCardCalls);
        assertEquals(0, ((RecordingView) view).renderCalls);
    }

    @Test
    public void HandlePlay_ConfirmCatPair_SubmitsOnceWithOriginalIndicesAndRenders() {
        GameSnapshot initial = catPairSnapshot(playerWith("Empty"),
                playerWith("Second target", CardType.ATTACK),
                playerWith("Chosen target", CardType.FAVOR));
        GameSnapshot latest = GameSnapshot.create("Player 1",
                List.of(CardType.SKIP, CardType.BEARD_CAT, CardType.FAVOR),
                initial.getDeckSize(), 2, 4, TurnPhase.ACTIONS_ALLOWED);
        PairActions actions = new PairActions(initial);
        actions.commandResult = PlayResult.continueTurn(List.of());
        actions.afterPlay = latest;
        PairRecordingView view = new PairRecordingView();
        view.secondCard = OptionalInt.of(2);
        view.targetSeat = OptionalInt.of(3);

        new GamePlayController(actions, view).handlePlayCard(0);

        assertEquals(1, actions.commandCalls);
        assertEquals(0, actions.submitted.getFirstHandIndex());
        assertEquals(2, actions.submitted.getSecondHandIndex().orElseThrow());
        assertEquals(3, actions.submitted.getTargetPlayerIndex().orElseThrow());
        assertEquals(0, ((StubActions) actions).playCardCalls);
        assertEquals(1, ((RecordingView) view).renderCalls);
        assertSame(latest, ((RecordingView) view).renderedSnapshot);
    }

    @Test
    public void HandlePlay_RejectedCatPair_ShowsFeedbackAndDoesNotRetry() {
        assertPairRejectionShowsFeedback(PlayFailure.INVALID_TARGET);
    }

    @Test
    public void HandlePlay_CatPairTargetNowEmpty_ShowsFeedbackAndDoesNotRetry() {
        assertPairRejectionShowsFeedback(PlayFailure.TARGET_HAND_EMPTY);
    }

    private static void assertPairRejectionShowsFeedback(PlayFailure failure) {
        GameSnapshot snapshot = catPairSnapshot(playerWith("Target", CardType.ATTACK));
        PairActions actions = new PairActions(snapshot);
        actions.commandResult = PlayResult.rejected(failure);
        PairRecordingView view = new PairRecordingView();
        view.secondCard = OptionalInt.of(2);
        view.targetSeat = OptionalInt.of(1);

        new GamePlayController(actions, view).handlePlayCard(0);

        assertEquals(1, actions.commandCalls);
        assertEquals(0, ((StubActions) actions).playCardCalls);
        assertEquals("play.card-not-playable", ((RecordingView) view).messageKey);
        assertSame(snapshot, ((RecordingView) view).renderedSnapshot);
        assertEquals(1, ((RecordingView) view).renderCalls);
    }

    @Test
    public void HandlePlay_CatPairWithoutEligibleTarget_ShowsFeedbackAndDoesNotPlay() {
        PairActions actions = new PairActions(catPairSnapshot(playerWith("Empty")));
        PairRecordingView view = new PairRecordingView();
        view.secondCard = OptionalInt.of(2);

        new GamePlayController(actions, view).handlePlayCard(0);

        assertEquals("play.card-not-playable", ((RecordingView) view).messageKey);
        assertNull(view.targetCandidates);
        assertEquals(0, ((StubActions) actions).playCardCalls);
        assertEquals(0, actions.commandCalls);
    }

    @Test
    public void HandlePlay_IndexPastHandWithPairChooser_UsesSingleCardPlay() {
        PairActions actions = new PairActions(catPairSnapshot());
        ((StubActions) actions).playResult = PlayResult.rejected(PlayFailure.INVALID_HAND_INDEX);
        PairRecordingView view = new PairRecordingView();

        new GamePlayController(actions, view).handlePlayCard(4);

        assertNull(view.matchingHandIndices);
        assertEquals(1, ((StubActions) actions).playCardCalls);
        assertEquals(4, ((StubActions) actions).playedHandIndex);
        assertEquals("play.invalid-hand-index", ((RecordingView) view).messageKey);
    }

    @Test
    public void HandlePlay_CatCardWithoutMatch_UsesSingleCardPlay() {
        PairActions actions = new PairActions(catPairSnapshot());
        PairRecordingView view = new PairRecordingView();

        new GamePlayController(actions, view).handlePlayCard(3);

        assertNull(view.matchingHandIndices);
        assertEquals(1, ((StubActions) actions).playCardCalls);
        assertEquals(3, ((StubActions) actions).playedHandIndex);
        assertEquals("play.card-not-playable", ((RecordingView) view).messageKey);
    }

    @Test
    public void HandlePlay_TargetSeatNotOffered_SubmitsNoPlay() {
        PairActions actions = new PairActions(catPairSnapshot(playerWith("Target", CardType.ATTACK)));
        PairRecordingView view = new PairRecordingView();
        view.secondCard = OptionalInt.of(2);
        view.targetSeat = OptionalInt.of(0);

        new GamePlayController(actions, view).handlePlayCard(0);

        assertEquals(1, view.targetCandidates.size());
        assertEquals(0, actions.commandCalls);
        assertEquals(0, ((StubActions) actions).playCardCalls);
        assertEquals(0, ((RecordingView) view).renderCalls);
    }

    @Test
    public void HandlePlay_CatCardWithoutCommandActions_UsesSingleCardPlay() {
        StubActions actions = new StubActions(catPairSnapshot());
        actions.playResult = PlayResult.rejected(PlayFailure.INVALID_SELECTION);
        PairRecordingView view = new PairRecordingView();

        new GamePlayController(actions, view).handlePlayCard(0);

        assertNull(view.matchingHandIndices);
        assertEquals(1, actions.playCardCalls);
        assertEquals("play.card-not-playable", ((RecordingView) view).messageKey);
    }

    @Test
    public void HandlePlay_NegativeIndexWithPairChooser_UsesSingleCardPlay() {
        PairActions actions = new PairActions(catPairSnapshot());
        ((StubActions) actions).playResult = PlayResult.rejected(PlayFailure.INVALID_HAND_INDEX);
        PairRecordingView view = new PairRecordingView();

        new GamePlayController(actions, view).handlePlayCard(-1);

        assertNull(view.matchingHandIndices);
        assertEquals(-1, ((StubActions) actions).playedHandIndex);
        assertEquals("play.invalid-hand-index", ((RecordingView) view).messageKey);
    }

    @Test
    public void HandlePlay_NonCatCardWithPairChooser_UsesSingleCardPlay() {
        PairActions actions = new PairActions(catPairSnapshot());
        ((StubActions) actions).playResult = PlayResult.continueTurn(List.of());
        PairRecordingView view = new PairRecordingView();

        new GamePlayController(actions, view).handlePlayCard(1);

        assertNull(view.matchingHandIndices);
        assertEquals(1, ((StubActions) actions).playCardCalls);
        assertEquals(1, ((StubActions) actions).playedHandIndex);
    }

    @Test
    public void HandlePlay_SecondCardNotOffered_OpensNoTargetChooser() {
        PairActions actions = new PairActions(catPairSnapshot(playerWith("Target", CardType.ATTACK)));
        PairRecordingView view = new PairRecordingView();
        view.secondCard = OptionalInt.of(1);

        new GamePlayController(actions, view).handlePlayCard(0);

        assertEquals(List.of(2), view.matchingHandIndices);
        assertNull(view.targetCandidates);
        assertEquals(0, actions.commandCalls);
        assertEquals(0, ((StubActions) actions).playCardCalls);
    }

    private static GameSnapshot catPairSnapshot(Player... others) {
        List<Player> players = new ArrayList<>();
        players.add(playerWith("Player 1", CardType.TACOCAT, CardType.SKIP,
                CardType.TACOCAT, CardType.BEARD_CAT));
        players.addAll(List.of(others));
        return TurnEngineFactory.create(new GameState(players, new Deck())).getSnapshot();
    }

    private static Player playerWith(String name, CardType... types) {
        Player player = new Player(name);
        for (CardType type : types) {
            player.addCard(new Card(type));
        }
        return player;
    }

    private static final class PairActions extends StubActions implements CommandPlayActions {
        private PlayResult commandResult;
        private PlayCommand submitted;
        private GameSnapshot afterPlay;
        private int commandCalls;

        private PairActions(GameSnapshot snapshot) {
            super(snapshot);
            super.playResult = PlayResult.rejected(PlayFailure.INVALID_SELECTION);
        }

        @Override
        public PlayResult playCard(PlayCommand command) {
            if (commandResult == null) {
                throw new AssertionError("No play is expected in this scenario.");
            }
            commandCalls++;
            submitted = command;
            return commandResult;
        }

        @Override
        public GameSnapshot getSnapshot() {
            if (commandCalls > 0 && afterPlay != null) {
                return afterPlay;
            }
            return super.getSnapshot();
        }
    }

    private static final class PairRecordingView extends RecordingView implements CatPairViewPort {
        private List<Integer> matchingHandIndices;
        private OptionalInt secondCard = OptionalInt.empty();
        private OptionalInt targetSeat = OptionalInt.empty();
        private List<PlayerSummary> targetCandidates;

        @Override
        public void requestSecondCard(int firstHandIndex, List<Integer> candidates,
                                      IntConsumer onMatchSelected) {
            matchingHandIndices = List.copyOf(candidates);
            secondCard.ifPresent(onMatchSelected);
        }

        @Override
        public OptionalInt requestTargetPlayer(List<PlayerSummary> candidates) {
            targetCandidates = List.copyOf(candidates);
            return targetSeat;
        }
    }

    @Test
    public void HandleDraw_AfterGameOver_ShowsGameOverAndRendersFinalSnapshot() {
        TurnActions actions = gameOverActions(CardType.SKIP);
        RecordingView view = new RecordingView();

        new GamePlayController(actions, view).handleDraw();

        assertEquals("game.over", view.messageKey);
        assertEquals(1, view.renderCalls);
        assertEquals(TurnPhase.GAME_OVER, view.renderedSnapshot.getPhase());
        assertEquals("Winner", view.renderedSnapshot.getCurrentPlayerName());
        assertEquals(0, view.positionRequestCalls);
    }

    private static TurnActions gameOverActions(CardType... winnerHand) {
        Deck deck = new Deck();
        deck.insertAt(new Card(CardType.EXPLODING_KITTEN), 0);
        TurnActions actions = TurnEngineFactory.create(new GameState(
                List.of(playerWith("Player 1"), playerWith("Winner", winnerHand)), deck));
        actions.draw();
        return actions;
    }

    @Test
    public void HandlePlay_CatCardAfterGameOver_ShowsGameOverWithoutPairChooser() {
        TurnActions actions = gameOverActions(CardType.TACOCAT, CardType.TACOCAT);
        PairRecordingView view = new PairRecordingView();

        new GamePlayController(actions, view).handlePlayCard(0);

        assertNull(view.matchingHandIndices);
        assertEquals("game.over", ((RecordingView) view).messageKey);
        assertEquals(1, ((RecordingView) view).renderCalls);
        assertEquals(TurnPhase.GAME_OVER, ((RecordingView) view).renderedSnapshot.getPhase());
    }

    @Test
    public void ReturnToSetupEvent_AfterGameOver_RunsSetupCallbackOnce() {
        TurnActions actions = gameOverActions(CardType.SKIP);
        GameOverRecordingView view = new GameOverRecordingView();
        GamePlayController controller = new GamePlayController(actions, view);
        List<String> events = new ArrayList<>();
        controller.setOnReturnToSetup(() -> events.add("setup"));
        controller.initialize();

        view.returnToSetupAction.run();

        assertEquals(List.of("setup"), events);
    }

    private static final class GameOverRecordingView extends RecordingView
            implements GameOverViewPort {
        private Runnable returnToSetupAction = () -> { };

        @Override
        public void setOnReturnToSetup(Runnable action) {
            returnToSetupAction = action;
        }
    }

    @Test
    public void HandleReturnToSetup_AfterGameOverWithoutCallback_DoesNothing() {
        TurnActions actions = gameOverActions(CardType.SKIP);
        RecordingView view = new RecordingView();

        new GamePlayController(actions, view).handleReturnToSetup();

        assertEquals(0, view.renderCalls);
        assertNull(view.messageKey);
    }

    @Test
    public void HandleReturnToSetup_WhilePlaying_DoesNotNavigate() {
        StubActions actions = new StubActions(createSnapshot(7));
        RecordingView view = new RecordingView();
        GamePlayController controller = new GamePlayController(actions, view);
        controller.setOnReturnToSetup(() -> {
            throw new AssertionError("An active game must not return to setup.");
        });

        controller.handleReturnToSetup();

        assertEquals(0, actions.playCardCalls);
        assertEquals(0, actions.drawCalls);
        assertEquals(0, view.renderCalls);
    }

    @Test
    public void SetOnReturnToSetup_WithNullAction_Throws() {
        GamePlayController controller = new GamePlayController(
                new StubActions(createSnapshot(7)), new RecordingView());

        NullPointerException error = assertThrows(NullPointerException.class,
                () -> controller.setOnReturnToSetup(null));

        assertEquals("Return-to-setup action must not be null.", error.getMessage());
    }

    @Test
    public void HandlePlay_SniffTestMovesKitten_ShowsMovedMessageWithoutPreview() {
        StubActions actions = new StubActions(handSnapshot(CardType.SNIFF_TEST));
        actions.playResult = PlayResult.continueTurn(List.of(CardType.EXPLODING_KITTEN));
        RecordingView view = new RecordingView();
        GamePlayController controller = new GamePlayController(actions, view);

        controller.handlePlayCard(0);

        assertEquals(0, actions.playedHandIndex);
        assertEquals("sniff.kitten-moved", view.messageKey);
        assertEquals(0, view.futureCardsCalls);
        assertEquals(1, view.renderCalls);
    }

    @Test
    public void HandlePlay_SniffTestFindsSafeCard_ShowsPreviewAndSafeMessage() {
        StubActions actions = new StubActions(handSnapshot(CardType.SNIFF_TEST));
        actions.playResult = PlayResult.continueTurn(List.of(CardType.SKIP));
        RecordingView view = new RecordingView();
        GamePlayController controller = new GamePlayController(actions, view);

        controller.handlePlayCard(0);

        assertEquals(1, view.futureCardsCalls);
        assertEquals(List.of(CardType.SKIP), view.futureCards);
        assertEquals("sniff.safe", view.messageKey);
        assertEquals(1, view.renderCalls);
    }

    @Test
    public void HandlePlay_SniffTestRejected_ShowsOnlyFailureMessage() {
        StubActions actions = new StubActions(handSnapshot(CardType.SNIFF_TEST));
        actions.playResult = PlayResult.rejected(PlayFailure.PRECONDITION_NOT_MET);
        RecordingView view = new RecordingView();
        GamePlayController controller = new GamePlayController(actions, view);

        controller.handlePlayCard(0);

        assertEquals("play.precondition-not-met", view.messageKey);
        assertEquals(0, view.futureCardsCalls);
        assertEquals(1, view.renderCalls);
    }

    @Test
    public void HandlePlay_SeeTheFutureWithOneKitten_KeepsPreviewWithoutSniffMessage() {
        StubActions actions = new StubActions(handSnapshot(CardType.SEE_THE_FUTURE));
        actions.playResult = PlayResult.continueTurn(List.of(CardType.EXPLODING_KITTEN));
        RecordingView view = new RecordingView();
        GamePlayController controller = new GamePlayController(actions, view);

        controller.handlePlayCard(0);

        assertEquals(1, view.futureCardsCalls);
        assertEquals(List.of(CardType.EXPLODING_KITTEN), view.futureCards);
        assertNull(view.messageKey);
        assertEquals(1, view.renderCalls);
    }

    @Test
    public void HandlePlay_IndexAtHandSizeWithSniffTest_ShowsInvalidIndexOnly() {
        StubActions actions = new StubActions(handSnapshot(CardType.SNIFF_TEST));
        actions.playResult = PlayResult.rejected(PlayFailure.INVALID_HAND_INDEX);
        RecordingView view = new RecordingView();
        GamePlayController controller = new GamePlayController(actions, view);

        controller.handlePlayCard(1);

        assertEquals(1, actions.playedHandIndex);
        assertEquals("play.invalid-hand-index", view.messageKey);
        assertEquals(0, view.futureCardsCalls);
        assertEquals(1, view.renderCalls);
    }

    @Test
    public void HandlePlay_CatTaxCollected_ShowsCollectedMessage() {
        StubActions actions = new StubActions(handSnapshot(CardType.CAT_TAX));
        actions.playResult = PlayResult.continueTurn(List.of(CardType.DEFUSE));
        RecordingView view = new RecordingView();
        GamePlayController controller = new GamePlayController(actions, view);

        controller.handlePlayCard(0);

        assertEquals(0, actions.playedHandIndex);
        assertEquals("cattax.collected", view.messageKey);
        assertEquals(0, view.futureCardsCalls);
        assertEquals(1, view.renderCalls);
    }

    @Test
    public void HandlePlay_CatTaxWithoutPayer_ShowsNoPayerMessage() {
        StubActions actions = new StubActions(handSnapshot(CardType.CAT_TAX));
        actions.playResult = PlayResult.rejected(PlayFailure.PRECONDITION_NOT_MET);
        RecordingView view = new RecordingView();
        GamePlayController controller = new GamePlayController(actions, view);

        controller.handlePlayCard(0);

        assertEquals("cattax.no-payer", view.messageKey);
        assertEquals(1, view.renderCalls);
    }

    @Test
    public void HandlePlay_CatTaxAfterGameOver_ShowsGameOverMessage() {
        StubActions actions = new StubActions(handSnapshot(CardType.CAT_TAX));
        actions.playResult = PlayResult.rejected(PlayFailure.GAME_OVER);
        RecordingView view = new RecordingView();
        GamePlayController controller = new GamePlayController(actions, view);

        controller.handlePlayCard(0);

        assertEquals("game.over", view.messageKey);
        assertEquals(1, view.renderCalls);
    }

    @Test
    public void HandlePlay_IndexAtHandSizeWithCatTax_ShowsInvalidIndexOnly() {
        StubActions actions = new StubActions(handSnapshot(CardType.CAT_TAX));
        actions.playResult = PlayResult.rejected(PlayFailure.INVALID_HAND_INDEX);
        RecordingView view = new RecordingView();
        GamePlayController controller = new GamePlayController(actions, view);

        controller.handlePlayCard(1);

        assertEquals(1, actions.playedHandIndex);
        assertEquals("play.invalid-hand-index", view.messageKey);
        assertEquals(1, view.renderCalls);
    }

    private static GameSnapshot handSnapshot(CardType card) {
        return GameSnapshot.create("Player 1", List.of(card), 3, 0, 2,
                TurnPhase.ACTIONS_ALLOWED);
    }

    private static GameSnapshot createSnapshot(int deckSize) {
        return GameSnapshot.create(
                "Player 1",
                List.of(CardType.SKIP),
                deckSize,
                0,
                2,
                TurnPhase.ACTIONS_ALLOWED
        );
    }

    private static class StubActions implements TurnActions {
        private final GameSnapshot snapshot;
        private final DrawResult drawResult;
        private PlayResult playResult;
        private DefuseResult defuseResult = DefuseResult.DEFUSED;
        private int drawCalls;
        private int playCardCalls;
        private int playedHandIndex;
        private int resolveDefuseCalls;
        private int resolvedPosition;
        private int snapshotCalls;

        private StubActions() {
            this(null, null);
        }

        private StubActions(GameSnapshot snapshot) {
            this(snapshot, null);
        }

        private StubActions(
                GameSnapshot snapshot,
                DrawResult drawResult
        ) {
            this.snapshot = snapshot;
            this.drawResult = drawResult;
        }

        @Override
        public DrawResult draw() {
            drawCalls++;
            return drawResult;
        }

        @Override
        public PlayResult playCard(int handIndex) {
            playCardCalls++;
            playedHandIndex = handIndex;
            return playResult;
        }

        @Override
        public DefuseResult resolveDefuse(int position) {
            resolveDefuseCalls++;
            resolvedPosition = position;
            return defuseResult;
        }

        @Override
        public TurnPhase getPhase() {
            throw new AssertionError("Unexpected getPhase call.");
        }

        @Override
        public GameSnapshot getSnapshot() {
            snapshotCalls++;
            return snapshot;
        }
    }

    private static class RecordingView implements GamePlayViewPort {
        private Runnable drawAction = () -> { };
        private IntConsumer playCardAction = index -> { };
        private Runnable chooseDefusePositionAction = () -> { };

        public void setOnDraw(Runnable action) {
            drawAction = action;
        }

        public void setOnPlayCard(IntConsumer action) {
            playCardAction = action;
        }

        public void setOnChooseDefusePosition(Runnable action) {
            chooseDefusePositionAction = action;
        }

        private GameSnapshot renderedSnapshot;
        private String messageKey;
        private int renderCalls;
        private int futureCardsCalls;
        private List<CardType> futureCards;
        private int positionRequestCalls;
        private int requestedMinimum;
        private int requestedMaximum;
        private OptionalInt positionResponse = OptionalInt.empty();

        @Override
        public void render(GameSnapshot snapshot) {
            renderCalls++;
            renderedSnapshot = snapshot;
        }

        @Override
        public void showMessage(String messageKey) {
            this.messageKey = messageKey;
        }

        @Override
        public void showFutureCards(List<CardType> cards) {
            futureCardsCalls++;
            futureCards = List.copyOf(cards);
        }

        @Override
        public OptionalInt requestDefusePosition(
                int minimum,
                int maximum
        ) {
            positionRequestCalls++;
            requestedMinimum = minimum;
            requestedMaximum = maximum;
            return positionResponse;
        }
    }

}
