package domain;

import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ShuffleEffectTests {

    @Test
    public void CanPlay_WithNonEmptyDeck_ReturnsTrueWithoutMutation() {
        Card attack = new Card(CardType.ATTACK);
        Card skip = new Card(CardType.SKIP);
        Deck deck = Deck.fromTopToBottom(List.of(attack, skip));
        Player player = playerHolding(new Card(CardType.SHUFFLE));
        List<Card> originalHand = List.copyOf(player.getHand());
        List<Card> originalDeck = deck.peekTop(deck.size());

        boolean canPlay = new ShuffleEffect().canPlay(player, deck);

        assertTrue(canPlay);
        assertEquals(originalHand, player.getHand());
        assertEquals(originalDeck, deck.peekTop(deck.size()));
        assertSame(attack, deck.peekTop(2).get(0));
        assertSame(skip, deck.peekTop(2).get(1));
    }

    @Test
    public void CanPlay_WithEmptyDeck_ReturnsTrueWithoutMutation() {
        Deck deck = Deck.fromTopToBottom(List.of());
        Player player = playerHolding(new Card(CardType.SHUFFLE));
        List<Card> originalHand = List.copyOf(player.getHand());

        boolean canPlay = new ShuffleEffect().canPlay(player, deck);

        assertTrue(canPlay);
        assertEquals(originalHand, player.getHand());
        assertEquals(0, deck.size());
    }

    @Test
    public void CanPlay_WithNullPlayer_ThrowsWithoutChangingDeck() {
        Card attack = new Card(CardType.ATTACK);
        Card skip = new Card(CardType.SKIP);
        Deck deck = Deck.fromTopToBottom(List.of(attack, skip));
        List<Card> originalDeck = deck.peekTop(deck.size());

        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> new ShuffleEffect().canPlay(null, deck)
        );

        assertEquals("Player must not be null.", exception.getMessage());
        assertEquals(originalDeck, deck.peekTop(deck.size()));
    }

    @Test
    public void CanPlay_WithNullDeck_ThrowsWithoutChangingPlayer() {
        Player player = playerHolding(new Card(CardType.SHUFFLE));
        List<Card> originalHand = List.copyOf(player.getHand());

        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> new ShuffleEffect().canPlay(player, null)
        );

        assertEquals("Deck must not be null.", exception.getMessage());
        assertEquals(originalHand, player.getHand());
    }

    @Test
    public void Play_WithEmptyDeck_CompletesWithoutMutation() {
        Deck deck = Deck.fromTopToBottom(List.of());
        Player player = playerHolding(new Card(CardType.SHUFFLE));
        List<Card> originalHand = List.copyOf(player.getHand());

        EffectOutcome outcome = new ShuffleEffect().play(player, deck);

        assertFalse(outcome.endsTurn());
        assertTrue(outcome.getRevealedCards().isEmpty());
        assertEquals(originalHand, player.getHand());
        assertEquals(0, deck.size());
    }

    @Test
    public void Play_WithOneCard_PreservesTheSameCard() {
        Card attack = new Card(CardType.ATTACK);
        Deck deck = Deck.fromTopToBottom(List.of(attack));
        Player player = playerHolding(new Card(CardType.SHUFFLE));
        List<Card> originalHand = List.copyOf(player.getHand());

        EffectOutcome outcome = new ShuffleEffect().play(player, deck);

        assertFalse(outcome.endsTurn());
        assertTrue(outcome.getRevealedCards().isEmpty());
        assertEquals(originalHand, player.getHand());
        assertEquals(1, deck.size());
        assertSame(attack, deck.peekTop(1).get(0));
    }

    @Test
    public void Play_WithTwoCards_UsesTheDeckRandomSource() {
        Card attack = new Card(CardType.ATTACK);
        Card skip = new Card(CardType.SKIP);
        Deck deck = orderedDeckWithZeroRandom(attack, skip);
        Player player = playerHolding(new Card(CardType.SHUFFLE));
        List<Card> originalHand = List.copyOf(player.getHand());

        EffectOutcome outcome = new ShuffleEffect().play(player, deck);

        assertFalse(outcome.endsTurn());
        assertTrue(outcome.getRevealedCards().isEmpty());
        assertEquals(originalHand, player.getHand());
        assertEquals(2, deck.size());
        assertSame(skip, deck.peekTop(2).get(0));
        assertSame(attack, deck.peekTop(2).get(1));
    }

    @Test
    public void Play_WithNullPlayer_ThrowsWithoutChangingDeck() {
        Card attack = new Card(CardType.ATTACK);
        Card skip = new Card(CardType.SKIP);
        Deck deck = orderedDeckWithZeroRandom(attack, skip);
        List<Card> originalDeck = deck.peekTop(deck.size());

        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> new ShuffleEffect().play(null, deck)
        );

        assertEquals("Player must not be null.", exception.getMessage());
        assertEquals(originalDeck, deck.peekTop(deck.size()));
    }

    @Test
    public void Play_WithNullDeck_ThrowsWithoutChangingPlayer() {
        Player player = playerHolding(new Card(CardType.SHUFFLE));
        List<Card> originalHand = List.copyOf(player.getHand());

        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> new ShuffleEffect().play(player, null)
        );

        assertEquals("Deck must not be null.", exception.getMessage());
        assertEquals(originalHand, player.getHand());
    }

    private static Player playerHolding(Card... cards) {
        Player player = new Player("Player 1");
        for (Card card : cards) {
            player.addCard(card);
        }
        return player;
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
