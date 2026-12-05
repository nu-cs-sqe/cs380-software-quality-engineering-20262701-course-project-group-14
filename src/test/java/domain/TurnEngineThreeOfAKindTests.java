package domain;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class TurnEngineThreeOfAKindTests {

    @Test
    void PlayCard_WithThreeTacocatsNamingHeldCard_TakesThatCardAndContinuesTurn() {
        Card first = new Card(CardType.TACOCAT);
        Card second = new Card(CardType.TACOCAT);
        Card third = new Card(CardType.TACOCAT);
        Card kept = new Card(CardType.SKIP);
        Card attack = new Card(CardType.ATTACK);
        Card defuse = new Card(CardType.DEFUSE);
        Player ada = playerWith("Ada", first, second, third, kept);
        Player bo = playerWith("Bo", attack, defuse);
        Deck deck = Deck.fromTopToBottom(List.of(new Card(CardType.SHUFFLE)));
        GameState state = new GameState(List.of(ada, bo), deck);
        TurnEngine engine = engineFor(state);

        PlayResult result = engine.playCard(PlayCommand.triple(0, 1, 2, 1, CardType.DEFUSE));

        assertEquals(PlayStatus.CONTINUE_TURN, result.getStatus());
        assertEquals(PlayFailure.NONE, result.getFailure());
        assertEquals(List.of(CardType.DEFUSE), result.getRevealedCards());
        assertEquals(List.of(kept, defuse), ada.getHand());
        assertEquals(List.of(attack), bo.getHand());
        assertEquals(3, engine.getSnapshot().getDiscardPileSize());
        assertSame(ada, state.getCurrentPlayer());
        assertEquals(TurnPhase.ACTIONS_ALLOWED, engine.getPhase());
        assertEquals(1, engine.getSnapshot().getRemainingTurns());
        assertEquals(1, deck.size());
    }

    @Test
    void PlayCard_WithNamedCardMissing_DiscardsTripleAndTakesNothing() {
        Card kept = new Card(CardType.SKIP);
        Card attack = new Card(CardType.ATTACK);
        Card defuse = new Card(CardType.DEFUSE);
        Player ada = playerWith("Ada", new Card(CardType.TACOCAT), new Card(CardType.TACOCAT),
                new Card(CardType.TACOCAT), kept);
        Player bo = playerWith("Bo", attack, defuse);
        GameState state = twoPlayers(ada, bo);
        TurnEngine engine = engineFor(state);

        PlayResult result = engine.playCard(PlayCommand.triple(0, 1, 2, 1, CardType.NOPE));

        assertEquals(PlayStatus.CONTINUE_TURN, result.getStatus());
        assertEquals(List.of(), result.getRevealedCards());
        assertEquals(List.of(kept), ada.getHand());
        assertEquals(List.of(attack, defuse), bo.getHand());
        assertEquals(3, engine.getSnapshot().getDiscardPileSize());
        assertSame(ada, state.getCurrentPlayer());
    }

    private static Player playerWith(String name, Card... hand) {
        Player player = new Player(name);
        for (Card card : hand) {
            player.addCard(card);
        }
        return player;
    }

    private static TurnEngine engineFor(GameState state) {
        DiscardPile discard = new DiscardPile();
        return new TurnEngine(state, discard, new ExplodingKittenResolver(discard),
                Map.of(), bound -> 0);
    }

    private static GameState twoPlayers(Player current, Player target) {
        return new GameState(List.of(current, target),
                Deck.fromTopToBottom(List.of(new Card(CardType.SHUFFLE))));
    }
}
