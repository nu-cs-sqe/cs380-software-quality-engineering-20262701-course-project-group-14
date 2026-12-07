package domain;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalInt;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TurnEngineNopeTests {

    // NW-01
    @Test
    void PlayCard_WithNoNopeHeldByOthers_RunsTheEffectAtOnce() {
        Player ada = playerWith("Ada", CardType.SKIP);
        Player bo = playerWith("Bo", CardType.ATTACK);
        GameState state = gameOf(ada, bo);
        TurnEngine engine = engineFor(state);

        PlayResult result = engine.playCard(0);

        assertEquals(PlayStatus.TURN_ENDED, result.getStatus());
        assertSame(bo, state.getCurrentPlayer());
        assertEquals(TurnPhase.ACTIONS_ALLOWED, engine.getPhase());
    }

    // NW-02
    @Test
    void PlayCard_WithNopeHeldByNextPlayer_OpensWindowBeforeTheEffect() {
        Player ada = playerWith("Ada", CardType.SKIP);
        Player bo = playerWith("Bo", CardType.NOPE);
        GameState state = gameOf(ada, bo);
        TurnEngine engine = engineFor(state);

        PlayResult result = engine.playCard(0);

        assertEquals(PlayStatus.AWAITING_NOPE, result.getStatus());
        assertEquals(PlayFailure.NONE, result.getFailure());
        GameSnapshot snapshot = engine.getSnapshot();
        assertEquals(TurnPhase.AWAITING_NOPE, snapshot.getPhase());
        assertEquals(Optional.of(CardType.SKIP), snapshot.getTopDiscard());
        assertSame(ada, state.getCurrentPlayer());
        assertEquals(1, snapshot.getRemainingTurns());
        assertEquals(List.of(), ada.getHand());
        assertEquals(1, bo.getHand().size());
        assertEquals(OptionalInt.of(1), snapshot.getNopeResponderIndex());
    }

    // NW-03
    @Test
    void PlayCard_WithNopeHeldOnlyByCurrentPlayer_RunsTheEffectAtOnce() {
        Player ada = playerWith("Ada", CardType.SKIP, CardType.NOPE);
        Player bo = playerWith("Bo", CardType.ATTACK);
        GameState state = gameOf(ada, bo);
        TurnEngine engine = engineFor(state);

        PlayResult result = engine.playCard(0);

        assertEquals(PlayStatus.TURN_ENDED, result.getStatus());
        assertSame(bo, state.getCurrentPlayer());
        assertEquals(TurnPhase.ACTIONS_ALLOWED, engine.getPhase());
    }

    // NW-04
    @Test
    void PlayCard_WithNopeHeldOnlyByEliminatedPlayer_RunsTheEffectAtOnce() {
        Player ada = playerWith("Ada", CardType.SKIP);
        Player bo = playerWith("Bo", CardType.NOPE);
        Player cy = playerWith("Cy", CardType.ATTACK);
        bo.eliminate();
        GameState state = gameOf(ada, bo, cy);
        TurnEngine engine = engineFor(state);

        PlayResult result = engine.playCard(0);

        assertEquals(PlayStatus.TURN_ENDED, result.getStatus());
        assertSame(cy, state.getCurrentPlayer());
        assertEquals(TurnPhase.ACTIONS_ALLOWED, engine.getPhase());
    }

    // NW-05
    @Test
    void RespondToNope_WhenOnlyResponderPasses_RunsTheEffect() {
        Player ada = playerWith("Ada", CardType.SKIP);
        Player bo = playerWith("Bo", CardType.NOPE);
        GameState state = gameOf(ada, bo);
        TurnEngine engine = engineFor(state);
        engine.playCard(0);

        PlayResult result = engine.respondToNope(1, false);

        assertEquals(PlayStatus.TURN_ENDED, result.getStatus());
        assertSame(bo, state.getCurrentPlayer());
        assertEquals(TurnPhase.ACTIONS_ALLOWED, engine.getPhase());
        assertEquals(List.of(CardType.NOPE), typesOf(bo));
        assertEquals(OptionalInt.empty(), engine.getSnapshot().getNopeResponderIndex());
    }

    // NW-06
    @Test
    void RespondToNope_WhenResponderPlaysNope_CancelsTheActionAndKeepsTheTurn() {
        Player ada = playerWith("Ada", CardType.SKIP);
        Player bo = playerWith("Bo", CardType.NOPE);
        GameState state = gameOf(ada, bo);
        TurnEngine engine = engineFor(state);
        engine.playCard(0);

        PlayResult result = engine.respondToNope(1, true);

        assertEquals(PlayStatus.CANCELLED_BY_NOPE, result.getStatus());
        assertEquals(PlayFailure.NONE, result.getFailure());
        GameSnapshot snapshot = engine.getSnapshot();
        assertSame(ada, state.getCurrentPlayer());
        assertEquals(1, snapshot.getRemainingTurns());
        assertEquals(2, snapshot.getDiscardPileSize());
        assertEquals(Optional.of(CardType.NOPE), snapshot.getTopDiscard());
        assertEquals(List.of(), bo.getHand());
        assertEquals(TurnPhase.ACTIONS_ALLOWED, snapshot.getPhase());
    }

    // NW-07
    @Test
    void RespondToNope_WhenCardPlayerHoldsNope_AsksThemToAnswerTheNope() {
        Player ada = playerWith("Ada", CardType.SKIP, CardType.NOPE);
        Player bo = playerWith("Bo", CardType.NOPE);
        GameState state = gameOf(ada, bo);
        TurnEngine engine = engineFor(state);
        engine.playCard(0);

        PlayResult result = engine.respondToNope(1, true);

        assertEquals(PlayStatus.AWAITING_NOPE, result.getStatus());
        assertEquals(TurnPhase.AWAITING_NOPE, engine.getPhase());
        assertEquals(OptionalInt.of(0), engine.getSnapshot().getNopeResponderIndex());
        assertSame(ada, state.getCurrentPlayer());
    }

    // NW-08
    @Test
    void RespondToNope_WhenNopeIsNoped_RestoresTheAction() {
        Player ada = playerWith("Ada", CardType.SKIP, CardType.NOPE);
        Player bo = playerWith("Bo", CardType.NOPE);
        GameState state = gameOf(ada, bo);
        TurnEngine engine = engineFor(state);
        engine.playCard(0);
        engine.respondToNope(1, true);

        PlayResult result = engine.respondToNope(0, true);

        assertEquals(PlayStatus.TURN_ENDED, result.getStatus());
        assertSame(bo, state.getCurrentPlayer());
        assertEquals(3, engine.getSnapshot().getDiscardPileSize());
        assertEquals(List.of(), ada.getHand());
        assertEquals(TurnPhase.ACTIONS_ALLOWED, engine.getPhase());
    }

    // NW-09
    @Test
    void RespondToNope_WhenFirstResponderPasses_AsksTheNextHolderInSeatOrder() {
        Player ada = playerWith("Ada", CardType.SKIP);
        Player bo = playerWith("Bo", CardType.ATTACK);
        Player cy = playerWith("Cy", CardType.NOPE);
        Player dee = playerWith("Dee", CardType.NOPE);
        GameState state = gameOf(ada, bo, cy, dee);
        TurnEngine engine = engineFor(state);
        engine.playCard(0);
        assertEquals(OptionalInt.of(2), engine.getSnapshot().getNopeResponderIndex());

        PlayResult result = engine.respondToNope(2, false);

        assertEquals(PlayStatus.AWAITING_NOPE, result.getStatus());
        assertEquals(OptionalInt.of(3), engine.getSnapshot().getNopeResponderIndex());
        assertSame(ada, state.getCurrentPlayer());
    }

    // NW-10
    @Test
    void PlayCard_ByLastSeat_AsksFromTheFirstSeatAroundTheTable() {
        Player ada = playerWith("Ada", CardType.NOPE);
        Player bo = playerWith("Bo", CardType.NOPE);
        Player cy = playerWith("Cy", CardType.SKIP);
        GameState state = gameOf(ada, bo, cy);
        state.advanceCurrentPlayer();
        state.advanceCurrentPlayer();
        TurnEngine engine = engineFor(state);

        PlayResult result = engine.playCard(0);

        assertEquals(PlayStatus.AWAITING_NOPE, result.getStatus());
        assertEquals(OptionalInt.of(0), engine.getSnapshot().getNopeResponderIndex());
    }

    // NW-11
    @Test
    void RespondToNope_AfterANope_StartsTheNewRoundAfterThatPlayer() {
        Player ada = playerWith("Ada", CardType.SKIP, CardType.NOPE);
        Player bo = playerWith("Bo", CardType.NOPE);
        Player cy = playerWith("Cy", CardType.NOPE);
        GameState state = gameOf(ada, bo, cy);
        TurnEngine engine = engineFor(state);
        engine.playCard(0);

        PlayResult result = engine.respondToNope(1, true);

        assertEquals(PlayStatus.AWAITING_NOPE, result.getStatus());
        assertEquals(OptionalInt.of(2), engine.getSnapshot().getNopeResponderIndex());
    }

    // NW-12
    @Test
    void RespondToNope_FromPlayerWhoIsNotAsked_RejectsWithoutChangingTheWindow() {
        Player ada = playerWith("Ada", CardType.SKIP);
        Player bo = playerWith("Bo", CardType.NOPE);
        Player cy = playerWith("Cy", CardType.NOPE);
        GameState state = gameOf(ada, bo, cy);
        TurnEngine engine = engineFor(state);
        engine.playCard(0);

        PlayResult result = engine.respondToNope(2, true);

        assertEquals(PlayStatus.REJECTED, result.getStatus());
        assertEquals(PlayFailure.INVALID_RESPONDER, result.getFailure());
        assertEquals(OptionalInt.of(1), engine.getSnapshot().getNopeResponderIndex());
        assertEquals(List.of(CardType.NOPE), typesOf(bo));
        assertEquals(List.of(CardType.NOPE), typesOf(cy));
        assertEquals(1, engine.getSnapshot().getDiscardPileSize());
    }

    // NW-13
    @Test
    void RespondToNope_WithoutAnOpenWindow_RejectsWithoutChangingState() {
        Player ada = playerWith("Ada", CardType.SKIP);
        Player bo = playerWith("Bo", CardType.NOPE);
        GameState state = gameOf(ada, bo);
        TurnEngine engine = engineFor(state);

        PlayResult result = engine.respondToNope(1, true);

        assertEquals(PlayStatus.REJECTED, result.getStatus());
        assertEquals(PlayFailure.NO_PENDING_ACTION, result.getFailure());
        assertEquals(List.of(CardType.NOPE), typesOf(bo));
        assertEquals(0, engine.getSnapshot().getDiscardPileSize());
        assertEquals(TurnPhase.ACTIONS_ALLOWED, engine.getPhase());
    }

    // NW-14
    @Test
    void Draw_WhileNopeWindowIsOpen_RejectsWithoutDrawing() {
        Player ada = playerWith("Ada", CardType.SKIP);
        Player bo = playerWith("Bo", CardType.NOPE);
        GameState state = gameOf(ada, bo);
        TurnEngine engine = engineFor(state);
        engine.playCard(0);

        DrawResult result = engine.draw();

        assertEquals(DrawStatus.REJECTED_PENDING_ACTION, result.getStatus());
        assertEquals(2, state.getDeck().size());
        assertEquals(List.of(), ada.getHand());
        assertEquals(TurnPhase.AWAITING_NOPE, engine.getPhase());
    }

    // NW-15
    @Test
    void PlayCard_WhileNopeWindowIsOpen_RejectsWithActionPending() {
        Player ada = playerWith("Ada", CardType.SKIP, CardType.SHUFFLE);
        Player bo = playerWith("Bo", CardType.NOPE);
        GameState state = gameOf(ada, bo);
        TurnEngine engine = engineFor(state);
        engine.playCard(0);

        PlayResult result = engine.playCard(0);

        assertEquals(PlayStatus.REJECTED, result.getStatus());
        assertEquals(PlayFailure.ACTION_PENDING, result.getFailure());
        assertEquals(List.of(CardType.SHUFFLE), typesOf(ada));
        assertEquals(TurnPhase.AWAITING_NOPE, engine.getPhase());
    }

    // NW-16
    @Test
    void CanPlayNope_ForTheAskedResponder_ReturnsTrue() {
        Player ada = playerWith("Ada", CardType.SKIP);
        Player bo = playerWith("Bo", CardType.NOPE);
        TurnEngine engine = engineFor(gameOf(ada, bo));
        engine.playCard(0);

        assertTrue(engine.canPlayNope(1));
    }

    // NW-17
    @Test
    void CanPlayNope_ForAnotherNopeHolderNotYetAsked_ReturnsFalse() {
        Player ada = playerWith("Ada", CardType.SKIP);
        Player bo = playerWith("Bo", CardType.NOPE);
        Player cy = playerWith("Cy", CardType.NOPE);
        TurnEngine engine = engineFor(gameOf(ada, bo, cy));
        engine.playCard(0);

        assertFalse(engine.canPlayNope(2));
    }

    // NW-18
    @Test
    void CanPlayNope_WithoutAnOpenWindow_ReturnsFalse() {
        Player ada = playerWith("Ada", CardType.SKIP);
        Player bo = playerWith("Bo", CardType.NOPE);
        TurnEngine engine = engineFor(gameOf(ada, bo));

        assertFalse(engine.canPlayNope(1));
    }

    // NW-19
    @Test
    void RespondToNope_OnFavor_CancelsBeforeAnyGiftIsAsked() {
        Player ada = playerWith("Ada", CardType.FAVOR);
        Player bo = playerWith("Bo", CardType.ATTACK);
        Player cy = playerWith("Cy", CardType.NOPE);
        TurnEngine engine = engineFor(gameOf(ada, bo, cy));
        assertEquals(PlayStatus.AWAITING_NOPE, engine.playCard(PlayCommand.targeted(0, 1)).getStatus());

        PlayResult result = engine.respondToNope(2, true);

        assertEquals(PlayStatus.CANCELLED_BY_NOPE, result.getStatus());
        assertEquals(TurnPhase.ACTIONS_ALLOWED, engine.getPhase());
        assertEquals(OptionalInt.empty(), engine.getSnapshot().getPendingFavorTargetIndex());
        assertEquals(List.of(CardType.ATTACK), typesOf(bo));
        assertEquals(List.of(), ada.getHand());
    }

    // NW-20
    @Test
    void RespondToNope_WhenFavorTargetPasses_AsksTheTargetForAGift() {
        Player ada = playerWith("Ada", CardType.FAVOR);
        Player bo = playerWith("Bo", CardType.ATTACK, CardType.NOPE);
        TurnEngine engine = engineFor(gameOf(ada, bo));
        engine.playCard(PlayCommand.targeted(0, 1));

        PlayResult result = engine.respondToNope(1, false);

        assertEquals(PlayStatus.AWAITING_FAVOR_GIFT, result.getStatus());
        assertEquals(TurnPhase.AWAITING_FAVOR_GIFT, engine.getPhase());
        assertEquals(OptionalInt.of(1), engine.getSnapshot().getPendingFavorTargetIndex());
    }

    // NW-21
    @Test
    void RespondToNope_WhenFavorTargetSpentLastCardOnNope_ContinuesWithoutAGift() {
        Player ada = playerWith("Ada", CardType.FAVOR, CardType.NOPE);
        Player bo = playerWith("Bo", CardType.NOPE);
        TurnEngine engine = engineFor(gameOf(ada, bo));
        engine.playCard(PlayCommand.targeted(0, 1));
        engine.respondToNope(1, true);

        PlayResult result = engine.respondToNope(0, true);

        assertEquals(PlayStatus.CONTINUE_TURN, result.getStatus());
        assertEquals(List.of(), result.getRevealedCards());
        assertEquals(TurnPhase.ACTIONS_ALLOWED, engine.getPhase());
        assertEquals(List.of(), ada.getHand());
        assertEquals(List.of(), bo.getHand());
    }

    // NW-22
    @Test
    void RespondToNope_OnCatPair_DiscardsBothCatsAndStealsNothing() {
        Player ada = playerWith("Ada", CardType.TACOCAT, CardType.TACOCAT);
        Player bo = playerWith("Bo", CardType.ATTACK, CardType.NOPE);
        TurnEngine engine = engineFor(gameOf(ada, bo));
        assertEquals(PlayStatus.AWAITING_NOPE, engine.playCard(PlayCommand.pair(0, 1, 1)).getStatus());

        PlayResult result = engine.respondToNope(1, true);

        assertEquals(PlayStatus.CANCELLED_BY_NOPE, result.getStatus());
        assertEquals(List.of(), ada.getHand());
        assertEquals(List.of(CardType.ATTACK), typesOf(bo));
        assertEquals(3, engine.getSnapshot().getDiscardPileSize());
    }

    // NW-23
    @Test
    void RespondToNope_WhenPairTargetPasses_StealsTheCardAtTheRandomIndex() {
        Player ada = playerWith("Ada", CardType.TACOCAT, CardType.TACOCAT);
        Player bo = playerWith("Bo", CardType.ATTACK, CardType.NOPE);
        TurnEngine engine = engineFor(gameOf(ada, bo));
        engine.playCard(PlayCommand.pair(0, 1, 1));

        PlayResult result = engine.respondToNope(1, false);

        assertEquals(PlayStatus.CONTINUE_TURN, result.getStatus());
        assertEquals(List.of(CardType.ATTACK), typesOf(ada));
        assertEquals(List.of(CardType.NOPE), typesOf(bo));
        assertEquals(TurnPhase.ACTIONS_ALLOWED, engine.getPhase());
    }

    // NW-24
    @Test
    void RespondToNope_WhenPairTargetSpentLastCardOnNope_StealsNothing() {
        Player ada = playerWith("Ada", CardType.TACOCAT, CardType.TACOCAT, CardType.NOPE);
        Player bo = playerWith("Bo", CardType.NOPE);
        TurnEngine engine = engineFor(gameOf(ada, bo));
        engine.playCard(PlayCommand.pair(0, 1, 1));
        engine.respondToNope(1, true);

        PlayResult result = engine.respondToNope(0, true);

        assertEquals(PlayStatus.CONTINUE_TURN, result.getStatus());
        assertEquals(List.of(), ada.getHand());
        assertEquals(List.of(), bo.getHand());
        assertEquals(TurnPhase.ACTIONS_ALLOWED, engine.getPhase());
    }

    // NW-25
    @Test
    void RespondToNope_OnThreeOfAKind_DiscardsTheTripleAndTakesNothing() {
        Player ada = playerWith("Ada", CardType.TACOCAT, CardType.TACOCAT, CardType.TACOCAT);
        Player bo = playerWith("Bo", CardType.DEFUSE, CardType.NOPE);
        TurnEngine engine = engineFor(gameOf(ada, bo));
        PlayResult played = engine.playCard(PlayCommand.triple(0, 1, 2, 1, CardType.DEFUSE));
        assertEquals(PlayStatus.AWAITING_NOPE, played.getStatus());

        PlayResult result = engine.respondToNope(1, true);

        assertEquals(PlayStatus.CANCELLED_BY_NOPE, result.getStatus());
        assertEquals(List.of(), ada.getHand());
        assertEquals(List.of(CardType.DEFUSE), typesOf(bo));
        assertEquals(4, engine.getSnapshot().getDiscardPileSize());
    }

    // NW-26
    @Test
    void RespondToNope_WhenTripleTargetPasses_GivesTheNamedCard() {
        Player ada = playerWith("Ada", CardType.TACOCAT, CardType.TACOCAT, CardType.TACOCAT);
        Player bo = playerWith("Bo", CardType.DEFUSE, CardType.NOPE);
        TurnEngine engine = engineFor(gameOf(ada, bo));
        engine.playCard(PlayCommand.triple(0, 1, 2, 1, CardType.DEFUSE));

        PlayResult result = engine.respondToNope(1, false);

        assertEquals(PlayStatus.CONTINUE_TURN, result.getStatus());
        assertEquals(List.of(CardType.DEFUSE), result.getRevealedCards());
        assertEquals(List.of(CardType.DEFUSE), typesOf(ada));
        assertEquals(List.of(CardType.NOPE), typesOf(bo));
    }

    // NW-27
    @Test
    void RespondToNope_WhenSeeTheFutureIsNotNoped_RevealsTheTopThreeCards() {
        Player ada = playerWith("Ada", CardType.SEE_THE_FUTURE);
        Player bo = playerWith("Bo", CardType.NOPE);
        Deck deck = Deck.fromTopToBottom(List.of(new Card(CardType.SKIP), new Card(CardType.SHUFFLE),
                new Card(CardType.ATTACK), new Card(CardType.FAVOR)));
        GameState state = new GameState(List.of(ada, bo), deck);
        DiscardPile discard = new DiscardPile();
        TurnEngine engine = new TurnEngine(state, discard, new ExplodingKittenResolver(discard),
                Map.of(CardType.SEE_THE_FUTURE, new SeeTheFutureEffect()), bound -> 0);
        engine.playCard(0);

        PlayResult result = engine.respondToNope(1, false);

        assertEquals(PlayStatus.CONTINUE_TURN, result.getStatus());
        assertEquals(List.of(CardType.SKIP, CardType.SHUFFLE, CardType.ATTACK), result.getRevealedCards());
        assertEquals(4, deck.size());
    }

    // NW-28
    @Test
    void Snapshot_DuringNopeWindow_ListsTheHoldersStillToAnswerInOrder() {
        Player ada = playerWith("Ada", CardType.SKIP);
        Player bo = playerWith("Bo", CardType.ATTACK);
        Player cy = playerWith("Cy", CardType.NOPE);
        Player dee = playerWith("Dee", CardType.NOPE);
        TurnEngine engine = engineFor(gameOf(ada, bo, cy, dee));
        engine.playCard(0);
        assertEquals(List.of(2, 3), engine.getSnapshot().getNopeRound());

        engine.respondToNope(2, false);

        assertEquals(List.of(3), engine.getSnapshot().getNopeRound());
    }

    // NW-29
    @Test
    void RespondToNope_WhenCatTaxPayerSpentACardOnNope_TakesNothing() {
        Player ada = playerWith("Ada", CardType.CAT_TAX, CardType.SKIP);
        Player bo = playerWith("Bo", CardType.NOPE, CardType.ATTACK);
        Player cy = playerWith("Cy", CardType.NOPE);
        GameState state = gameOf(ada, bo, cy);
        DiscardPile discard = new DiscardPile();
        TurnEngine engine = new TurnEngine(state, discard, new ExplodingKittenResolver(discard),
                Map.of(CardType.CAT_TAX, new CatTaxEffect(state.getPlayers(), bound -> 0)), bound -> 0);
        assertEquals(PlayStatus.AWAITING_NOPE, engine.playCard(0).getStatus());
        engine.respondToNope(1, true);

        PlayResult result = engine.respondToNope(2, true);

        assertEquals(PlayStatus.CONTINUE_TURN, result.getStatus());
        assertEquals(List.of(CardType.SKIP), typesOf(ada));
        assertEquals(List.of(CardType.ATTACK), typesOf(bo));
    }

    // NW-TR-01
    @Test
    void RespondToNope_WhenTimeReversalIsNoped_PreservesDeckAndTurn() {
        Player ada = playerWith("Ada", CardType.TIME_REVERSAL);
        Player bo = playerWith("Bo", CardType.NOPE);

        Card attack = new Card(CardType.ATTACK);
        Card skip = new Card(CardType.SKIP);
        Card favor = new Card(CardType.FAVOR);
        Card defuse = new Card(CardType.DEFUSE);
        Deck deck = new Deck();
        for (CardType type : CardType.values()) {
            deck.removeCards(type, deck.countOf(type));
        }
        deck.addCards(List.of(attack, skip, favor, defuse));

        GameState state = new GameState(List.of(ada, bo), deck);
        TurnEngine engine = TurnEngineFactory.create(state, bound -> 0);

        PlayResult opened = engine.playCard(0);

        assertEquals(PlayStatus.AWAITING_NOPE, opened.getStatus());
        assertEquals(List.of(attack, skip, favor, defuse), deck.peekTop(4));

        PlayResult result = engine.respondToNope(1, true);

        assertEquals(PlayStatus.CANCELLED_BY_NOPE, result.getStatus());
        assertEquals(List.of(), result.getRevealedCards());
        assertEquals(List.of(attack, skip, favor, defuse), deck.peekTop(4));
        assertEquals(4, deck.size());
        assertEquals(2, engine.getSnapshot().getDiscardPileSize());
        assertEquals(Optional.of(CardType.NOPE), engine.getSnapshot().getTopDiscard());
        assertSame(ada, state.getCurrentPlayer());
        assertEquals(1, engine.getSnapshot().getRemainingTurns());
        assertEquals(TurnPhase.ACTIONS_ALLOWED, engine.getPhase());
    }

    // NW-TR-02
    @Test
    void RespondToNope_WhenTimeReversalNopeIsNoped_ReversesDeckOnce() {
        Player ada = playerWith("Ada", CardType.TIME_REVERSAL, CardType.NOPE);
        Player bo = playerWith("Bo", CardType.NOPE);

        Card attack = new Card(CardType.ATTACK);
        Card skip = new Card(CardType.SKIP);
        Card favor = new Card(CardType.FAVOR);
        Card defuse = new Card(CardType.DEFUSE);
        Deck deck = new Deck();
        for (CardType type : CardType.values()) {
            deck.removeCards(type, deck.countOf(type));
        }
        deck.addCards(List.of(attack, skip, favor, defuse));

        GameState state = new GameState(List.of(ada, bo), deck);
        TurnEngine engine = TurnEngineFactory.create(state, bound -> 0);

        PlayResult opened = engine.playCard(0);

        assertEquals(PlayStatus.AWAITING_NOPE, opened.getStatus());
        assertEquals(List.of(attack, skip, favor, defuse), deck.peekTop(4));

        PlayResult firstNope = engine.respondToNope(1, true);

        assertEquals(PlayStatus.AWAITING_NOPE, firstNope.getStatus());
        assertEquals(List.of(attack, skip, favor, defuse), deck.peekTop(4));

        PlayResult result = engine.respondToNope(0, true);

        assertEquals(PlayStatus.CONTINUE_TURN, result.getStatus());
        assertEquals(
                List.of(CardType.FAVOR, CardType.SKIP, CardType.ATTACK),
                result.getRevealedCards()
        );
        assertEquals(List.of(favor, skip, attack, defuse), deck.peekTop(4));
        assertEquals(4, deck.size());
        assertEquals(3, engine.getSnapshot().getDiscardPileSize());
        assertEquals(Optional.of(CardType.NOPE), engine.getSnapshot().getTopDiscard());
        assertSame(ada, state.getCurrentPlayer());
        assertEquals(1, engine.getSnapshot().getRemainingTurns());
        assertEquals(TurnPhase.ACTIONS_ALLOWED, engine.getPhase());
    }

    private static Player playerWith(String name, CardType... types) {
        Player player = new Player(name);
        for (CardType type : types) {
            player.addCard(new Card(type));
        }
        return player;
    }

    private static GameState gameOf(Player... players) {
        return new GameState(List.of(players),
                Deck.fromTopToBottom(List.of(new Card(CardType.SHUFFLE), new Card(CardType.FAVOR))));
    }

    private static TurnEngine engineFor(GameState state) {
        DiscardPile discard = new DiscardPile();
        return new TurnEngine(state, discard, new ExplodingKittenResolver(discard),
                Map.of(CardType.SKIP, new SkipEffect(), CardType.SHUFFLE, new ShuffleEffect()),
                bound -> 0);
    }

    private static List<CardType> typesOf(Player player) {
        List<CardType> types = new ArrayList<>();
        for (Card card : player.getHand()) {
            types.add(card.getType());
        }
        return types;
    }
}
