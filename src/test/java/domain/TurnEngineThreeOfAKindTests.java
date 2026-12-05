package domain;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class TurnEngineThreeOfAKindTests {

    @Test
    void PlayCard_WithThreeTacocatsNamingHeldCard_TakesThatCardAndContinuesTurn() {
        Card first = new Card(CardType.TACOCAT);
        Card second = new Card(CardType.TACOCAT);
        Card third = new Card(CardType.TACOCAT);
        Card kept = new Card(CardType.SKIP);
        Card attack = new Card(CardType.ATTACK);
        Card defuse = new Card(CardType.DEFUSE);
        Player ada = playerWith("Ada", first, second, third, kept);
        Player bo = playerWith("Bo", attack, defuse);
        Deck deck = Deck.fromTopToBottom(List.of(new Card(CardType.SHUFFLE)));
        GameState state = new GameState(List.of(ada, bo), deck);
        TurnEngine engine = engineFor(state);

        PlayResult result = engine.playCard(PlayCommand.triple(0, 1, 2, 1, CardType.DEFUSE));

        assertEquals(PlayStatus.CONTINUE_TURN, result.getStatus());
        assertEquals(PlayFailure.NONE, result.getFailure());
        assertEquals(List.of(CardType.DEFUSE), result.getRevealedCards());
        assertEquals(List.of(kept, defuse), ada.getHand());
        assertEquals(List.of(attack), bo.getHand());
        assertEquals(3, engine.getSnapshot().getDiscardPileSize());
        assertSame(ada, state.getCurrentPlayer());
        assertEquals(TurnPhase.ACTIONS_ALLOWED, engine.getPhase());
        assertEquals(1, engine.getSnapshot().getRemainingTurns());
        assertEquals(1, deck.size());
    }

    @Test
    void PlayCard_WithNamedCardMissing_DiscardsTripleAndTakesNothing() {
        Card kept = new Card(CardType.SKIP);
        Card attack = new Card(CardType.ATTACK);
        Card defuse = new Card(CardType.DEFUSE);
        Player ada = playerWith("Ada", new Card(CardType.TACOCAT), new Card(CardType.TACOCAT),
                new Card(CardType.TACOCAT), kept);
        Player bo = playerWith("Bo", attack, defuse);
        GameState state = twoPlayers(ada, bo);
        TurnEngine engine = engineFor(state);

        PlayResult result = engine.playCard(PlayCommand.triple(0, 1, 2, 1, CardType.NOPE));

        assertEquals(PlayStatus.CONTINUE_TURN, result.getStatus());
        assertEquals(List.of(), result.getRevealedCards());
        assertEquals(List.of(kept), ada.getHand());
        assertEquals(List.of(attack, defuse), bo.getHand());
        assertEquals(3, engine.getSnapshot().getDiscardPileSize());
        assertSame(ada, state.getCurrentPlayer());
    }

    @Test
    void PlayCard_WithDifferentTitles_RejectsWithoutChangingState() {
        Player ada = playerWith("Ada", new Card(CardType.TACOCAT), new Card(CardType.TACOCAT),
                new Card(CardType.SKIP));
        GameState state = twoPlayers(ada, targetWithDefuse());

        assertRejectionPreservesGame(state, PlayCommand.triple(0, 1, 2, 1, CardType.DEFUSE), PlayFailure.INVALID_SELECTION);
    }

    @Test
    void PlayCard_WithThreeSkips_IgnoresSkipAndKeepsTurn() {
        Card defuse = new Card(CardType.DEFUSE);
        Player ada = playerWith("Ada", new Card(CardType.SKIP), new Card(CardType.SKIP),
                new Card(CardType.SKIP));
        Player bo = playerWith("Bo", defuse);
        GameState state = twoPlayers(ada, bo);
        TurnEngine engine = engineFor(state);

        PlayResult result = engine.playCard(PlayCommand.triple(0, 1, 2, 1, CardType.DEFUSE));

        assertEquals(PlayStatus.CONTINUE_TURN, result.getStatus());
        assertEquals(List.of(defuse), ada.getHand());
        assertSame(ada, state.getCurrentPlayer());
        assertEquals(1, engine.getSnapshot().getRemainingTurns());
        assertEquals(3, engine.getSnapshot().getDiscardPileSize());
    }

    @Test
    void PlayCard_WithDuplicateIndex_RejectsWithoutChangingState() {
        GameState state = twoPlayers(threeTacocats(), targetWithDefuse());

        assertRejectionPreservesGame(state, PlayCommand.triple(0, 0, 1, 1, CardType.DEFUSE), PlayFailure.INVALID_SELECTION);
    }

    @Test
    void PlayCard_WithThirdIndexAtHandSize_RejectsWithoutChangingState() {
        GameState state = twoPlayers(threeTacocats(), targetWithDefuse());

        assertRejectionPreservesGame(state, PlayCommand.triple(0, 1, 3, 1, CardType.DEFUSE), PlayFailure.INVALID_HAND_INDEX);
    }

    @Test
    void PlayCard_WithCurrentPlayerAsTarget_RejectsWithoutChangingState() {
        GameState state = twoPlayers(threeTacocats(), targetWithDefuse());

        assertRejectionPreservesGame(state, PlayCommand.triple(0, 1, 2, 0, CardType.DEFUSE), PlayFailure.INVALID_TARGET);
    }

    @Test
    void PlayCard_WithEliminatedTarget_RejectsWithoutChangingState() {
        Player out = playerWith("Bo");
        out.eliminate();
        GameState state = new GameState(List.of(threeTacocats(), out, targetWithDefuse()),
                Deck.fromTopToBottom(List.of(new Card(CardType.SHUFFLE))));

        assertRejectionPreservesGame(state, PlayCommand.triple(0, 1, 2, 1, CardType.DEFUSE), PlayFailure.INVALID_TARGET);
    }

    @Test
    void PlayCard_WithTargetAtSeatCount_RejectsWithoutChangingState() {
        GameState state = twoPlayers(threeTacocats(), targetWithDefuse());

        assertRejectionPreservesGame(state, PlayCommand.triple(0, 1, 2, 2, CardType.DEFUSE), PlayFailure.INVALID_TARGET);
    }

    @Test
    void PlayCard_WithEmptyTargetHand_RejectsWithoutChangingState() {
        GameState state = twoPlayers(threeTacocats(), playerWith("Bo"));

        assertRejectionPreservesGame(state, PlayCommand.triple(0, 1, 2, 1, CardType.DEFUSE), PlayFailure.TARGET_HAND_EMPTY);
    }

    @Test
    void PlayCard_WithTwoNamedCardsAtTarget_TakesOnlyTheFirst() {
        Card firstDefuse = new Card(CardType.DEFUSE);
        Card secondDefuse = new Card(CardType.DEFUSE);
        Player ada = threeTacocats();
        Player bo = playerWith("Bo", firstDefuse, new Card(CardType.ATTACK), secondDefuse);
        TurnEngine engine = engineFor(twoPlayers(ada, bo));

        engine.playCard(PlayCommand.triple(0, 1, 2, 1, CardType.DEFUSE));

        assertEquals(List.of(firstDefuse), ada.getHand());
        assertEquals(2, bo.getHand().size());
        assertSame(secondDefuse, bo.getHand().get(1));
    }

    @Test
    void PlayCard_WithIndicesOutOfOrder_KeepsTheCardsBetweenThem() {
        Card kept = new Card(CardType.SKIP);
        Card last = new Card(CardType.FAVOR);
        Player ada = playerWith("Ada", new Card(CardType.BEARD_CAT), kept,
                new Card(CardType.BEARD_CAT), new Card(CardType.BEARD_CAT), last);
        Player bo = targetWithDefuse();
        TurnEngine engine = engineFor(twoPlayers(ada, bo));

        engine.playCard(PlayCommand.triple(3, 0, 2, 1, CardType.ATTACK));

        assertEquals(CardType.ATTACK, ada.getHand().get(2).getType());
        assertEquals(List.of(kept, last), ada.getHand().subList(0, 2));
        assertEquals(3, engine.getSnapshot().getDiscardPileSize());
        assertEquals(CardType.BEARD_CAT, engine.getSnapshot().getTopDiscard().orElseThrow());
    }

    @Test
    void PlayCard_WithDefusePending_RejectsTriple() {
        Player ada = playerWith("Ada", new Card(CardType.TACOCAT), new Card(CardType.TACOCAT),
                new Card(CardType.TACOCAT), new Card(CardType.DEFUSE));
        Player bo = targetWithDefuse();
        GameState state = new GameState(List.of(ada, bo),
                Deck.fromTopToBottom(List.of(new Card(CardType.EXPLODING_KITTEN))));
        TurnEngine engine = engineFor(state);
        assertEquals(DrawStatus.DEFUSE_POSITION_REQUIRED, engine.draw().getStatus());

        PlayResult result = engine.playCard(PlayCommand.triple(0, 1, 2, 1, CardType.DEFUSE));

        assertEquals(PlayFailure.DEFUSE_RESOLUTION_REQUIRED, result.getFailure());
        assertEquals(4, ada.getHand().size());
        assertEquals(TurnPhase.AWAITING_DEFUSE_POSITION, engine.getPhase());
    }

    @Test
    void PlayCard_AfterGameOver_RejectsTriple() {
        Player ada = playerWith("Ada", new Card(CardType.SKIP));
        Player bo = playerWith("Bo", new Card(CardType.TACOCAT), new Card(CardType.TACOCAT),
                new Card(CardType.TACOCAT));
        GameState state = new GameState(List.of(ada, bo),
                Deck.fromTopToBottom(List.of(new Card(CardType.EXPLODING_KITTEN))));
        TurnEngine engine = engineFor(state);
        engine.draw();

        PlayResult result = engine.playCard(PlayCommand.triple(0, 1, 2, 0, CardType.SKIP));

        assertEquals(PlayFailure.GAME_OVER, result.getFailure());
        assertEquals(3, bo.getHand().size());
        assertEquals(TurnPhase.GAME_OVER, engine.getPhase());
    }

    private static Player playerWith(String name, Card... hand) {
        Player player = new Player(name);
        for (Card card : hand) {
            player.addCard(card);
        }
        return player;
    }

    private static TurnEngine engineFor(GameState state) {
        DiscardPile discard = new DiscardPile();
        return new TurnEngine(state, discard, new ExplodingKittenResolver(discard),
                Map.of(), bound -> 0);
    }

    private static GameState twoPlayers(Player current, Player target) {
        return new GameState(List.of(current, target),
                Deck.fromTopToBottom(List.of(new Card(CardType.SHUFFLE))));
    }

    private static void assertRejectionPreservesGame(
            GameState state, PlayCommand command, PlayFailure expected) {
        List<List<Card>> hands = new ArrayList<>();
        for (Player player : state.getPlayers()) {
            hands.add(List.copyOf(player.getHand()));
        }
        Player current = state.getCurrentPlayer();
        TurnEngine engine = engineFor(state);

        PlayResult result = engine.playCard(command);

        assertEquals(PlayStatus.REJECTED, result.getStatus());
        assertEquals(expected, result.getFailure());
        for (int seat = 0; seat < hands.size(); seat++) {
            assertEquals(hands.get(seat), state.getPlayers().get(seat).getHand());
        }
        assertEquals(0, engine.getSnapshot().getDiscardPileSize());
        assertSame(current, state.getCurrentPlayer());
        assertEquals(TurnPhase.ACTIONS_ALLOWED, engine.getPhase());
    }

    private static Player targetWithDefuse() {
        return playerWith("Bo", new Card(CardType.ATTACK), new Card(CardType.DEFUSE));
    }

    private static Player threeTacocats() {
        return playerWith("Ada", new Card(CardType.TACOCAT), new Card(CardType.TACOCAT),
                new Card(CardType.TACOCAT));
    }
}
