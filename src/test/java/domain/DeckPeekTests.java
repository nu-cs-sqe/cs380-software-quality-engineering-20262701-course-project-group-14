package domain;

import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DeckPeekTests {
    @Test
    void rejectsNegativeCountWithoutChangingDeck() {
        Card skip = new Card(CardType.SKIP);
        Card attack = new Card(CardType.ATTACK);
        Card defuse = new Card(CardType.DEFUSE);
        Deck deck = Deck.fromTopToBottom(List.of(skip, attack, defuse));

        assertThrows(IllegalArgumentException.class,
                () -> deck.peekTop(-1));

        assertEquals(3, deck.size());
        assertSame(skip, deck.drawCard());
        assertSame(attack, deck.drawCard());
        assertSame(defuse, deck.drawCard());
    }

    @Test
    void returnsAnEmptyListForZeroCountWithoutChangingDeck() {
        Card skip = new Card(CardType.SKIP);
        Card attack = new Card(CardType.ATTACK);
        Card defuse = new Card(CardType.DEFUSE);
        Deck deck = Deck.fromTopToBottom(List.of(skip, attack, defuse));

        List<Card> revealedCards = deck.peekTop(0);

        assertTrue(revealedCards.isEmpty());
        assertEquals(3, deck.size());
        assertSame(skip, deck.drawCard());
        assertSame(attack, deck.drawCard());
        assertSame(defuse, deck.drawCard());
    }

    @Test
    void returnsTheTopCardWithoutChangingDeck() {
        Card skip = new Card(CardType.SKIP);
        Card attack = new Card(CardType.ATTACK);
        Card defuse = new Card(CardType.DEFUSE);
        Deck deck = Deck.fromTopToBottom(List.of(skip, attack, defuse));

        List<Card> revealedCards = deck.peekTop(1);

        assertEquals(1, revealedCards.size());
        assertSame(skip, revealedCards.get(0));
        assertEquals(3, deck.size());
        assertSame(skip, deck.drawCard());
        assertSame(attack, deck.drawCard());
        assertSame(defuse, deck.drawCard());
    }

    @Test
    void returnsAllCardsInOrderWithoutChangingDeck() {
        Card skip = new Card(CardType.SKIP);
        Card attack = new Card(CardType.ATTACK);
        Card defuse = new Card(CardType.DEFUSE);
        Deck deck = Deck.fromTopToBottom(List.of(skip, attack, defuse));

        List<Card> revealedCards = deck.peekTop(3);

        assertEquals(List.of(skip, attack, defuse), revealedCards);
        assertEquals(3, deck.size());
        assertSame(skip, deck.drawCard());
        assertSame(attack, deck.drawCard());
        assertSame(defuse, deck.drawCard());
    }

    @Test
    void returnsAvailableCardsWhenCountExceedsDeckSize() {
        Card skip = new Card(CardType.SKIP);
        Card attack = new Card(CardType.ATTACK);
        Card defuse = new Card(CardType.DEFUSE);
        Deck deck = Deck.fromTopToBottom(List.of(skip, attack, defuse));

        List<Card> revealedCards = deck.peekTop(4);

        assertEquals(List.of(skip, attack, defuse), revealedCards);
        assertEquals(3, deck.size());
        assertSame(skip, deck.drawCard());
        assertSame(attack, deck.drawCard());
        assertSame(defuse, deck.drawCard());
    }
    @Test
    void returnsAnEmptyListWhenDeckIsEmpty() {
        Deck deck = Deck.fromTopToBottom(List.of());

        List<Card> revealedCards = deck.peekTop(1);

        assertTrue(revealedCards.isEmpty());
        assertEquals(0, deck.size());
    }
    @Test
    void returnsAnUnmodifiableListWithoutChangingDeck() {
        Card skip = new Card(CardType.SKIP);
        Card attack = new Card(CardType.ATTACK);
        Card defuse = new Card(CardType.DEFUSE);
        Deck deck = Deck.fromTopToBottom(List.of(skip, attack, defuse));

        List<Card> revealedCards = deck.peekTop(1);

        assertThrows(UnsupportedOperationException.class,
                () -> revealedCards.set(0, defuse));

        assertEquals(List.of(skip), revealedCards);
        assertEquals(3, deck.size());
        assertSame(skip, deck.drawCard());
        assertSame(attack, deck.drawCard());
        assertSame(defuse, deck.drawCard());
    }
    @Test
    void preservesTheRevealedSnapshotAfterDrawing() {
        Card skip = new Card(CardType.SKIP);
        Card attack = new Card(CardType.ATTACK);
        Card defuse = new Card(CardType.DEFUSE);
        Deck deck = Deck.fromTopToBottom(List.of(skip, attack, defuse));

        List<Card> revealedCards = deck.peekTop(2);
        Card drawnCard = deck.drawCard();

        assertSame(skip, drawnCard);
        assertEquals(List.of(skip, attack), revealedCards);
        assertEquals(2, deck.size());
        assertSame(attack, deck.drawCard());
        assertSame(defuse, deck.drawCard());
    }
}
