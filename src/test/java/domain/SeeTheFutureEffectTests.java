package domain;

import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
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

    private static Player playerHolding(Card... cards) {
        Player player = new Player("Player 1");
        for (Card card : cards) {
            player.addCard(card);
        }
        return player;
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
}
