package domain;

import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class SeeTheFutureEffectTests {

    @Test
    public void CanPlay_WithNonEmptyDeck_ReturnsTrueWithoutMutation() {
        Card skip = new Card(CardType.SKIP);
        Deck deck = Deck.fromTopToBottom(List.of(skip));
        Player player = playerHolding(new Card(CardType.SEE_THE_FUTURE));
        List<Card> originalHand = List.copyOf(player.getHand());

        boolean canPlay = new SeeTheFutureEffect().canPlay(player, deck);

        assertTrue(canPlay);
        assertEquals(originalHand, player.getHand());
        assertEquals(1, deck.size());
        assertSame(skip, deck.peekTop(1).get(0));
    }

    @Test
    public void CanPlay_WithEmptyDeck_ReturnsTrueWithoutMutation() {
        Deck deck = Deck.fromTopToBottom(List.of());
        Player player = playerHolding(new Card(CardType.SEE_THE_FUTURE));
        List<Card> originalHand = List.copyOf(player.getHand());

        boolean canPlay = new SeeTheFutureEffect().canPlay(player, deck);

        assertTrue(canPlay);
        assertEquals(originalHand, player.getHand());
        assertEquals(0, deck.size());
    }

    @Test
    public void CanPlay_WithNullPlayer_ThrowsWithoutChangingDeck() {
        Card skip = new Card(CardType.SKIP);
        Deck deck = Deck.fromTopToBottom(List.of(skip));

        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> new SeeTheFutureEffect().canPlay(null, deck)
        );

        assertEquals("Player must not be null.", exception.getMessage());
        assertEquals(1, deck.size());
        assertSame(skip, deck.peekTop(1).get(0));
    }

    @Test
    public void CanPlay_WithNullDeck_ThrowsWithoutChangingPlayer() {
        Player player = playerHolding(new Card(CardType.SEE_THE_FUTURE));
        List<Card> originalHand = List.copyOf(player.getHand());

        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> new SeeTheFutureEffect().canPlay(player, null)
        );

        assertEquals("Deck must not be null.", exception.getMessage());
        assertEquals(originalHand, player.getHand());
    }

    @Test
    public void Play_WithMoreThanThreeCards_RevealsTopThreeWithoutMutation() {
        Card skip = new Card(CardType.SKIP);
        Card attack = new Card(CardType.ATTACK);
        Card defuse = new Card(CardType.DEFUSE);
        Card favor = new Card(CardType.FAVOR);
        Deck deck = Deck.fromTopToBottom(
                List.of(skip, attack, defuse, favor)
        );
        Player player = playerHolding(new Card(CardType.SEE_THE_FUTURE));
        List<Card> originalHand = List.copyOf(player.getHand());
        List<Card> originalDeck = deck.peekTop(deck.size());

        EffectOutcome outcome = new SeeTheFutureEffect().play(player, deck);

        assertFalse(outcome.endsTurn());
        assertEquals(
                List.of(CardType.SKIP, CardType.ATTACK, CardType.DEFUSE),
                outcome.getRevealedCards()
        );
        assertEquals(originalHand, player.getHand());
        assertEquals(originalDeck, deck.peekTop(deck.size()));
    }

    @Test
    public void Play_WithExactlyThreeCards_RevealsAllWithoutMutation() {
        Card skip = new Card(CardType.SKIP);
        Card attack = new Card(CardType.ATTACK);
        Card defuse = new Card(CardType.DEFUSE);
        Deck deck = Deck.fromTopToBottom(List.of(skip, attack, defuse));
        Player player = playerHolding(new Card(CardType.SEE_THE_FUTURE));
        List<Card> originalHand = List.copyOf(player.getHand());
        List<Card> originalDeck = deck.peekTop(deck.size());

        EffectOutcome outcome = new SeeTheFutureEffect().play(player, deck);

        assertFalse(outcome.endsTurn());
        assertEquals(
                List.of(CardType.SKIP, CardType.ATTACK, CardType.DEFUSE),
                outcome.getRevealedCards()
        );
        assertEquals(originalHand, player.getHand());
        assertEquals(originalDeck, deck.peekTop(deck.size()));
    }

    @Test
    public void Play_WithTwoCards_RevealsBothWithoutMutation() {
        Card skip = new Card(CardType.SKIP);
        Card attack = new Card(CardType.ATTACK);
        Deck deck = Deck.fromTopToBottom(List.of(skip, attack));
        Player player = playerHolding(new Card(CardType.SEE_THE_FUTURE));
        List<Card> originalHand = List.copyOf(player.getHand());
        List<Card> originalDeck = deck.peekTop(deck.size());

        EffectOutcome outcome = new SeeTheFutureEffect().play(player, deck);

        assertFalse(outcome.endsTurn());
        assertEquals(
                List.of(CardType.SKIP, CardType.ATTACK),
                outcome.getRevealedCards()
        );
        assertEquals(originalHand, player.getHand());
        assertEquals(originalDeck, deck.peekTop(deck.size()));
    }

    @Test
    public void Play_WithOneCard_RevealsItWithoutMutation() {
        Card skip = new Card(CardType.SKIP);
        Deck deck = Deck.fromTopToBottom(List.of(skip));
        Player player = playerHolding(new Card(CardType.SEE_THE_FUTURE));
        List<Card> originalHand = List.copyOf(player.getHand());
        List<Card> originalDeck = deck.peekTop(deck.size());

        EffectOutcome outcome = new SeeTheFutureEffect().play(player, deck);

        assertFalse(outcome.endsTurn());
        assertEquals(
                List.of(CardType.SKIP),
                outcome.getRevealedCards()
        );
        assertEquals(originalHand, player.getHand());
        assertEquals(originalDeck, deck.peekTop(deck.size()));
    }

    @Test
    public void Play_WithEmptyDeck_RevealsNothingWithoutMutation() {
        Deck deck = Deck.fromTopToBottom(List.of());
        Player player = playerHolding(new Card(CardType.SEE_THE_FUTURE));
        List<Card> originalHand = List.copyOf(player.getHand());

        EffectOutcome outcome = new SeeTheFutureEffect().play(player, deck);

        assertFalse(outcome.endsTurn());
        assertTrue(outcome.getRevealedCards().isEmpty());
        assertEquals(originalHand, player.getHand());
        assertEquals(0, deck.size());
    }

    @Test
    public void Play_WithNullPlayer_ThrowsWithoutChangingDeck() {
        Card skip = new Card(CardType.SKIP);
        Card attack = new Card(CardType.ATTACK);
        Card defuse = new Card(CardType.DEFUSE);
        Deck deck = Deck.fromTopToBottom(List.of(skip, attack, defuse));
        List<Card> originalDeck = deck.peekTop(deck.size());

        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> new SeeTheFutureEffect().play(null, deck)
        );

        assertEquals("Player must not be null.", exception.getMessage());
        assertEquals(originalDeck, deck.peekTop(deck.size()));
    }

    @Test
    public void Play_WithNullDeck_ThrowsWithoutChangingPlayer() {
        Player player = playerHolding(new Card(CardType.SEE_THE_FUTURE));
        List<Card> originalHand = List.copyOf(player.getHand());

        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> new SeeTheFutureEffect().play(player, null)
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
