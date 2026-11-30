package domain;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ExplodingKittenResolverTests {

    private static void assertDeckOrder(List<Card> expected, Deck deck) {
        assertEquals(expected.size(), deck.size());
        for (Card card : expected) {
            assertSame(card, deck.drawCard());
        }
    }

    private static Player playerWith(CardType... types) {
        Player player = new Player("Player");
        for (CardType type : types) {
            player.addCard(new Card(type));
        }
        return player;
    }

    // EKR-01
    @Test
    public void Create_ValidDiscardPile_Succeeds() {
        DiscardPile discardPile = new DiscardPile();

        assertDoesNotThrow(() -> new ExplodingKittenResolver(discardPile));
    }

    // EKR-02
    @Test
    public void Create_NullDiscardPile_Throws() {
        assertThrows(
                NullPointerException.class,
                () -> new ExplodingKittenResolver(null)
        );
    }

    // EKR-03
    @Test
    public void Begin_OneDefuse_RequiresPositionAndKeepsHand() {
        DiscardPile discardPile = new DiscardPile();
        ExplodingKittenResolver resolver = new ExplodingKittenResolver(discardPile);
        Player player = playerWith(CardType.DEFUSE);
        List<Card> handBefore = List.copyOf(player.getHand());
        Card kitten = new Card(CardType.EXPLODING_KITTEN);

        ExplosionOutcome outcome = resolver.begin(player, kitten);

        assertEquals(ExplosionOutcome.DEFUSE_POSITION_REQUIRED, outcome);
        assertEquals(handBefore, player.getHand());
        assertFalse(player.isEliminated());
        assertEquals(0, discardPile.size());
    }

    // EKR-04
    @Test
    public void Begin_TwoDefuses_RequiresPositionAndKeepsBoth() {
        DiscardPile discardPile = new DiscardPile();
        ExplodingKittenResolver resolver = new ExplodingKittenResolver(discardPile);
        Player player = playerWith(CardType.DEFUSE, CardType.DEFUSE);
        List<Card> handBefore = List.copyOf(player.getHand());
        Card kitten = new Card(CardType.EXPLODING_KITTEN);

        ExplosionOutcome outcome = resolver.begin(player, kitten);

        assertEquals(ExplosionOutcome.DEFUSE_POSITION_REQUIRED, outcome);
        assertEquals(handBefore, player.getHand());
        assertFalse(player.isEliminated());
        assertEquals(0, discardPile.size());
    }

    // EKR-05
    @Test
    public void Begin_EmptyHand_EliminatesPlayer() {
        DiscardPile discardPile = new DiscardPile();
        ExplodingKittenResolver resolver = new ExplodingKittenResolver(discardPile);
        Player player = playerWith();
        Card kitten = new Card(CardType.EXPLODING_KITTEN);

        ExplosionOutcome outcome = resolver.begin(player, kitten);

        assertEquals(ExplosionOutcome.PLAYER_ELIMINATED, outcome);
        assertTrue(player.isEliminated());
        assertEquals(1, discardPile.size());
    }

    // EKR-06
    @Test
    public void Begin_NoDefuse_EliminatesPlayerAndDiscardsHand() {
        DiscardPile discardPile = new DiscardPile();
        ExplodingKittenResolver resolver = new ExplodingKittenResolver(discardPile);
        Player player = playerWith(CardType.SKIP, CardType.ATTACK, CardType.TACOCAT);
        Card kitten = new Card(CardType.EXPLODING_KITTEN);

        ExplosionOutcome outcome = resolver.begin(player, kitten);

        assertEquals(ExplosionOutcome.PLAYER_ELIMINATED, outcome);
        assertTrue(player.getHand().isEmpty());
        assertTrue(player.isEliminated());
        assertEquals(4, discardPile.size());
    }

    // EKR-07
    @Test
    public void Begin_NullPlayer_Throws() {
        DiscardPile discardPile = new DiscardPile();
        ExplodingKittenResolver resolver = new ExplodingKittenResolver(discardPile);
        Card kitten = new Card(CardType.EXPLODING_KITTEN);

        assertThrows(
                NullPointerException.class,
                () -> resolver.begin(null, kitten)
        );
        assertEquals(0, discardPile.size());
    }

    // EKR-08
    @Test
    public void Begin_NullKitten_ThrowsAndChangesNothing() {
        DiscardPile discardPile = new DiscardPile();
        ExplodingKittenResolver resolver = new ExplodingKittenResolver(discardPile);
        Player player = playerWith(CardType.DEFUSE);
        List<Card> handBefore = List.copyOf(player.getHand());

        assertThrows(
                NullPointerException.class,
                () -> resolver.begin(player, null)
        );
        assertEquals(handBefore, player.getHand());
        assertFalse(player.isEliminated());
        assertEquals(0, discardPile.size());
    }

    // EKR-09
    @Test
    public void Begin_NotAKitten_ThrowsAndChangesNothing() {
        DiscardPile discardPile = new DiscardPile();
        ExplodingKittenResolver resolver = new ExplodingKittenResolver(discardPile);
        Player player = playerWith();
        Card skip = new Card(CardType.SKIP);

        assertThrows(
                IllegalArgumentException.class,
                () -> resolver.begin(player, skip)
        );
        assertFalse(player.isEliminated());
        assertEquals(0, discardPile.size());
    }

    // EKR-10
    @Test
    public void Defuse_PositionZero_InsertsKittenOnTop() {
        DiscardPile discardPile = new DiscardPile();
        ExplodingKittenResolver resolver = new ExplodingKittenResolver(discardPile);
        Player player = playerWith(CardType.DEFUSE);
        Card skip = new Card(CardType.SKIP);
        Card attack = new Card(CardType.ATTACK);
        Card favor = new Card(CardType.FAVOR);
        Deck deck = Deck.fromTopToBottom(List.of(skip, attack, favor));
        Card kitten = new Card(CardType.EXPLODING_KITTEN);

        DefuseResult result = resolver.defuse(player, kitten, deck, 0);

        assertEquals(DefuseResult.DEFUSED, result);
        assertTrue(player.getHand().isEmpty());
        assertEquals(1, discardPile.size());
        assertDeckOrder(List.of(kitten, skip, attack, favor), deck);
    }

    // EKR-11
    @Test
    public void Defuse_PositionAtDeckSize_InsertsKittenAtBottom() {
        DiscardPile discardPile = new DiscardPile();
        ExplodingKittenResolver resolver = new ExplodingKittenResolver(discardPile);
        Player player = playerWith(CardType.DEFUSE);
        Card skip = new Card(CardType.SKIP);
        Card attack = new Card(CardType.ATTACK);
        Card favor = new Card(CardType.FAVOR);
        Deck deck = Deck.fromTopToBottom(List.of(skip, attack, favor));
        Card kitten = new Card(CardType.EXPLODING_KITTEN);

        DefuseResult result = resolver.defuse(player, kitten, deck, 3);

        assertEquals(DefuseResult.DEFUSED, result);
        assertDeckOrder(List.of(skip, attack, favor, kitten), deck);
    }

    // EKR-12
    @Test
    public void Defuse_MiddlePosition_InsertsKittenInMiddle() {
        DiscardPile discardPile = new DiscardPile();
        ExplodingKittenResolver resolver = new ExplodingKittenResolver(discardPile);
        Player player = playerWith(CardType.DEFUSE);
        Card skip = new Card(CardType.SKIP);
        Card attack = new Card(CardType.ATTACK);
        Card favor = new Card(CardType.FAVOR);
        Deck deck = Deck.fromTopToBottom(List.of(skip, attack, favor));
        Card kitten = new Card(CardType.EXPLODING_KITTEN);

        DefuseResult result = resolver.defuse(player, kitten, deck, 1);

        assertEquals(DefuseResult.DEFUSED, result);
        assertDeckOrder(List.of(skip, kitten, attack, favor), deck);
    }

    // EKR-13
    @Test
    public void Defuse_EmptyDeckPositionZero_InsertsKitten() {
        DiscardPile discardPile = new DiscardPile();
        ExplodingKittenResolver resolver = new ExplodingKittenResolver(discardPile);
        Player player = playerWith(CardType.DEFUSE);
        Deck deck = Deck.fromTopToBottom(List.of());
        Card kitten = new Card(CardType.EXPLODING_KITTEN);

        DefuseResult result = resolver.defuse(player, kitten, deck, 0);

        assertEquals(DefuseResult.DEFUSED, result);
        assertDeckOrder(List.of(kitten), deck);
    }

    // EKR-14
    @Test
    public void Defuse_NegativePosition_ChangesNothing() {
        DiscardPile discardPile = new DiscardPile();
        ExplodingKittenResolver resolver = new ExplodingKittenResolver(discardPile);
        Player player = playerWith(CardType.DEFUSE);
        List<Card> handBefore = List.copyOf(player.getHand());
        Card skip = new Card(CardType.SKIP);
        Card attack = new Card(CardType.ATTACK);
        Card favor = new Card(CardType.FAVOR);
        Deck deck = Deck.fromTopToBottom(List.of(skip, attack, favor));
        Card kitten = new Card(CardType.EXPLODING_KITTEN);

        DefuseResult result = resolver.defuse(player, kitten, deck, -1);

        assertEquals(DefuseResult.INVALID_POSITION, result);
        assertEquals(handBefore, player.getHand());
        assertEquals(0, discardPile.size());
        assertDeckOrder(List.of(skip, attack, favor), deck);
    }

    // EKR-15
    @Test
    public void Defuse_PositionAboveDeckSize_ChangesNothing() {
        DiscardPile discardPile = new DiscardPile();
        ExplodingKittenResolver resolver = new ExplodingKittenResolver(discardPile);
        Player player = playerWith(CardType.DEFUSE);
        List<Card> handBefore = List.copyOf(player.getHand());
        Card skip = new Card(CardType.SKIP);
        Card attack = new Card(CardType.ATTACK);
        Card favor = new Card(CardType.FAVOR);
        Deck deck = Deck.fromTopToBottom(List.of(skip, attack, favor));
        Card kitten = new Card(CardType.EXPLODING_KITTEN);

        DefuseResult result = resolver.defuse(player, kitten, deck, 4);

        assertEquals(DefuseResult.INVALID_POSITION, result);
        assertEquals(handBefore, player.getHand());
        assertEquals(0, discardPile.size());
        assertDeckOrder(List.of(skip, attack, favor), deck);
    }

    // EKR-16
    @Test
    public void Defuse_EmptyDeckPositionOne_ChangesNothing() {
        DiscardPile discardPile = new DiscardPile();
        ExplodingKittenResolver resolver = new ExplodingKittenResolver(discardPile);
        Player player = playerWith(CardType.DEFUSE);
        List<Card> handBefore = List.copyOf(player.getHand());
        Deck deck = Deck.fromTopToBottom(List.of());
        Card kitten = new Card(CardType.EXPLODING_KITTEN);

        DefuseResult result = resolver.defuse(player, kitten, deck, 1);

        assertEquals(DefuseResult.INVALID_POSITION, result);
        assertEquals(handBefore, player.getHand());
        assertEquals(0, discardPile.size());
        assertEquals(0, deck.size());
    }

    // EKR-17
    @Test
    public void Defuse_NoDefuse_ChangesNothing() {
        DiscardPile discardPile = new DiscardPile();
        ExplodingKittenResolver resolver = new ExplodingKittenResolver(discardPile);
        Player player = playerWith(CardType.SKIP);
        List<Card> handBefore = List.copyOf(player.getHand());
        Card skip = new Card(CardType.SKIP);
        Card attack = new Card(CardType.ATTACK);
        Card favor = new Card(CardType.FAVOR);
        Deck deck = Deck.fromTopToBottom(List.of(skip, attack, favor));
        Card kitten = new Card(CardType.EXPLODING_KITTEN);

        DefuseResult result = resolver.defuse(player, kitten, deck, 0);

        assertEquals(DefuseResult.DEFUSE_NOT_FOUND, result);
        assertEquals(handBefore, player.getHand());
        assertEquals(0, discardPile.size());
        assertDeckOrder(List.of(skip, attack, favor), deck);
    }

    // EKR-18
    @Test
    public void Defuse_TwoDefuses_UsesExactlyOne() {
        DiscardPile discardPile = new DiscardPile();
        ExplodingKittenResolver resolver = new ExplodingKittenResolver(discardPile);
        Player player = playerWith(CardType.DEFUSE, CardType.DEFUSE);
        Card skip = new Card(CardType.SKIP);
        Card attack = new Card(CardType.ATTACK);
        Card favor = new Card(CardType.FAVOR);
        Deck deck = Deck.fromTopToBottom(List.of(skip, attack, favor));
        Card kitten = new Card(CardType.EXPLODING_KITTEN);

        DefuseResult result = resolver.defuse(player, kitten, deck, 0);

        assertEquals(DefuseResult.DEFUSED, result);
        assertEquals(1, player.getHand().size());
        assertTrue(player.hasCard(CardType.DEFUSE));
        assertEquals(1, discardPile.size());
        assertDeckOrder(List.of(kitten, skip, attack, favor), deck);
    }

    // EKR-19
    @Test
    public void Defuse_InvalidPositionAndNoDefuse_ReportsInvalidPosition() {
        DiscardPile discardPile = new DiscardPile();
        ExplodingKittenResolver resolver = new ExplodingKittenResolver(discardPile);
        Player player = playerWith();
        Card skip = new Card(CardType.SKIP);
        Card attack = new Card(CardType.ATTACK);
        Card favor = new Card(CardType.FAVOR);
        Deck deck = Deck.fromTopToBottom(List.of(skip, attack, favor));
        Card kitten = new Card(CardType.EXPLODING_KITTEN);

        DefuseResult result = resolver.defuse(player, kitten, deck, -1);

        assertEquals(DefuseResult.INVALID_POSITION, result);
        assertTrue(player.getHand().isEmpty());
        assertEquals(0, discardPile.size());
        assertDeckOrder(List.of(skip, attack, favor), deck);
    }

    // EKR-20
    @Test
    public void Defuse_NullPlayer_ThrowsAndChangesNothing() {
        DiscardPile discardPile = new DiscardPile();
        ExplodingKittenResolver resolver = new ExplodingKittenResolver(discardPile);
        Card skip = new Card(CardType.SKIP);
        Card attack = new Card(CardType.ATTACK);
        Card favor = new Card(CardType.FAVOR);
        Deck deck = Deck.fromTopToBottom(List.of(skip, attack, favor));
        Card kitten = new Card(CardType.EXPLODING_KITTEN);

        assertThrows(
                NullPointerException.class,
                () -> resolver.defuse(null, kitten, deck, 0)
        );
        assertEquals(0, discardPile.size());
        assertDeckOrder(List.of(skip, attack, favor), deck);
    }

    // EKR-21
    @Test
    public void Defuse_NullKitten_ThrowsAndChangesNothing() {
        DiscardPile discardPile = new DiscardPile();
        ExplodingKittenResolver resolver = new ExplodingKittenResolver(discardPile);
        Player player = playerWith(CardType.DEFUSE);
        List<Card> handBefore = List.copyOf(player.getHand());
        Card skip = new Card(CardType.SKIP);
        Card attack = new Card(CardType.ATTACK);
        Card favor = new Card(CardType.FAVOR);
        Deck deck = Deck.fromTopToBottom(List.of(skip, attack, favor));

        assertThrows(
                NullPointerException.class,
                () -> resolver.defuse(player, null, deck, 0)
        );
        assertEquals(handBefore, player.getHand());
        assertEquals(0, discardPile.size());
        assertDeckOrder(List.of(skip, attack, favor), deck);
    }

    // EKR-22
    @Test
    public void Defuse_NotAKitten_ThrowsAndChangesNothing() {
        DiscardPile discardPile = new DiscardPile();
        ExplodingKittenResolver resolver = new ExplodingKittenResolver(discardPile);
        Player player = playerWith(CardType.DEFUSE);
        List<Card> handBefore = List.copyOf(player.getHand());
        Card skip = new Card(CardType.SKIP);
        Card attack = new Card(CardType.ATTACK);
        Card favor = new Card(CardType.FAVOR);
        Deck deck = Deck.fromTopToBottom(List.of(skip, attack, favor));
        Card tacocat = new Card(CardType.TACOCAT);

        assertThrows(
                IllegalArgumentException.class,
                () -> resolver.defuse(player, tacocat, deck, 0)
        );
        assertEquals(handBefore, player.getHand());
        assertEquals(0, discardPile.size());
        assertDeckOrder(List.of(skip, attack, favor), deck);
    }

    // EKR-23
    @Test
    public void Defuse_NullDeck_ThrowsAndChangesNothing() {
        DiscardPile discardPile = new DiscardPile();
        ExplodingKittenResolver resolver = new ExplodingKittenResolver(discardPile);
        Player player = playerWith(CardType.DEFUSE);
        List<Card> handBefore = List.copyOf(player.getHand());
        Card kitten = new Card(CardType.EXPLODING_KITTEN);

        assertThrows(
                NullPointerException.class,
                () -> resolver.defuse(player, kitten, null, 0)
        );
        assertEquals(handBefore, player.getHand());
        assertEquals(0, discardPile.size());
    }
}
