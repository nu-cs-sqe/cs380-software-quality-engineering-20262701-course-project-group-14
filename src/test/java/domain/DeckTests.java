package domain;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;
import java.util.ArrayList;
import java.util.NoSuchElementException;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import java.util.Random;


public class DeckTests {
    private Deck createEmptyDeck() {
        Deck deck = new Deck();
        for (CardType type : CardType.values()) {
            deck.removeCards(type, deck.countOf(type));
        }

        return deck;
    }
    private static class ZeroRandom extends Random {
        private static final long serialVersionUID = 1L;
        @Override
        public int nextInt(int bound) {
            return 0;
        }
    }
    @ParameterizedTest(name = "Deck02: {0} count={1}")
    @CsvSource({
            "EXPLODING_KITTEN, 4",
            "DEFUSE, 6",
            "ATTACK, 4",
            "SKIP, 4",
            "FAVOR, 4",
            "SHUFFLE, 4",
            "SEE_THE_FUTURE, 5",
            "NOPE, 5",
            "TACOCAT, 4",
            "CATTERMELON, 4",
            "HAIRY_POTATO_CAT, 4",
            "BEARD_CAT, 4",
            "RAINBOW_RALPHING_CAT, 4"
    })
    public void Create_NewDeck_CountOfReturnsExpectedCount(
            CardType type, int expected) {
        Deck deck = new Deck();

        assertEquals(expected, deck.countOf(type));
    }

    @Test
    public void Create_NewDeck_SizeReturns56() {
        Deck deck = new Deck();
        assertEquals(56, deck.size());
    }

    @Test
    public void Create_NewDeck_ExcludesOriginalCards() {
        Deck deck = new Deck();

        assertEquals(0, deck.countOf(CardType.SNIFF_TEST));
        assertEquals(56, deck.size());
    }

    // Deck42
    @Test
    public void Create_NewDeck_ExcludesCatTax() {
        Deck deck = new Deck();

        assertEquals(0, deck.countOf(CardType.CAT_TAX));
        assertEquals(56, deck.size());
    }

    @Test
    public void Create_NewDeck_ExcludesTimeReversal() {
        Deck deck = new Deck();

        assertEquals(0, deck.countOf(CardType.TIME_REVERSAL));
        assertEquals(56, deck.size());
    }

    @Test
    public void RemoveCards_WithZero_ReturnsEmptyListAndKeepsDeckUnchanged() {
        Deck deck = new Deck();

        List<Card> removed = deck.removeCards(
                CardType.EXPLODING_KITTEN, 0);

        assertTrue(removed.isEmpty());
        assertEquals(56, deck.size());
        assertEquals(4, deck.countOf(CardType.EXPLODING_KITTEN));
    }

    @Test
    public void RemoveCards_ZeroFromEmptyDeck_ReturnsEmptyList() {
        Deck deck = createEmptyDeck();

        List<Card> removed = deck.removeCards(CardType.DEFUSE, 0);

        assertTrue(removed.isEmpty());
        assertEquals(0, deck.size());
    }

    @Test
    public void RemoveCards_DefuseBehindKittens_SkipsOtherCards() {
        Deck deck = new Deck();

        List<Card> removed = deck.removeCards(CardType.DEFUSE, 1);

        assertEquals(1, removed.size());
        assertEquals(CardType.DEFUSE, removed.get(0).getType());
        assertEquals(55, deck.size());
        assertEquals(4, deck.countOf(CardType.EXPLODING_KITTEN));
    }

    @Test
    public void RemoveCards_WithOne_ReturnsOneMatchingCard() {
        Deck deck = new Deck();
        Deck deck2 = new Deck();

        List<Card> removed = deck.removeCards(
                CardType.EXPLODING_KITTEN, 1
        );
        assertEquals(1, removed.size());
        assertEquals(CardType.EXPLODING_KITTEN, removed.get(0).getType());
        assertEquals(55, deck.size());
        assertEquals(3, deck.countOf(CardType.EXPLODING_KITTEN));

        for (CardType type : CardType.values()) {
            if (type != CardType.EXPLODING_KITTEN) {
                assertEquals(deck2.countOf(type), deck.countOf(type));
            }
        }
    }

    @Test
    public void RemoveCards_WithAllAvailable_ReturnsAllMatchingCards() {
        Deck deck = new Deck();
        Deck originalDeck = new Deck();

        List<Card> removed = deck.removeCards(
                CardType.EXPLODING_KITTEN, 4);

        assertEquals(4, removed.size());

        for (Card card : removed) {
            assertEquals(CardType.EXPLODING_KITTEN, card.getType());
        }

        assertEquals(52, deck.size());
        assertEquals(0, deck.countOf(CardType.EXPLODING_KITTEN));

        for (CardType type : CardType.values()) {
            if (type != CardType.EXPLODING_KITTEN) {
                assertEquals(originalDeck.countOf(type), deck.countOf(type));
            }
        }
    }

    @Test
    public void RemoveCards_WithNegativeCount_ThrowsAndKeepsDeckUnchanged() {
        Deck deck = new Deck();
        Deck originalDeck = new Deck();

        assertThrows(
                IllegalArgumentException.class,
                () -> deck.removeCards(CardType.EXPLODING_KITTEN, -1)
        );

        assertEquals(56, deck.size());

        for (CardType type : CardType.values()) {
            assertEquals(originalDeck.countOf(type), deck.countOf(type));
        }
    }

    @Test
    public void RemoveCards_WithInsufficientCards_ThrowsAndKeepsDeckUnchanged() {
        Deck deck = new Deck();
        Deck originalDeck = new Deck();

        assertThrows(IllegalArgumentException.class,
                () -> deck.removeCards(CardType.EXPLODING_KITTEN, 5)
        );

        assertEquals(56, deck.size());

        for (CardType type : CardType.values()) {
            assertEquals(originalDeck.countOf(type), deck.countOf(type));
        }
    }

    @Test
    public void RemoveCards_WithNoneAvailableAndZeroCount_ReturnsEmptyList() {
        Deck deck = new Deck();
        Deck originalDeck = new Deck();
        deck.removeCards(CardType.EXPLODING_KITTEN, 4);

        List<Card> removed = deck.removeCards(
                CardType.EXPLODING_KITTEN, 0);

        assertTrue(removed.isEmpty());
        assertEquals(52, deck.size());
        assertEquals(0, deck.countOf(CardType.EXPLODING_KITTEN));

        for (CardType type : CardType.values()) {
            if (type != CardType.EXPLODING_KITTEN) {
                assertEquals(originalDeck.countOf(type), deck.countOf(type));
            }
        }
    }

    @Test
    public void RemoveCards_WithNoneAvailableAndOneRequested_Throws() {
        Deck deck = new Deck();
        Deck originalDeck = new Deck();
        deck.removeCards(CardType.EXPLODING_KITTEN, 4);

        assertThrows(
                IllegalArgumentException.class,
                () -> deck.removeCards(CardType.EXPLODING_KITTEN, 1)
        );

        assertEquals(52, deck.size());
        assertEquals(0, deck.countOf(CardType.EXPLODING_KITTEN));

        for (CardType type : CardType.values()) {
            if (type != CardType.EXPLODING_KITTEN) {
                assertEquals(originalDeck.countOf(type), deck.countOf(type));
            }
        }
    }

    @Test
    public void RemoveCards_WithNullType_ThrowsAndKeepsDeckUnchanged() {
        Deck deck = new Deck();
        Deck originalDeck = new Deck();

        assertThrows(NullPointerException.class,
                () -> deck.removeCards(null, 1)
        );

        assertEquals(56, deck.size());

        for (CardType type : CardType.values()) {
            assertEquals(originalDeck.countOf(type), deck.countOf(type));
        }
    }

    @Test
    public void AddCards_WithEmptyList_KeepsDeckUnchanged() {
        Deck deck = new Deck();
        Deck originalDeck = new Deck();
        deck.addCards(List.of());
        assertEquals(56, deck.size());

        for (CardType type : CardType.values()) {
            assertEquals(originalDeck.countOf(type), deck.countOf(type));
        }
    }

    @Test
    public void AddCards_WithOneCard_AddsItToTheDeck() {
        Deck deck = new Deck();
        Deck originalDeck = new Deck();

        List<Card> removed = deck.removeCards(
                CardType.EXPLODING_KITTEN, 4);

        deck.addCards(List.of(removed.get(0)));

        assertEquals(53, deck.size());
        assertEquals(1, deck.countOf(CardType.EXPLODING_KITTEN));

        for (CardType type : CardType.values()) {
            if (type != CardType.EXPLODING_KITTEN) {
                assertEquals(originalDeck.countOf(type), deck.countOf(type));
            }
        }
    }

    @Test
    public void AddCards_WithMultipleCards_RestoresOriginalComposition() {
        Deck deck = new Deck();
        Deck originalDeck = new Deck();

        List<Card> removed = deck.removeCards(
                CardType.EXPLODING_KITTEN, 4);

        deck.addCards(removed);

        assertEquals(56, deck.size());

        for (CardType type : CardType.values()) {
            assertEquals(originalDeck.countOf(type), deck.countOf(type));
        }
    }

    @Test
    public void AddCards_ToEmptyDeck_AddsOneCard() {
        Deck deck = new Deck();

        for (CardType type : CardType.values()) {
            deck.removeCards(type, deck.countOf(type));
        }
        assertEquals(0, deck.size());

        deck.addCards(List.of(new Card(CardType.DEFUSE)));

        assertEquals(1, deck.size());

        for (CardType type : CardType.values()) {
            int expected = type == CardType.DEFUSE ? 1 : 0;
            assertEquals(expected, deck.countOf(type));
        }
    }

    @Test
    public void AddCards_WithNullList_ThrowsAndKeepsDeckUnchanged() {
        Deck deck = new Deck();
        Deck originalDeck = new Deck();

        assertThrows(
                NullPointerException.class,
                () -> deck.addCards(null)
        );

        assertEquals(56, deck.size());

        for (CardType type : CardType.values()) {
            assertEquals(originalDeck.countOf(type), deck.countOf(type));
        }
    }
    @Test
    public void AddCards_WithNullElement_ThrowsAndKeepsDeckUnchanged() {
        Deck deck = new Deck();
        Deck originalDeck = new Deck();

        List<Card> supplied = new ArrayList<>();
        supplied.add(new Card(CardType.DEFUSE));
        supplied.add(null);

        assertThrows(
                NullPointerException.class,
                () -> deck.addCards(supplied)
        );

        assertEquals(56, deck.size());

        for (CardType type : CardType.values()) {
            assertEquals(originalDeck.countOf(type), deck.countOf(type));
        }
    }
    @Test
    public void AddCards_WhenSourceListIsCleared_KeepsDeckUnchanged() {
        Deck deck = new Deck();
        Deck originalDeck = new Deck();

        List<Card> removed = deck.removeCards(
                CardType.EXPLODING_KITTEN, 4);

        deck.addCards(removed);
        removed.clear();

        assertEquals(56, deck.size());

        for (CardType type : CardType.values()) {
            assertEquals(originalDeck.countOf(type), deck.countOf(type));
        }
    }

    @Test
    public void DrawCard_FromEmptyDeck_ThrowsNoSuchElementException() {
        Deck deck = createEmptyDeck();

        assertThrows(NoSuchElementException.class, () -> deck.drawCard());

        assertEquals(0, deck.size());

        for (CardType type : CardType.values()) {
            assertEquals(0, deck.countOf(type));
        }
    }

    @Test
    public void DrawCard_FromSingleCardDeck_ReturnsAndRemovesThatCard() {
        Deck deck = createEmptyDeck();
        Card card = new Card(CardType.DEFUSE);
        deck.addCards(List.of(card));

        Card drawn = deck.drawCard();

        assertSame(card, drawn);
        assertEquals(0, deck.size());

        for (CardType type : CardType.values()) {
            assertEquals(0, deck.countOf(type));
        }
    }
    @Test
    public void DrawCard_FromTwoCardDeck_ReturnsCardsInOrder() {
        Deck deck = createEmptyDeck();
        Card first = new Card(CardType.ATTACK);
        Card second = new Card(CardType.SKIP);
        deck.addCards(List.of(first, second));

        assertSame(first, deck.drawCard());
        assertEquals(1, deck.size());
        assertEquals(0, deck.countOf(CardType.ATTACK));
        assertEquals(1, deck.countOf(CardType.SKIP));

        assertSame(second, deck.drawCard());
        assertEquals(0, deck.size());
        assertEquals(0, deck.countOf(CardType.SKIP));
    }
    @Test
    public void DrawCard_FromNewDeck_UpdatesSizeAndTypeCounts() {
        Deck deck = new Deck();
        Deck originalDeck = new Deck();

        Card drawn = deck.drawCard();

        assertNotNull(drawn);
        assertEquals(55, deck.size());

        for (CardType type : CardType.values()) {
            int expected = originalDeck.countOf(type);
            if (type == drawn.getType()) {
                expected--;
            }
            assertEquals(expected, deck.countOf(type));
        }
    }

    @Test
    public void Shuffle_WithEmptyDeck_KeepsDeckEmpty() {
        Deck deck = createEmptyDeck();
        deck.shuffle();
        assertEquals(0, deck.size());
    }

    @Test
    public void Shuffle_WithOneCard_PreservesThatCard() {
        Deck deck = createEmptyDeck();
        Card card = new Card(CardType.DEFUSE);
        deck.addCards(List.of(card));

        deck.shuffle();

        assertEquals(1, deck.size());
        assertEquals(1, deck.countOf(CardType.DEFUSE));
        assertSame(card, deck.drawCard());
        assertEquals(0, deck.size());
    }

    @Test
    public void Shuffle_WithControlledRandom_ReordersTwoCards() {
        Deck deck = new Deck(new ZeroRandom());

        for (CardType type : CardType.values()) {
            deck.removeCards(type, deck.countOf(type));
        }

        Card first = new Card(CardType.ATTACK);
        Card second = new Card(CardType.SKIP);
        deck.addCards(List.of(first, second));

        deck.shuffle();

        assertEquals(2, deck.size());
        assertSame(second, deck.drawCard());
        assertSame(first, deck.drawCard());
        assertEquals(0, deck.size());
    }

    @Test
    public void Shuffle_WithFullDeck_PreservesCompositionAndCardObjects() {
        Deck deck = new Deck();
        Deck originalDeck = new Deck();

        List<Card> before = new ArrayList<>();
        while (deck.size() > 0) {
            before.add(deck.drawCard());
        }
        deck.addCards(before);

        deck.shuffle();

        assertEquals(56, deck.size());

        for (CardType type : CardType.values()) {
            assertEquals(originalDeck.countOf(type), deck.countOf(type));
        }

        List<Card> after = new ArrayList<>();
        while (deck.size() > 0) {
            after.add(deck.drawCard());
        }

        assertEquals(56, after.size());

        for (Card expected : before) {
            long occurrences = after.stream()
                    .filter(actual -> actual == expected)
                    .count();

            assertEquals(1L, occurrences);
        }
    }
    @Test
    public void Create_WithNullRandom_ThrowsNullPointerException() {
        assertThrows(
                NullPointerException.class,
                () -> new Deck(null)
        );
    }

    @Test
    public void CountOf_WithNullType_ThrowsAndKeepsDeckUnchanged() {
        Deck deck = new Deck();
        Deck originalDeck = new Deck();

        assertThrows(
                NullPointerException.class,
                () -> deck.countOf(null)
        );

        assertEquals(56, deck.size());

        for (CardType type : CardType.values()) {
            assertEquals(originalDeck.countOf(type), deck.countOf(type));
        }
    }
}
