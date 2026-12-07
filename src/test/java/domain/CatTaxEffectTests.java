package domain;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class CatTaxEffectTests {

    private static List<CardType> typesOf(Player player) {
        List<CardType> types = new ArrayList<>();
        for (Card card : player.getHand()) {
            types.add(card.getType());
        }
        return types;
    }

    private static Player playerWith(String name, CardType... types) {
        Player player = new Player(name);
        for (CardType type : types) {
            player.addCard(new Card(type));
        }
        return player;
    }

    private static Deck emptyDeck() {
        return Deck.fromTopToBottom(List.of());
    }

    // CT-01
    @Test
    public void Create_NullPlayers_Throws() {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> new CatTaxEffect(null, bound -> 0)
        );
        assertEquals("Players must not be null.", exception.getMessage());
    }

    // CT-02
    @Test
    public void Create_NullRandomSource_Throws() {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> new CatTaxEffect(List.of(), null)
        );
        assertEquals("Random source must not be null.", exception.getMessage());
    }

    // CT-03
    @Test
    public void CanPlay_OthersHaveSameHandSizeAfterPlaying_ReturnsFalse() {
        Player a = playerWith("A", CardType.CAT_TAX, CardType.SKIP);
        Player b = playerWith("B", CardType.ATTACK);
        Player c = playerWith("C", CardType.FAVOR);
        CatTaxEffect effect = new CatTaxEffect(
                List.of(a, b, c), bound -> 0);

        boolean canPlay = effect.canPlay(a, emptyDeck());

        assertFalse(canPlay);
    }

    // CT-04
    @Test
    public void CanPlay_OtherHasOneMoreCardAfterPlaying_ReturnsTrue() {
        Player a = playerWith("A", CardType.CAT_TAX, CardType.SKIP);
        Player b = playerWith("B", CardType.ATTACK, CardType.NOPE);
        Player c = playerWith("C", CardType.FAVOR);
        CatTaxEffect effect = new CatTaxEffect(
                List.of(a, b, c), bound -> 0);

        boolean canPlay = effect.canPlay(a, emptyDeck());

        assertTrue(canPlay);
        assertEquals(2, a.getHand().size());
        assertEquals(2, b.getHand().size());
        assertEquals(1, c.getHand().size());
    }

    // CT-05
    @Test
    public void CanPlay_OnlyCatTaxAndOtherHandEmpty_ReturnsFalse() {
        Player a = playerWith("A", CardType.CAT_TAX);
        Player b = playerWith("B");
        CatTaxEffect effect = new CatTaxEffect(
                List.of(a, b), bound -> 0);

        boolean canPlay = effect.canPlay(a, emptyDeck());

        assertFalse(canPlay);
    }

    // CT-06
    @Test
    public void CanPlay_OnlyCatTaxAndOtherHasOneCard_ReturnsTrue() {
        Player a = playerWith("A", CardType.CAT_TAX);
        Player b = playerWith("B", CardType.SKIP);
        CatTaxEffect effect = new CatTaxEffect(
                List.of(a, b), bound -> 0);

        boolean canPlay = effect.canPlay(a, emptyDeck());

        assertTrue(canPlay);
    }

    // CT-07
    @Test
    public void CanPlay_OnlyEliminatedPlayerHasMoreCards_ReturnsFalse() {
        Player a = playerWith("A", CardType.CAT_TAX, CardType.SKIP);
        Player b = playerWith("B", CardType.ATTACK, CardType.DEFUSE, CardType.NOPE);
        b.eliminate();
        Player c = playerWith("C", CardType.FAVOR);
        CatTaxEffect effect = new CatTaxEffect(
                List.of(a, b, c), bound -> 0);

        boolean canPlay = effect.canPlay(a, emptyDeck());

        assertFalse(canPlay);
    }

    // CT-08
    @Test
    public void CanPlay_PlayerDoesNotHoldCatTax_ReturnsFalse() {
        Player a = playerWith("A");
        Player b = playerWith("B");
        CatTaxEffect effect = new CatTaxEffect(
                List.of(a, b), bound -> 0);

        boolean canPlay = effect.canPlay(a, emptyDeck());

        assertFalse(canPlay);
    }

    // CT-09
    @Test
    public void CanPlay_NullPlayer_Throws() {
        Player a = playerWith("A", CardType.CAT_TAX);
        CatTaxEffect effect = new CatTaxEffect(
                List.of(a), bound -> 0);

        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> effect.canPlay(null, emptyDeck())
        );
        assertEquals("Player must not be null.", exception.getMessage());
    }

    // CT-10
    @Test
    public void CanPlay_NullDeck_Throws() {
        Player a = playerWith("A", CardType.CAT_TAX);
        Player b = playerWith("B", CardType.SKIP);
        CatTaxEffect effect = new CatTaxEffect(
                List.of(a, b), bound -> 0);

        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> effect.canPlay(a, null)
        );
        assertEquals("Deck must not be null.", exception.getMessage());
    }

    // CT-11
    @Test
    public void CanPlay_PlayerNotInGame_Throws() {
        Player a = playerWith("A");
        Player b = playerWith("B", CardType.SKIP);
        Player outsider = playerWith("OUTSIDER", CardType.CAT_TAX);
        CatTaxEffect effect = new CatTaxEffect(
                List.of(a, b), bound -> 0);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> effect.canPlay(outsider, emptyDeck())
        );
        assertEquals("Player must be in the game.", exception.getMessage());
    }

    // CT-12
    @Test
    public void Play_OtherHasMostCards_TakesRandomCardAndContinuesTurn() {
        Player a = playerWith("A", CardType.SKIP);
        Player b = playerWith("B", CardType.ATTACK, CardType.DEFUSE, CardType.NOPE);
        Player c = playerWith("C", CardType.FAVOR, CardType.SHUFFLE);
        Card topCard = new Card(CardType.TACOCAT);
        Deck deck = Deck.fromTopToBottom(List.of(topCard));
        CatTaxEffect effect = new CatTaxEffect(
                List.of(a, b, c), bound -> 1);

        EffectOutcome outcome = effect.play(a, deck);

        assertEquals(List.of(CardType.SKIP, CardType.DEFUSE), typesOf(a));
        assertEquals(List.of(CardType.ATTACK, CardType.NOPE), typesOf(b));
        assertEquals(List.of(CardType.FAVOR, CardType.SHUFFLE), typesOf(c));
        assertEquals(1, deck.size());
        assertSame(topCard, deck.drawCard());
        assertFalse(outcome.endsTurn());
        assertEquals(List.of(CardType.DEFUSE), outcome.getRevealedCards());
    }

    // CT-13
    @Test
    public void Play_LaterPlayerHasMostCards_LaterPlayerPays() {
        Player a = playerWith("A", CardType.SKIP);
        Player b = playerWith("B", CardType.ATTACK, CardType.FAVOR);
        Player c = playerWith("C", CardType.ATTACK, CardType.DEFUSE, CardType.NOPE);
        CatTaxEffect effect = new CatTaxEffect(
                List.of(a, b, c), bound -> 0);

        effect.play(a, emptyDeck());

        assertEquals(2, a.getHand().size());
        assertEquals(2, b.getHand().size());
        assertEquals(2, c.getHand().size());
    }

    // CT-14
    @Test
    public void Play_TwoPlayersTied_FirstInTurnOrderPays() {
        Player a = playerWith("A", CardType.SKIP);
        Player b = playerWith("B", CardType.ATTACK, CardType.FAVOR);
        Player c = playerWith("C", CardType.ATTACK, CardType.DEFUSE, CardType.NOPE, CardType.FAVOR);
        Player d = playerWith("D", CardType.ATTACK, CardType.DEFUSE, CardType.NOPE, CardType.FAVOR);
        CatTaxEffect effect = new CatTaxEffect(
                List.of(a, b, c, d), bound -> 0);

        effect.play(a, emptyDeck());

        assertEquals(2, a.getHand().size());
        assertEquals(2, b.getHand().size());
        assertEquals(3, c.getHand().size());
        assertEquals(4, d.getHand().size());
    }

    // CT-15
    @Test
    public void Play_TieAcrossCurrentPlayer_NextTiedPlayerPays() {
        Player a = playerWith("A", CardType.ATTACK, CardType.DEFUSE, CardType.NOPE);
        Player b = playerWith("B", CardType.SKIP);
        Player c = playerWith("C", CardType.FAVOR);
        Player d = playerWith("D", CardType.ATTACK, CardType.DEFUSE, CardType.NOPE);
        CatTaxEffect effect = new CatTaxEffect(
                List.of(a, b, c, d), bound -> 0);

        effect.play(b, emptyDeck());

        assertEquals(3, a.getHand().size());
        assertEquals(2, b.getHand().size());
        assertEquals(1, c.getHand().size());
        assertEquals(2, d.getHand().size());
    }

    // CT-16
    @Test
    public void Play_LastPlayerIsCurrent_TurnOrderWrapsToFirstPlayer() {
        Player a = playerWith("A", CardType.ATTACK, CardType.DEFUSE, CardType.NOPE);
        Player b = playerWith("B", CardType.ATTACK, CardType.DEFUSE, CardType.NOPE);
        Player c = playerWith("C", CardType.FAVOR);
        Player d = playerWith("D", CardType.SKIP);
        CatTaxEffect effect = new CatTaxEffect(
                List.of(a, b, c, d), bound -> 0);

        effect.play(d, emptyDeck());

        assertEquals(2, a.getHand().size());
        assertEquals(3, b.getHand().size());
        assertEquals(1, c.getHand().size());
        assertEquals(2, d.getHand().size());
    }

    // CT-17
    @Test
    public void Play_EliminatedPlayerHasMostCards_ActivePlayerPays() {
        Player a = playerWith("A", CardType.SKIP);
        Player b = playerWith("B", CardType.ATTACK, CardType.DEFUSE, CardType.NOPE);
        b.eliminate();
        Player c = playerWith("C", CardType.FAVOR, CardType.SHUFFLE);
        CatTaxEffect effect = new CatTaxEffect(
                List.of(a, b, c), bound -> 0);

        effect.play(a, emptyDeck());

        assertEquals(2, a.getHand().size());
        assertEquals(3, b.getHand().size());
        assertEquals(1, c.getHand().size());
    }

    // CT-18
    @Test
    public void Play_FirstRandomIndex_TakesFirstCard() {
        Player a = playerWith("A", CardType.SKIP);
        Player b = playerWith("B", CardType.ATTACK, CardType.DEFUSE, CardType.NOPE);
        CatTaxEffect effect = new CatTaxEffect(
                List.of(a, b), bound -> 0);

        effect.play(a, emptyDeck());

        assertEquals(List.of(CardType.SKIP, CardType.ATTACK), typesOf(a));
        assertEquals(List.of(CardType.DEFUSE, CardType.NOPE), typesOf(b));
    }

    // CT-19
    @Test
    public void Play_LastRandomIndex_TakesLastCard() {
        Player a = playerWith("A", CardType.SKIP);
        Player b = playerWith("B", CardType.ATTACK, CardType.DEFUSE, CardType.NOPE);
        CatTaxEffect effect = new CatTaxEffect(
                List.of(a, b), bound -> bound - 1);

        effect.play(a, emptyDeck());

        assertEquals(List.of(CardType.SKIP, CardType.NOPE), typesOf(a));
        assertEquals(List.of(CardType.ATTACK, CardType.DEFUSE), typesOf(b));
    }

    // CT-20
    @Test
    public void Play_DuplicateCardTypes_MovesExactlyOneCard() {
        Player a = playerWith("A");
        Player b = playerWith("B", CardType.SKIP, CardType.ATTACK, CardType.SKIP);
        CatTaxEffect effect = new CatTaxEffect(
                List.of(a, b), bound -> 2);

        effect.play(a, emptyDeck());

        assertEquals(List.of(CardType.SKIP), typesOf(a));
        assertEquals(2, b.getHand().size());
        assertTrue(b.hasCard(CardType.ATTACK));
        assertTrue(b.hasCard(CardType.SKIP));
        assertFalse(b.getHand().contains(a.getHand().get(0)));
    }

    // CT-21
    @Test
    public void Play_NoOneHasMoreCards_MovesNothingAndContinuesTurn() {
        Player a = playerWith("A", CardType.SKIP);
        Player b = playerWith("B", CardType.ATTACK);
        CatTaxEffect effect = new CatTaxEffect(List.of(a, b), bound -> {
            throw new AssertionError("Random source must not be used.");
        });

        EffectOutcome outcome = effect.play(a, emptyDeck());

        assertEquals(List.of(CardType.SKIP), typesOf(a));
        assertEquals(List.of(CardType.ATTACK), typesOf(b));
        assertFalse(outcome.endsTurn());
        assertTrue(outcome.getRevealedCards().isEmpty());
    }

    // CT-22
    @Test
    public void Play_EmptyHandAndOtherHasOneCard_TakesThatCard() {
        Player a = playerWith("A");
        Player b = playerWith("B", CardType.SKIP);
        CatTaxEffect effect = new CatTaxEffect(
                List.of(a, b), bound -> 0);

        effect.play(a, emptyDeck());

        assertEquals(List.of(CardType.SKIP), typesOf(a));
        assertTrue(b.getHand().isEmpty());
    }

    // CT-23
    @Test
    public void Play_NullPlayer_ThrowsAndChangesNothing() {
        Player a = playerWith("A");
        Player b = playerWith("B", CardType.SKIP);
        CatTaxEffect effect = new CatTaxEffect(
                List.of(a, b), bound -> 0);

        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> effect.play(null, emptyDeck())
        );
        assertEquals("Player must not be null.", exception.getMessage());
        assertTrue(a.getHand().isEmpty());
        assertEquals(List.of(CardType.SKIP), typesOf(b));
    }

    // CT-24
    @Test
    public void Play_NullDeck_ThrowsAndChangesNothing() {
        Player a = playerWith("A");
        Player b = playerWith("B", CardType.SKIP);
        CatTaxEffect effect = new CatTaxEffect(
                List.of(a, b), bound -> 0);

        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> effect.play(a, null)
        );
        assertEquals("Deck must not be null.", exception.getMessage());
        assertTrue(a.getHand().isEmpty());
        assertEquals(List.of(CardType.SKIP), typesOf(b));
    }

    // CT-25
    @Test
    public void Play_PlayerNotInGame_ThrowsAndChangesNothing() {
        Player a = playerWith("A");
        Player b = playerWith("B", CardType.SKIP);
        Player outsider = playerWith("OUTSIDER");
        CatTaxEffect effect = new CatTaxEffect(
                List.of(a, b), bound -> 0);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> effect.play(outsider, emptyDeck())
        );
        assertEquals("Player must be in the game.", exception.getMessage());
        assertTrue(a.getHand().isEmpty());
        assertEquals(List.of(CardType.SKIP), typesOf(b));
        assertTrue(outsider.getHand().isEmpty());
    }
}
