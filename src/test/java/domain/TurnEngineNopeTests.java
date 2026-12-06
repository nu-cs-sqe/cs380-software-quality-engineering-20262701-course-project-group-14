package domain;

import java.util.List;
import java.util.Map;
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
