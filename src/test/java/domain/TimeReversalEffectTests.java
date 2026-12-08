package domain;

import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertSame;

public class TimeReversalEffectTests {

    @Test
    public void CanPlay_WithNonEmptyDeck_ReturnsTrueWithoutMutation() {
        Card attack = new Card(CardType.ATTACK);
        Card skip = new Card(CardType.SKIP);
        Deck deck = Deck.fromTopToBottom(List.of(attack, skip));
        Player player = playerHolding(new Card(CardType.TIME_REVERSAL));
        List<Card> originalHand = List.copyOf(player.getHand());
        List<Card> originalDeck = deck.peekTop(deck.size());

        boolean result = new TimeReversalEffect().canPlay(player, deck);

        assertTrue(result);
        assertEquals(originalHand, player.getHand());
        assertEquals(originalDeck, deck.peekTop(deck.size()));
    }

    @Test
    public void CanPlay_WithEmptyDeck_ReturnsTrueWithoutMutation() {
        Deck deck = Deck.fromTopToBottom(List.of());
        Player player = playerHolding(new Card(CardType.TIME_REVERSAL));
        List<Card> originalHand = List.copyOf(player.getHand());

        boolean result = new TimeReversalEffect().canPlay(player, deck);

        assertTrue(result);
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
                () -> new TimeReversalEffect().canPlay(null, deck)
        );

        assertEquals("Player must not be null.", exception.getMessage());
        assertEquals(originalDeck, deck.peekTop(deck.size()));
    }

    @Test
    public void CanPlay_WithNullDeck_ThrowsWithoutChangingPlayer() {
        Player player = playerHolding(new Card(CardType.TIME_REVERSAL));
        List<Card> originalHand = List.copyOf(player.getHand());

        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> new TimeReversalEffect().canPlay(player, null)
        );

        assertEquals("Deck must not be null.", exception.getMessage());
        assertEquals(originalHand, player.getHand());
    }

    @Test
    public void Play_WithFourCards_ReversesTopThreeAndRevealsNewOrder() {
        Card attack = new Card(CardType.ATTACK);
        Card skip = new Card(CardType.SKIP);
        Card favor = new Card(CardType.FAVOR);
        Card defuse = new Card(CardType.DEFUSE);
        Deck deck = Deck.fromTopToBottom(
                List.of(attack, skip, favor, defuse)
        );
        Player player = playerHolding(new Card(CardType.TIME_REVERSAL));
        List<Card> originalHand = List.copyOf(player.getHand());

        EffectOutcome outcome = new TimeReversalEffect().play(player, deck);

        assertFalse(outcome.endsTurn());
        assertEquals(
                List.of(CardType.FAVOR, CardType.SKIP, CardType.ATTACK),
                outcome.getRevealedCards()
        );
        assertEquals(
                List.of(favor, skip, attack, defuse),
                deck.peekTop(4)
        );
        assertEquals(originalHand, player.getHand());
        assertEquals(4, deck.size());
    }

    @Test
    public void Play_WithTwoCards_ReversesAndRevealsBothCards() {
        Card attack = new Card(CardType.ATTACK);
        Card skip = new Card(CardType.SKIP);
        Deck deck = Deck.fromTopToBottom(List.of(attack, skip));
        Player player = playerHolding(new Card(CardType.TIME_REVERSAL));
        List<Card> originalHand = List.copyOf(player.getHand());

        EffectOutcome outcome = new TimeReversalEffect().play(player, deck);

        assertFalse(outcome.endsTurn());
        assertEquals(
                List.of(CardType.SKIP, CardType.ATTACK),
                outcome.getRevealedCards()
        );
        assertEquals(List.of(skip, attack), deck.peekTop(2));
        assertEquals(originalHand, player.getHand());
        assertEquals(2, deck.size());
    }

    @Test
    public void Play_WithOneCard_PreservesAndRevealsTheCard() {
        Card attack = new Card(CardType.ATTACK);
        Deck deck = Deck.fromTopToBottom(List.of(attack));
        Player player = playerHolding(new Card(CardType.TIME_REVERSAL));
        List<Card> originalHand = List.copyOf(player.getHand());

        EffectOutcome outcome = new TimeReversalEffect().play(player, deck);

        assertFalse(outcome.endsTurn());
        assertEquals(
                List.of(CardType.ATTACK),
                outcome.getRevealedCards()
        );
        assertEquals(1, deck.size());
        assertSame(attack, deck.peekTop(1).get(0));
        assertEquals(originalHand, player.getHand());
    }

    @Test
    public void Play_WithEmptyDeck_RevealsNothingAndPreservesDeck() {
        Deck deck = Deck.fromTopToBottom(List.of());
        Player player = playerHolding(new Card(CardType.TIME_REVERSAL));
        List<Card> originalHand = List.copyOf(player.getHand());

        EffectOutcome outcome = new TimeReversalEffect().play(player, deck);

        assertFalse(outcome.endsTurn());
        assertEquals(List.of(), outcome.getRevealedCards());
        assertEquals(0, deck.size());
        assertEquals(originalHand, player.getHand());
    }

    @Test
    public void Play_WithNullPlayer_ThrowsWithoutChangingDeck() {
        Card attack = new Card(CardType.ATTACK);
        Card skip = new Card(CardType.SKIP);
        Card favor = new Card(CardType.FAVOR);
        Deck deck = Deck.fromTopToBottom(List.of(attack, skip, favor));
        List<Card> originalDeck = deck.peekTop(deck.size());

        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> new TimeReversalEffect().play(null, deck)
        );

        assertEquals("Player must not be null.", exception.getMessage());
        assertEquals(originalDeck, deck.peekTop(deck.size()));
    }

    @Test
    public void Play_WithNullDeck_ThrowsWithoutChangingPlayer() {
        Player player = playerHolding(new Card(CardType.TIME_REVERSAL));
        List<Card> originalHand = List.copyOf(player.getHand());

        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> new TimeReversalEffect().play(player, null)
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
}
