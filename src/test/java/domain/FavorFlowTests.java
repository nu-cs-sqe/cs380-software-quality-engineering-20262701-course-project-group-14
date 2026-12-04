package domain;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class FavorFlowTests {

    private static Player playerWith(String name, CardType... types) {
        Player player = new Player(name);
        for (CardType type : types) {
            player.addCard(new Card(type));
        }
        return player;
    }

    private static List<CardType> typesOf(Player player) {
        List<CardType> types = new ArrayList<>();
        for (Card card : player.getHand()) {
            types.add(card.getType());
        }
        return types;
    }

    private static void assertRejected(PlayFailure failure, PlayResult result) {
        assertEquals(PlayStatus.REJECTED, result.getStatus());
        assertEquals(failure, result.getFailure());
    }

    // FF-01
    @Test
    public void Create_ValidTarget_AwaitsFavorGift() {
        Player a = playerWith("A", CardType.SKIP);
        Player b = playerWith("B", CardType.ATTACK, CardType.TACOCAT);

        FavorFlow flow = new FavorFlow(a, b, 1);

        assertEquals(TurnPhase.AWAITING_FAVOR_GIFT, flow.getPhase());
        assertEquals(1, flow.getTargetIndex());
        assertEquals(List.of(CardType.SKIP), typesOf(a));
        assertEquals(List.of(CardType.ATTACK, CardType.TACOCAT), typesOf(b));
    }

    // FF-02
    @Test
    public void Create_TargetAtSeatZero_KeepsTargetIndex() {
        Player a = playerWith("A", CardType.SKIP);
        Player b = playerWith("B", CardType.ATTACK);

        FavorFlow flow = new FavorFlow(a, b, 0);

        assertEquals(0, flow.getTargetIndex());
    }

    // FF-03
    @Test
    public void Create_NegativeTargetIndex_Throws() {
        Player a = playerWith("A", CardType.SKIP);
        Player b = playerWith("B", CardType.ATTACK);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new FavorFlow(a, b, -1)
        );

        assertEquals("Target index must not be negative.", exception.getMessage());
    }

    // FF-04
    @Test
    public void Create_NullRequester_Throws() {
        Player b = playerWith("B", CardType.ATTACK);

        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> new FavorFlow(null, b, 1)
        );

        assertEquals("Requester must not be null.", exception.getMessage());
    }

    // FF-05
    @Test
    public void Create_NullTarget_Throws() {
        Player a = playerWith("A", CardType.SKIP);

        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> new FavorFlow(a, null, 1)
        );

        assertEquals("Target must not be null.", exception.getMessage());
    }

    // FF-06
    @Test
    public void Create_RequesterAsTarget_Throws() {
        Player a = playerWith("A", CardType.SKIP);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new FavorFlow(a, a, 0)
        );

        assertEquals("Target must be another player.", exception.getMessage());
    }

    // FF-07
    @Test
    public void Create_EliminatedTarget_Throws() {
        Player a = playerWith("A", CardType.SKIP);
        Player b = playerWith("B", CardType.ATTACK);
        b.eliminate();

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new FavorFlow(a, b, 1)
        );

        assertEquals("Target must still be in the game.", exception.getMessage());
    }

    // FF-08
    @Test
    public void Create_TargetWithoutCards_Throws() {
        Player a = playerWith("A", CardType.SKIP);
        Player b = playerWith("B");

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new FavorFlow(a, b, 1)
        );

        assertEquals("Target must have a card to give.", exception.getMessage());
    }

    // FF-09
    @Test
    public void Create_TargetWithOneCard_AwaitsFavorGift() {
        Player a = playerWith("A", CardType.SKIP);
        Player b = playerWith("B", CardType.ATTACK);

        FavorFlow flow = new FavorFlow(a, b, 1);

        assertEquals(TurnPhase.AWAITING_FAVOR_GIFT, flow.getPhase());
        assertEquals(List.of(CardType.ATTACK), typesOf(b));
    }

    // FF-10
    @Test
    public void GetChoices_ByTarget_ReturnsHandInOrder() {
        Player a = playerWith("A", CardType.SKIP);
        Player b = playerWith("B", CardType.ATTACK, CardType.TACOCAT);
        FavorFlow flow = new FavorFlow(a, b, 1);

        List<CardType> choices = flow.getChoices(1);

        assertEquals(List.of(CardType.ATTACK, CardType.TACOCAT), choices);
        assertEquals(List.of(CardType.SKIP), typesOf(a));
        assertEquals(List.of(CardType.ATTACK, CardType.TACOCAT), typesOf(b));
    }

    // FF-11
    @Test
    public void GetChoices_ByRequester_ReturnsEmptyList() {
        Player a = playerWith("A", CardType.SKIP);
        Player b = playerWith("B", CardType.ATTACK, CardType.TACOCAT);
        FavorFlow flow = new FavorFlow(a, b, 1);

        List<CardType> choices = flow.getChoices(0);

        assertTrue(choices.isEmpty());
    }

    // FF-12
    @Test
    public void SubmitGift_FirstCard_MovesItToRequester() {
        Player a = playerWith("A", CardType.SKIP);
        Player b = playerWith("B", CardType.ATTACK, CardType.TACOCAT);
        Card skip = a.getHand().get(0);
        Card attack = b.getHand().get(0);
        Card tacocat = b.getHand().get(1);
        FavorFlow flow = new FavorFlow(a, b, 1);

        PlayResult result = flow.submitGift(1, 0);

        assertEquals(PlayStatus.CONTINUE_TURN, result.getStatus());
        assertEquals(PlayFailure.NONE, result.getFailure());
        assertTrue(result.getRevealedCards().isEmpty());
        assertEquals(2, a.getHand().size());
        assertSame(skip, a.getHand().get(0));
        assertSame(attack, a.getHand().get(1));
        assertEquals(1, b.getHand().size());
        assertSame(tacocat, b.getHand().get(0));
    }

    // FF-13
    @Test
    public void SubmitGift_LastCard_MovesItToRequester() {
        Player a = playerWith("A", CardType.SKIP);
        Player b = playerWith("B", CardType.ATTACK, CardType.TACOCAT);
        FavorFlow flow = new FavorFlow(a, b, 1);

        PlayResult result = flow.submitGift(1, 1);

        assertEquals(PlayStatus.CONTINUE_TURN, result.getStatus());
        assertEquals(List.of(CardType.SKIP, CardType.TACOCAT), typesOf(a));
        assertEquals(List.of(CardType.ATTACK), typesOf(b));
    }

    // FF-14
    @Test
    public void SubmitGift_TargetsOnlyCard_EmptiesTargetHand() {
        Player a = playerWith("A", CardType.SKIP);
        Player b = playerWith("B", CardType.ATTACK);
        FavorFlow flow = new FavorFlow(a, b, 1);

        PlayResult result = flow.submitGift(1, 0);

        assertEquals(PlayStatus.CONTINUE_TURN, result.getStatus());
        assertEquals(List.of(CardType.SKIP, CardType.ATTACK), typesOf(a));
        assertTrue(b.getHand().isEmpty());
    }

    // FF-15
    @Test
    public void SubmitGift_ByRequester_RejectsWithoutChange() {
        Player a = playerWith("A", CardType.SKIP);
        Player b = playerWith("B", CardType.ATTACK, CardType.TACOCAT);
        FavorFlow flow = new FavorFlow(a, b, 1);

        PlayResult result = flow.submitGift(0, 0);

        assertRejected(PlayFailure.INVALID_RESPONDER, result);
        assertEquals(List.of(CardType.SKIP), typesOf(a));
        assertEquals(List.of(CardType.ATTACK, CardType.TACOCAT), typesOf(b));
    }

    // FF-16
    @Test
    public void SubmitGift_NegativeHandIndex_RejectsWithoutChange() {
        Player a = playerWith("A", CardType.SKIP);
        Player b = playerWith("B", CardType.ATTACK, CardType.TACOCAT);
        FavorFlow flow = new FavorFlow(a, b, 1);

        PlayResult result = flow.submitGift(1, -1);

        assertRejected(PlayFailure.INVALID_HAND_INDEX, result);
        assertEquals(List.of(CardType.SKIP), typesOf(a));
        assertEquals(List.of(CardType.ATTACK, CardType.TACOCAT), typesOf(b));
    }

    // FF-17
    @Test
    public void SubmitGift_HandIndexEqualToHandSize_RejectsWithoutChange() {
        Player a = playerWith("A", CardType.SKIP);
        Player b = playerWith("B", CardType.ATTACK, CardType.TACOCAT);
        FavorFlow flow = new FavorFlow(a, b, 1);

        PlayResult result = flow.submitGift(1, 2);

        assertRejected(PlayFailure.INVALID_HAND_INDEX, result);
        assertEquals(List.of(CardType.SKIP), typesOf(a));
        assertEquals(List.of(CardType.ATTACK, CardType.TACOCAT), typesOf(b));
    }

    // FF-18
    @Test
    public void SubmitGift_AfterGiftWasGiven_RejectsWithoutChange() {
        Player a = playerWith("A", CardType.SKIP);
        Player b = playerWith("B", CardType.ATTACK, CardType.TACOCAT);
        FavorFlow flow = new FavorFlow(a, b, 1);
        flow.submitGift(1, 0);

        PlayResult result = flow.submitGift(1, 0);

        assertRejected(PlayFailure.NO_PENDING_ACTION, result);
        assertEquals(List.of(CardType.SKIP, CardType.ATTACK), typesOf(a));
        assertEquals(List.of(CardType.TACOCAT), typesOf(b));
    }
}
