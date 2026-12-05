package domain;

import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class DeckReversalTests {

    @Test
    public void ReverseTop_WithNegativeCount_ThrowsWithoutMutation() {
        Card attack = new Card(CardType.ATTACK);
        Card skip = new Card(CardType.SKIP);
        Card favor = new Card(CardType.FAVOR);
        Deck deck = Deck.fromTopToBottom(List.of(attack, skip, favor));
        List<Card> originalOrder = deck.peekTop(deck.size());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> deck.reverseTop(-1)
        );

        assertEquals("Count must not be negative", exception.getMessage());
        assertEquals(originalOrder, deck.peekTop(deck.size()));
        assertEquals(3, deck.size());
    }

    @Test
    public void ReverseTop_WithZeroCount_PreservesDeck() {
        Card attack = new Card(CardType.ATTACK);
        Card skip = new Card(CardType.SKIP);
        Card favor = new Card(CardType.FAVOR);
        Deck deck = Deck.fromTopToBottom(List.of(attack, skip, favor));

        deck.reverseTop(0);

        assertEquals(List.of(attack, skip, favor), deck.peekTop(3));
        assertEquals(3, deck.size());
    }

    @Test
    public void ReverseTop_WithOneCount_PreservesDeck() {
        Card attack = new Card(CardType.ATTACK);
        Card skip = new Card(CardType.SKIP);
        Card favor = new Card(CardType.FAVOR);
        Deck deck = Deck.fromTopToBottom(List.of(attack, skip, favor));

        deck.reverseTop(1);

        assertEquals(List.of(attack, skip, favor), deck.peekTop(3));
        assertEquals(3, deck.size());
    }

    @Test
    public void ReverseTop_WithTwoCount_ReversesTopTwoCards() {
        Card attack = new Card(CardType.ATTACK);
        Card skip = new Card(CardType.SKIP);
        Card favor = new Card(CardType.FAVOR);
        Deck deck = Deck.fromTopToBottom(List.of(attack, skip, favor));

        deck.reverseTop(2);

        assertEquals(List.of(skip, attack, favor), deck.peekTop(3));
        assertEquals(3, deck.size());
    }

    @Test
    public void ReverseTop_WithCountEqualToSize_ReversesEntireDeck() {
        Card attack = new Card(CardType.ATTACK);
        Card skip = new Card(CardType.SKIP);
        Card favor = new Card(CardType.FAVOR);
        Deck deck = Deck.fromTopToBottom(List.of(attack, skip, favor));

        deck.reverseTop(3);

        assertEquals(List.of(favor, skip, attack), deck.peekTop(3));
        assertEquals(3, deck.size());
    }

    @Test
    public void ReverseTop_WithCountAboveSize_ReversesAllAvailableCards() {
        Card attack = new Card(CardType.ATTACK);
        Card skip = new Card(CardType.SKIP);
        Card favor = new Card(CardType.FAVOR);
        Deck deck = Deck.fromTopToBottom(List.of(attack, skip, favor));

        deck.reverseTop(4);

        assertEquals(List.of(favor, skip, attack), deck.peekTop(3));
        assertEquals(3, deck.size());
    }

    @Test
    public void ReverseTop_WithEmptyDeck_CompletesWithoutMutation() {
        Deck deck = Deck.fromTopToBottom(List.of());

        deck.reverseTop(3);

        assertEquals(List.of(), deck.peekTop(3));
        assertEquals(0, deck.size());
    }
}
