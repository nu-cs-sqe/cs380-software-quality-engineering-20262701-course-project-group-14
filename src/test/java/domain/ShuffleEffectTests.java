package domain;

import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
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

    private static Player playerHolding(Card... cards) {
        Player player = new Player("Player 1");
        for (Card card : cards) {
            player.addCard(card);
        }
        return player;
    }
}
