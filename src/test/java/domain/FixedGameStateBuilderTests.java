package domain;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class FixedGameStateBuilderTests {

    @Test
    public void Build_WithTwoPlayersAndDeck_ReturnsMatchingStateWithFirstSeatCurrent() {
        GameState state = new FixedGameStateBuilder()
                .player("Ada", CardType.SKIP, CardType.DEFUSE)
                .player("Bo", CardType.ATTACK)
                .deck(CardType.EXPLODING_KITTEN, CardType.TACOCAT)
                .build();

        assertEquals(2, state.getPlayers().size());
        assertEquals("Ada", state.getPlayers().get(0).getName());
        assertEquals("Bo", state.getPlayers().get(1).getName());
        assertEquals(List.of(CardType.SKIP, CardType.DEFUSE), typesOf(state.getPlayers().get(0)));
        assertEquals(List.of(CardType.ATTACK), typesOf(state.getPlayers().get(1)));
        assertSame(state.getPlayers().get(0), state.getCurrentPlayer());
        assertEquals(2, state.getDeck().size());
        assertEquals(CardType.EXPLODING_KITTEN, state.getDeck().drawCard().getType());
        assertEquals(CardType.TACOCAT, state.getDeck().drawCard().getType());
    }

    @Test
    public void Build_WithoutDeck_ReturnsEmptyDeck() {
        GameState state = new FixedGameStateBuilder()
                .player("Ada", CardType.SKIP)
                .player("Bo")
                .build();

        assertEquals(0, state.getDeck().size());
        assertEquals(List.of(), typesOf(state.getPlayers().get(1)));
    }

    @Test
    public void Build_WithSecondSeatCurrent_MakesSecondPlayerCurrent() {
        GameState state = new FixedGameStateBuilder()
                .player("Ada", CardType.SKIP)
                .player("Bo", CardType.ATTACK)
                .currentPlayer(1)
                .build();

        assertSame(state.getPlayers().get(1), state.getCurrentPlayer());
    }

    @Test
    public void Build_WithEliminatedMiddleSeat_SkipsItAndMakesLastSeatCurrent() {
        GameState state = new FixedGameStateBuilder()
                .player("Ada", CardType.SKIP)
                .eliminatedPlayer("Bo")
                .player("Cy", CardType.ATTACK)
                .currentPlayer(2)
                .build();

        Player bo = state.getPlayers().get(1);
        assertTrue(bo.isEliminated());
        assertTrue(bo.getHand().isEmpty());
        assertFalse(state.getPlayers().get(0).isEliminated());
        assertSame(state.getPlayers().get(2), state.getCurrentPlayer());
    }

    @Test
    public void Build_WithCurrentSeatPastLastPlayer_ThrowsIllegalStateException() {
        FixedGameStateBuilder builder = new FixedGameStateBuilder()
                .player("Ada")
                .player("Bo")
                .currentPlayer(2);

        IllegalStateException exception = assertThrows(IllegalStateException.class, builder::build);

        assertEquals("Current seat 2 must hold a player who is still in the game.", exception.getMessage());
    }

    @Test
    public void Build_WithEliminatedCurrentSeat_ThrowsIllegalStateException() {
        FixedGameStateBuilder builder = new FixedGameStateBuilder()
                .player("Ada")
                .eliminatedPlayer("Bo")
                .player("Cy")
                .currentPlayer(1);

        IllegalStateException exception = assertThrows(IllegalStateException.class, builder::build);

        assertEquals("Current seat 1 must hold a player who is still in the game.", exception.getMessage());
    }

    @Test
    public void CurrentPlayer_WithNegativeSeat_ThrowsIllegalArgumentException() {
        FixedGameStateBuilder builder = new FixedGameStateBuilder().player("Ada");

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> builder.currentPlayer(-1));

        assertEquals("Seat must not be negative.", exception.getMessage());
    }

    @Test
    public void Build_WithoutPlayers_ThrowsIllegalStateException() {
        FixedGameStateBuilder builder = new FixedGameStateBuilder().deck(CardType.SKIP);

        IllegalStateException exception = assertThrows(IllegalStateException.class, builder::build);

        assertEquals("At least one player is required.", exception.getMessage());
    }

    @Test
    public void Player_WithNullName_ThrowsNullPointerException() {
        FixedGameStateBuilder builder = new FixedGameStateBuilder();

        NullPointerException exception = assertThrows(NullPointerException.class,
                () -> builder.player(null, CardType.SKIP));

        assertEquals("Player name must not be null.", exception.getMessage());
    }

    @Test
    public void Player_WithNullCardType_ThrowsNullPointerException() {
        FixedGameStateBuilder builder = new FixedGameStateBuilder();

        NullPointerException exception = assertThrows(NullPointerException.class,
                () -> builder.player("Ada", CardType.SKIP, null));

        assertEquals("Card type must not be null.", exception.getMessage());
    }

    @Test
    public void Deck_WithNullCardType_ThrowsNullPointerException() {
        FixedGameStateBuilder builder = new FixedGameStateBuilder().player("Ada");

        NullPointerException exception = assertThrows(NullPointerException.class,
                () -> builder.deck(CardType.EXPLODING_KITTEN, null));

        assertEquals("Card type must not be null.", exception.getMessage());
    }

    @Test
    public void Build_CalledTwice_ReturnsIndependentStatesWithTheSameStart() {
        FixedGameStateBuilder builder = new FixedGameStateBuilder()
                .player("Ada", CardType.SKIP)
                .player("Bo")
                .deck(CardType.TACOCAT, CardType.ATTACK);
        GameState first = builder.build();
        GameState second = builder.build();

        first.getDeck().drawCard();
        first.getPlayers().get(1).addCard(new Card(CardType.DEFUSE));

        assertNotSame(first.getPlayers().get(0), second.getPlayers().get(0));
        assertNotSame(first.getPlayers().get(0).getHand().get(0), second.getPlayers().get(0).getHand().get(0));
        assertEquals(2, second.getDeck().size());
        assertEquals(CardType.TACOCAT, second.getDeck().drawCard().getType());
        assertTrue(second.getPlayers().get(1).getHand().isEmpty());
    }

    private static List<CardType> typesOf(Player player) {
        List<CardType> types = new ArrayList<>();
        for (Card card : player.getHand()) {
            types.add(card.getType());
        }
        return types;
    }
}
