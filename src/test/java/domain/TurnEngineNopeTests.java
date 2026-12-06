package domain;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalInt;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class TurnEngineNopeTests {

    // NW-01
    @Test
    void PlayCard_WithNoNopeHeldByOthers_RunsTheEffectAtOnce() {
        Player ada = playerWith("Ada", CardType.SKIP);
        Player bo = playerWith("Bo", CardType.ATTACK);
        GameState state = gameOf(ada, bo);
        TurnEngine engine = engineFor(state);

        PlayResult result = engine.playCard(0);

        assertEquals(PlayStatus.TURN_ENDED, result.getStatus());
        assertSame(bo, state.getCurrentPlayer());
        assertEquals(TurnPhase.ACTIONS_ALLOWED, engine.getPhase());
    }

    // NW-02
    @Test
    void PlayCard_WithNopeHeldByNextPlayer_OpensWindowBeforeTheEffect() {
        Player ada = playerWith("Ada", CardType.SKIP);
        Player bo = playerWith("Bo", CardType.NOPE);
        GameState state = gameOf(ada, bo);
        TurnEngine engine = engineFor(state);

        PlayResult result = engine.playCard(0);

        assertEquals(PlayStatus.AWAITING_NOPE, result.getStatus());
        assertEquals(PlayFailure.NONE, result.getFailure());
        GameSnapshot snapshot = engine.getSnapshot();
        assertEquals(TurnPhase.AWAITING_NOPE, snapshot.getPhase());
        assertEquals(Optional.of(CardType.SKIP), snapshot.getTopDiscard());
        assertSame(ada, state.getCurrentPlayer());
        assertEquals(1, snapshot.getRemainingTurns());
        assertEquals(List.of(), ada.getHand());
        assertEquals(1, bo.getHand().size());
        assertEquals(OptionalInt.of(1), snapshot.getNopeResponderIndex());
    }

    // NW-03
    @Test
    void PlayCard_WithNopeHeldOnlyByCurrentPlayer_RunsTheEffectAtOnce() {
        Player ada = playerWith("Ada", CardType.SKIP, CardType.NOPE);
        Player bo = playerWith("Bo", CardType.ATTACK);
        GameState state = gameOf(ada, bo);
        TurnEngine engine = engineFor(state);

        PlayResult result = engine.playCard(0);

        assertEquals(PlayStatus.TURN_ENDED, result.getStatus());
        assertSame(bo, state.getCurrentPlayer());
        assertEquals(TurnPhase.ACTIONS_ALLOWED, engine.getPhase());
    }

    // NW-04
    @Test
    void PlayCard_WithNopeHeldOnlyByEliminatedPlayer_RunsTheEffectAtOnce() {
        Player ada = playerWith("Ada", CardType.SKIP);
        Player bo = playerWith("Bo", CardType.NOPE);
        Player cy = playerWith("Cy", CardType.ATTACK);
        bo.eliminate();
        GameState state = gameOf(ada, bo, cy);
        TurnEngine engine = engineFor(state);

        PlayResult result = engine.playCard(0);

        assertEquals(PlayStatus.TURN_ENDED, result.getStatus());
        assertSame(cy, state.getCurrentPlayer());
        assertEquals(TurnPhase.ACTIONS_ALLOWED, engine.getPhase());
    }

    private static Player playerWith(String name, CardType... types) {
        Player player = new Player(name);
        for (CardType type : types) {
            player.addCard(new Card(type));
        }
        return player;
    }

    private static GameState gameOf(Player... players) {
        return new GameState(List.of(players),
                Deck.fromTopToBottom(List.of(new Card(CardType.SHUFFLE), new Card(CardType.FAVOR))));
    }

    private static TurnEngine engineFor(GameState state) {
        DiscardPile discard = new DiscardPile();
        return new TurnEngine(state, discard, new ExplodingKittenResolver(discard),
                Map.of(CardType.SKIP, new SkipEffect(), CardType.SHUFFLE, new ShuffleEffect()),
                bound -> 0);
    }
}
