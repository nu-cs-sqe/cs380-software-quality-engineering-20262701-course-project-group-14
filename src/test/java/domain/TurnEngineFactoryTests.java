package domain;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class TurnEngineFactoryTests {

    @Test
    public void Create_WithNullState_ThrowsNullPointerException() {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> TurnEngineFactory.create(null)
        );

        assertEquals(
                "Game state must not be null.",
                exception.getMessage()
        );
    }

    @Test
    public void Create_WithAttack_PassesTurnAfterTwoDraws() {
        Player first = new Player("Player 1");
        Player second = new Player("Player 2");
        first.addCard(new Card(CardType.ATTACK));
        Deck deck = emptyDeck();
        Card skip = new Card(CardType.SKIP);
        Card favor = new Card(CardType.FAVOR);
        deck.addCards(List.of(skip, favor));
        GameState state = new GameState(List.of(first, second), deck);
        TurnActions actions = TurnEngineFactory.create(state);

        PlayResult playResult = actions.playCard(0);

        assertEquals(PlayStatus.TURN_ENDED, playResult.getStatus());
        assertEquals(0, first.getHand().size());
        assertSame(second, state.getCurrentPlayer());
        assertEquals(1, actions.getSnapshot().getDiscardPileSize());
        assertEquals(2, actions.getSnapshot().getRemainingTurns());

        DrawResult firstDraw = actions.draw();

        assertEquals(DrawStatus.NORMAL_CARD_DRAWN, firstDraw.getStatus());
        assertSame(second, state.getCurrentPlayer());
        assertEquals(1, actions.getSnapshot().getRemainingTurns());

        DrawResult secondDraw = actions.draw();

        assertEquals(DrawStatus.NORMAL_CARD_DRAWN, secondDraw.getStatus());
        assertSame(first, state.getCurrentPlayer());
        assertEquals(1, actions.getSnapshot().getRemainingTurns());
        assertEquals(List.of(skip, favor), second.getHand());
    }

    @Test
    public void Create_WithSkip_RegistersEffectAndEndsTurn() {
        Player first = new Player("Player 1");
        Player second = new Player("Player 2");
        first.addCard(new Card(CardType.SKIP));
        GameState state = new GameState(
                List.of(first, second),
                emptyDeck()
        );
        TurnActions actions = TurnEngineFactory.create(state);

        PlayResult result = actions.playCard(0);

        assertEquals(PlayStatus.TURN_ENDED, result.getStatus());
        assertEquals(0, first.getHand().size());
        assertSame(second, state.getCurrentPlayer());
        assertEquals(1, actions.getSnapshot().getDiscardPileSize());
    }

    @Test
    public void Create_WithSniffTest_MovesKittenToBottomAndKeepsTurn() {
        Player first = new Player("Player 1");
        Player second = new Player("Player 2");
        first.addCard(new Card(CardType.SNIFF_TEST));
        Card kitten = new Card(CardType.EXPLODING_KITTEN);
        Card skip = new Card(CardType.SKIP);
        Deck deck = Deck.fromTopToBottom(List.of(kitten, skip));
        GameState state = new GameState(List.of(first, second), deck);
        TurnActions actions = TurnEngineFactory.create(state);

        PlayResult playResult = actions.playCard(0);

        assertEquals(PlayStatus.CONTINUE_TURN, playResult.getStatus());
        assertEquals(List.of(CardType.EXPLODING_KITTEN), playResult.getRevealedCards());
        assertEquals(0, first.getHand().size());
        assertEquals(1, actions.getSnapshot().getDiscardPileSize());
        assertSame(first, state.getCurrentPlayer());

        DrawResult draw = actions.draw();

        assertEquals(DrawStatus.NORMAL_CARD_DRAWN, draw.getStatus());
        assertEquals(List.of(skip), first.getHand());
        assertSame(second, state.getCurrentPlayer());
        assertEquals(1, deck.size());
        assertSame(kitten, deck.drawCard());
    }

    @Test
    public void Create_WithSniffTestAndEmptyDeck_RejectsWithoutPlaying() {
        Player first = new Player("Player 1");
        Player second = new Player("Player 2");
        Card sniffTest = new Card(CardType.SNIFF_TEST);
        first.addCard(sniffTest);
        GameState state = new GameState(List.of(first, second), emptyDeck());
        TurnActions actions = TurnEngineFactory.create(state);

        PlayResult result = actions.playCard(0);

        assertEquals(PlayStatus.REJECTED, result.getStatus());
        assertEquals(PlayFailure.PRECONDITION_NOT_MET, result.getFailure());
        assertEquals(List.of(sniffTest), first.getHand());
        assertEquals(0, actions.getSnapshot().getDiscardPileSize());
        assertSame(first, state.getCurrentPlayer());
    }

    @Test
    public void Create_WithSeeTheFuture_RevealsTopThreeAndKeepsTurn() {
        Player first = new Player("Player 1");
        Player second = new Player("Player 2");
        first.addCard(new Card(CardType.SEE_THE_FUTURE));

        Card skip = new Card(CardType.SKIP);
        Card favor = new Card(CardType.FAVOR);
        Card shuffle = new Card(CardType.SHUFFLE);
        Card attack = new Card(CardType.ATTACK);
        Deck deck = Deck.fromTopToBottom(
                List.of(skip, favor, shuffle, attack)
        );
        GameState state = new GameState(List.of(first, second), deck);
        TurnActions actions = TurnEngineFactory.create(state);

        PlayResult result = actions.playCard(0);

        assertEquals(PlayStatus.CONTINUE_TURN, result.getStatus());
        assertEquals(
                List.of(CardType.SKIP, CardType.FAVOR, CardType.SHUFFLE),
                result.getRevealedCards()
        );
        assertEquals(0, first.getHand().size());
        assertEquals(1, actions.getSnapshot().getDiscardPileSize());
        assertSame(first, state.getCurrentPlayer());
        assertEquals(4, deck.size());
        assertEquals(
                List.of(skip, favor, shuffle, attack),
                deck.peekTop(4)
        );
    }

    @Test
    public void Create_WithSeeTheFutureAndEmptyDeck_RevealsNothingAndKeepsTurn() {
        Player first = new Player("Player 1");
        Player second = new Player("Player 2");
        first.addCard(new Card(CardType.SEE_THE_FUTURE));
        Deck deck = emptyDeck();
        GameState state = new GameState(List.of(first, second), deck);
        TurnActions actions = TurnEngineFactory.create(state);

        PlayResult result = actions.playCard(0);

        assertEquals(PlayStatus.CONTINUE_TURN, result.getStatus());
        assertEquals(List.of(), result.getRevealedCards());
        assertEquals(0, first.getHand().size());
        assertEquals(1, actions.getSnapshot().getDiscardPileSize());
        assertSame(first, state.getCurrentPlayer());
        assertEquals(0, deck.size());
    }

    @Test
    public void Create_WithShuffle_ReordersDeckAndKeepsTurn() {
        Player first = new Player("Player 1");
        Player second = new Player("Player 2");
        first.addCard(new Card(CardType.SHUFFLE));

        Card attack = new Card(CardType.ATTACK);
        Card skip = new Card(CardType.SKIP);
        Card favor = new Card(CardType.FAVOR);
        Card seeTheFuture = new Card(CardType.SEE_THE_FUTURE);
        Deck deck = orderedDeckWithZeroRandom(
                attack,
                skip,
                favor,
                seeTheFuture
        );
        GameState state = new GameState(List.of(first, second), deck);
        TurnActions actions = TurnEngineFactory.create(state);

        PlayResult result = actions.playCard(0);

        assertEquals(PlayStatus.CONTINUE_TURN, result.getStatus());
        assertEquals(List.of(), result.getRevealedCards());
        assertEquals(0, first.getHand().size());
        assertEquals(1, actions.getSnapshot().getDiscardPileSize());
        assertSame(first, state.getCurrentPlayer());
        assertEquals(4, deck.size());

        // With zero chosen at each shuffle step, the original top card moves to the bottom.
        assertEquals(
                List.of(skip, favor, seeTheFuture, attack),
                deck.peekTop(4)
        );
    }

    @Test
    public void Create_WithShuffleAndEmptyDeck_PreservesEmptyDeckAndKeepsTurn() {
        Player first = new Player("Player 1");
        Player second = new Player("Player 2");
        first.addCard(new Card(CardType.SHUFFLE));
        Deck deck = emptyDeck();
        GameState state = new GameState(List.of(first, second), deck);
        TurnActions actions = TurnEngineFactory.create(state);

        PlayResult result = actions.playCard(0);

        assertEquals(PlayStatus.CONTINUE_TURN, result.getStatus());
        assertEquals(List.of(), result.getRevealedCards());
        assertEquals(0, first.getHand().size());
        assertEquals(1, actions.getSnapshot().getDiscardPileSize());
        assertSame(first, state.getCurrentPlayer());
        assertEquals(0, deck.size());
    }

    @Test
    public void Create_WithTimeReversal_ReversesTopThreeAndKeepsTurn() {
        Player first = new Player("Player 1");
        Player second = new Player("Player 2");
        first.addCard(new Card(CardType.TIME_REVERSAL));

        Card attack = new Card(CardType.ATTACK);
        Card skip = new Card(CardType.SKIP);
        Card favor = new Card(CardType.FAVOR);
        Card defuse = new Card(CardType.DEFUSE);
        Deck deck = Deck.fromTopToBottom(
                List.of(attack, skip, favor, defuse)
        );
        GameState state = new GameState(List.of(first, second), deck);
        TurnActions actions = TurnEngineFactory.create(state);

        PlayResult result = actions.playCard(0);

        assertEquals(PlayStatus.CONTINUE_TURN, result.getStatus());
        assertEquals(
                List.of(CardType.FAVOR, CardType.SKIP, CardType.ATTACK),
                result.getRevealedCards()
        );
        assertEquals(0, first.getHand().size());
        assertEquals(1, actions.getSnapshot().getDiscardPileSize());
        assertSame(first, state.getCurrentPlayer());
        assertEquals(
                List.of(favor, skip, attack, defuse),
                deck.peekTop(4)
        );
    }

    @Test
    public void Create_WithTimeReversalAndEmptyDeck_RevealsNothingAndKeepsTurn() {
        Player first = new Player("Player 1");
        Player second = new Player("Player 2");
        first.addCard(new Card(CardType.TIME_REVERSAL));
        Deck deck = emptyDeck();
        GameState state = new GameState(List.of(first, second), deck);
        TurnActions actions = TurnEngineFactory.create(state);

        PlayResult result = actions.playCard(0);

        assertEquals(PlayStatus.CONTINUE_TURN, result.getStatus());
        assertEquals(List.of(), result.getRevealedCards());
        assertEquals(0, first.getHand().size());
        assertEquals(1, actions.getSnapshot().getDiscardPileSize());
        assertSame(first, state.getCurrentPlayer());
        assertEquals(0, deck.size());
    }

    @Test
    public void Create_WithRandomAndNullState_RejectsState() {
        NullPointerException exception = assertThrows(NullPointerException.class,
                () -> TurnEngineFactory.create(null, bound -> 0));
        assertEquals("Game state must not be null.", exception.getMessage());
    }

    @Test
    public void Create_WithNullRandom_RejectsRandom() {
        GameState state = new GameState(List.of(new Player("Player 1")), emptyDeck());
        NullPointerException exception = assertThrows(NullPointerException.class,
                () -> TurnEngineFactory.create(state, null));
        assertEquals("Random source must not be null.", exception.getMessage());
    }

    @Test
    public void Create_WithCatTax_TakesRandomCardFromPlayerWithMostCards() {
        Player first = playerWith("Player 1", CardType.CAT_TAX, CardType.SKIP);
        Player second = playerWith("Player 2", CardType.ATTACK, CardType.DEFUSE, CardType.SHUFFLE);
        Player third = playerWith("Player 3", CardType.FAVOR);
        GameState state = new GameState(List.of(first, second, third), emptyDeck());
        TurnActions actions = TurnEngineFactory.create(state, bound -> 1);

        PlayResult result = actions.playCard(0);

        assertEquals(PlayStatus.CONTINUE_TURN, result.getStatus());
        assertEquals(List.of(CardType.DEFUSE), result.getRevealedCards());
        assertEquals(List.of(CardType.SKIP, CardType.DEFUSE), typesOf(first));
        assertEquals(List.of(CardType.ATTACK, CardType.SHUFFLE), typesOf(second));
        assertEquals(List.of(CardType.FAVOR), typesOf(third));
        assertEquals(1, actions.getSnapshot().getDiscardPileSize());
        assertSame(first, state.getCurrentPlayer());
    }

    @Test
    public void Create_WithCatTaxAndNoRicherPlayer_RejectsAndKeepsHands() {
        Player first = playerWith("Player 1", CardType.CAT_TAX, CardType.SKIP);
        Player second = playerWith("Player 2", CardType.ATTACK);
        GameState state = new GameState(List.of(first, second), emptyDeck());
        TurnActions actions = TurnEngineFactory.create(state, bound -> 0);

        PlayResult result = actions.playCard(0);

        assertEquals(PlayStatus.REJECTED, result.getStatus());
        assertEquals(PlayFailure.PRECONDITION_NOT_MET, result.getFailure());
        assertEquals(List.of(CardType.CAT_TAX, CardType.SKIP), typesOf(first));
        assertEquals(List.of(CardType.ATTACK), typesOf(second));
        assertEquals(0, actions.getSnapshot().getDiscardPileSize());
        assertSame(first, state.getCurrentPlayer());
    }

    private static Player playerWith(String name, CardType... types) {
        Player player = new Player(name);
        for (CardType type : types) {
            player.addCard(new Card(type));
        }
        return player;
    }

    private static List<CardType> typesOf(Player player) {
        List<CardType> types = new ArrayList<>();
        for (Card card : player.getHand()) {
            types.add(card.getType());
        }
        return types;
    }

    private static Deck emptyDeck() {
        Deck deck = new Deck();
        for (CardType type : CardType.values()) {
            deck.removeCards(type, deck.countOf(type));
        }
        return deck;
    }

    private static Deck orderedDeckWithZeroRandom(Card... cards) {
        Deck deck = new Deck(new ZeroRandom());
        for (CardType type : CardType.values()) {
            deck.removeCards(type, deck.countOf(type));
        }
        deck.addCards(List.of(cards));
        return deck;
    }

    private static final class ZeroRandom extends Random {
        private static final long serialVersionUID = 1L;

        @Override
        public int nextInt(int bound) {
            return 0;
        }
    }
}
