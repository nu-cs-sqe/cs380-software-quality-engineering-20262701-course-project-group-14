package domain;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class GameSnapshotTests {

    @Test
    public void GetWinReason_CreatedSnapshot_ReturnsEmpty() {
        GameSnapshot snapshot = GameSnapshot.create("Player 1", List.of(), 10, 0, 2,
                TurnPhase.ACTIONS_ALLOWED);

        assertEquals(Optional.empty(), snapshot.getWinReason());
    }

    @Test
    public void Create_WithValidValues_ReturnsMatchingSnapshot() {
        GameSnapshot snapshot = GameSnapshot.create(
                "Player 1",
                List.of(CardType.ATTACK, CardType.DEFUSE),
                10,
                0,
                2,
                TurnPhase.ACTIONS_ALLOWED
        );

        assertEquals("Player 1", snapshot.getCurrentPlayerName());
        assertEquals(
                List.of(CardType.ATTACK, CardType.DEFUSE),
                snapshot.getCurrentPlayerHand()
        );
        assertEquals(10, snapshot.getDeckSize());
        assertEquals(0, snapshot.getDiscardPileSize());
        assertEquals(2, snapshot.getAlivePlayerCount());
        assertEquals(TurnPhase.ACTIONS_ALLOWED, snapshot.getPhase());
    }

    @Test
    public void Create_WithActionsAllowedPhase_ReportsOneRemainingTurn() {
        GameSnapshot snapshot = GameSnapshot.create(
                "Player 1", List.of(CardType.SKIP), 10, 0, 2, TurnPhase.ACTIONS_ALLOWED);

        assertEquals(1, snapshot.getRemainingTurns());
    }

    @Test
    public void Create_WithGameOverPhase_ReportsNoRemainingTurns() {
        GameSnapshot snapshot = GameSnapshot.create(
                "Player 1", List.of(CardType.SKIP), 10, 0, 1, TurnPhase.GAME_OVER);

        assertEquals(0, snapshot.getRemainingTurns());
        assertEquals(-1, snapshot.getWinnerIndex().orElse(-1));
    }

    @Test
    public void Create_WithActionsAllowedPhase_ReportsNoWinner() {
        GameSnapshot snapshot = GameSnapshot.create(
                "Player 1", List.of(CardType.SKIP), 10, 0, 2, TurnPhase.ACTIONS_ALLOWED);

        assertEquals(-1, snapshot.getWinnerIndex().orElse(-1));
    }

    @Test
    public void Create_WithEmptyDeck_ReturnsZeroDeckSize() {
        GameSnapshot snapshot = GameSnapshot.create(
                "Player 1",
                List.of(CardType.ATTACK),
                0,
                1,
                2,
                TurnPhase.ACTIONS_ALLOWED
        );

        assertEquals(0, snapshot.getDeckSize());
    }

    @Test
    public void Create_WithNullPlayerName_ThrowsNullPointerException() {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> GameSnapshot.create(
                        null,
                        List.of(CardType.ATTACK),
                        10,
                        0,
                        2,
                        TurnPhase.ACTIONS_ALLOWED
                )
        );

        assertEquals(
                "Current player name must not be null.",
                exception.getMessage()
        );
    }

    @Test
    public void Create_WithNullPlayerHand_ThrowsNullPointerException() {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> GameSnapshot.create(
                        "Player 1",
                        null,
                        10,
                        0,
                        2,
                        TurnPhase.ACTIONS_ALLOWED
                )
        );

        assertEquals(
                "Current player hand must not be null.",
                exception.getMessage()
        );
    }

    @Test
    public void Create_WithNullCardInHand_ThrowsNullPointerException() {
        List<CardType> hand = Arrays.asList(
                CardType.ATTACK,
                null
        );

        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> GameSnapshot.create(
                        "Player 1",
                        hand,
                        10,
                        0,
                        2,
                        TurnPhase.ACTIONS_ALLOWED
                )
        );

        assertEquals(
                "Current player hand must not contain null.",
                exception.getMessage()
        );
    }

    @Test
    public void Create_WithNegativeDeckSize_ThrowsIllegalArgumentException() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> GameSnapshot.create(
                        "Player 1",
                        List.of(CardType.ATTACK),
                        -1,
                        0,
                        2,
                        TurnPhase.ACTIONS_ALLOWED
                )
        );

        assertEquals(
                "Deck size must not be negative.",
                exception.getMessage()
        );
    }

    @Test
    public void Create_WithNegativeDiscardSize_ThrowsIllegalArgumentException() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> GameSnapshot.create(
                        "Player 1",
                        List.of(CardType.ATTACK),
                        10,
                        -1,
                        2,
                        TurnPhase.ACTIONS_ALLOWED
                )
        );

        assertEquals(
                "Discard pile size must not be negative.",
                exception.getMessage()
        );
    }

    @Test
    public void Create_WithNegativeAliveCount_ThrowsIllegalArgumentException() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> GameSnapshot.create(
                        "Player 1",
                        List.of(CardType.ATTACK),
                        10,
                        0,
                        -1,
                        TurnPhase.ACTIONS_ALLOWED
                )
        );

        assertEquals(
                "Alive player count must be at least 1.",
                exception.getMessage()
        );
    }

    @Test
    public void Create_WithZeroAliveCount_ThrowsIllegalArgumentException() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> GameSnapshot.create(
                        "Player 1",
                        List.of(CardType.ATTACK),
                        10,
                        0,
                        0,
                        TurnPhase.ACTIONS_ALLOWED
                )
        );

        assertEquals(
                "Alive player count must be at least 1.",
                exception.getMessage()
        );
    }

    @Test
    public void Create_WithOneAlivePlayer_ReturnsOneAlivePlayer() {
        GameSnapshot snapshot = GameSnapshot.create(
                "Player 1",
                List.of(CardType.ATTACK),
                10,
                0,
                1,
                TurnPhase.ACTIONS_ALLOWED
        );

        assertEquals(1, snapshot.getAlivePlayerCount());
    }

    @Test
    public void Create_WithNullPhase_ThrowsNullPointerException() {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> GameSnapshot.create(
                        "Player 1",
                        List.of(CardType.ATTACK),
                        10,
                        0,
                        2,
                        null
                )
        );

        assertEquals(
                "Turn phase must not be null.",
                exception.getMessage()
        );
    }

    @Test
    public void Create_WithMutableHand_DefensivelyCopiesHand() {
        List<CardType> expectedHand = List.of(
                CardType.ATTACK,
                CardType.DEFUSE
        );
        List<CardType> sourceHand = new ArrayList<>(expectedHand);
        GameSnapshot snapshot = GameSnapshot.create(
                "Player 1",
                sourceHand,
                10,
                0,
                2,
                TurnPhase.ACTIONS_ALLOWED
        );

        sourceHand.clear();

        assertEquals(expectedHand, snapshot.getCurrentPlayerHand());
    }

    @Test
    public void GetCurrentPlayerHand_ReturnsUnmodifiableList() {
        List<CardType> expectedHand = List.of(
                CardType.ATTACK,
                CardType.DEFUSE
        );
        GameSnapshot snapshot = GameSnapshot.create(
                "Player 1",
                expectedHand,
                10,
                0,
                2,
                TurnPhase.ACTIONS_ALLOWED
        );

        assertThrows(
                UnsupportedOperationException.class,
                () -> snapshot.getCurrentPlayerHand().add(CardType.SKIP)
        );
        assertEquals(expectedHand, snapshot.getCurrentPlayerHand());
    }

    @Test
    public void Create_AwaitingDefusePosition_ReturnsAwaitingPhase() {
        GameSnapshot snapshot = GameSnapshot.create(
                "Player 1",
                List.of(CardType.DEFUSE),
                10,
                0,
                2,
                TurnPhase.AWAITING_DEFUSE_POSITION
        );

        assertEquals(
                TurnPhase.AWAITING_DEFUSE_POSITION,
                snapshot.getPhase()
        );
    }

    @Test
    public void Create_WithNonzeroDiscardPile_ReturnsDiscardPileSize() {
        GameSnapshot snapshot = GameSnapshot.create(
                "Player 1",
                List.of(CardType.ATTACK),
                10,
                3,
                2,
                TurnPhase.ACTIONS_ALLOWED
        );

        assertEquals(3, snapshot.getDiscardPileSize());
    }

    @Test
    public void Create_WithoutDiscardDetails_HasNoTopDiscard() {
        GameSnapshot snapshot = GameSnapshot.create(
                "Player 1",
                List.of(CardType.ATTACK),
                10,
                3,
                2,
                TurnPhase.ACTIONS_ALLOWED
        );

        assertTrue(snapshot.getTopDiscard().isEmpty());
    }

    // GSP-36
    @Test
    public void WithPendingFavorTarget_ReturnsTargetSeat() {
        GameSnapshot snapshot = GameSnapshot.create(
                "Player 1",
                List.of(CardType.SKIP),
                10,
                1,
                2,
                TurnPhase.AWAITING_FAVOR_GIFT
        ).withPendingFavorTarget(OptionalInt.of(1));

        assertEquals(OptionalInt.of(1), snapshot.getPendingFavorTargetIndex());
        assertEquals(TurnPhase.AWAITING_FAVOR_GIFT, snapshot.getPhase());
        assertEquals(List.of(CardType.SKIP), snapshot.getCurrentPlayerHand());
    }

    // GSP-37
    @Test
    public void Create_WithoutFavorDetails_HasNoPendingFavorTarget() {
        GameSnapshot snapshot = GameSnapshot.create(
                "Player 1",
                List.of(CardType.ATTACK),
                10,
                0,
                2,
                TurnPhase.ACTIONS_ALLOWED
        );

        assertEquals(OptionalInt.empty(), snapshot.getPendingFavorTargetIndex());
    }

    // GSP-38
    @Test
    public void WithPendingNopeResponder_ReturnsResponderSeat() {
        GameSnapshot snapshot = GameSnapshot.create(
                "Player 1",
                List.of(CardType.SHUFFLE),
                10,
                1,
                2,
                TurnPhase.AWAITING_NOPE
        ).withPendingNopeResponder(OptionalInt.of(1));

        assertEquals(OptionalInt.of(1), snapshot.getNopeResponderIndex());
        assertEquals(OptionalInt.empty(), snapshot.getPendingFavorTargetIndex());
        assertEquals(TurnPhase.AWAITING_NOPE, snapshot.getPhase());
        assertEquals(List.of(CardType.SHUFFLE), snapshot.getCurrentPlayerHand());
    }

    // GSP-39
    @Test
    public void Create_WithoutNopeDetails_HasNoNopeResponder() {
        GameSnapshot snapshot = GameSnapshot.create(
                "Player 1",
                List.of(CardType.ATTACK),
                10,
                0,
                2,
                TurnPhase.ACTIONS_ALLOWED
        );

        assertEquals(OptionalInt.empty(), snapshot.getNopeResponderIndex());
    }

    // GSP-40
    @Test
    public void WithPendingNopeRound_ReturnsTheRoundAndItsFirstResponder() {
        GameSnapshot snapshot = GameSnapshot.create(
                "Player 1",
                List.of(CardType.SHUFFLE),
                10,
                1,
                3,
                TurnPhase.AWAITING_NOPE
        ).withPendingNopeRound(List.of(2, 0));

        assertEquals(List.of(2, 0), snapshot.getNopeRound());
        assertEquals(OptionalInt.of(2), snapshot.getNopeResponderIndex());
    }

    // GSP-41
    @Test
    public void Create_WithoutNopeDetails_HasAnEmptyNopeRound() {
        GameSnapshot snapshot = GameSnapshot.create(
                "Player 1",
                List.of(CardType.ATTACK),
                10,
                0,
                2,
                TurnPhase.ACTIONS_ALLOWED
        );

        assertEquals(List.of(), snapshot.getNopeRound());
    }

    // GSP-42
    @Test
    public void WithEmptyPendingNopeResponder_HasNoNopeRound() {
        GameSnapshot snapshot = GameSnapshot.create(
                "Player 1",
                List.of(CardType.SHUFFLE),
                10,
                1,
                2,
                TurnPhase.ACTIONS_ALLOWED
        ).withPendingNopeResponder(OptionalInt.empty());

        assertEquals(List.of(), snapshot.getNopeRound());
        assertEquals(OptionalInt.empty(), snapshot.getNopeResponderIndex());
    }
}
