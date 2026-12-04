package integration;

import controller.GameOverViewPort;
import controller.GamePlayController;
import controller.GameSetupController;
import domain.Card;
import domain.CardType;
import domain.Deck;
import domain.GameSnapshot;
import domain.GameState;
import domain.Player;
import domain.PlayerSummary;
import domain.TurnActions;
import domain.TurnEngineFactory;
import domain.TurnPhase;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.OptionalInt;
import java.util.Queue;
import java.util.function.IntConsumer;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class KittenDefuseIntegrationTests {

    // W9-IT02
    @Test
    public void IT02_DrawKittenWithoutDefuse_EndsGameRejectsActionsAndReturnsToSetup() {
        Player first = new Player("Player 1");
        Player second = new Player("Player 2");
        Card skip = new Card(CardType.SKIP);
        Card attack = new Card(CardType.ATTACK);
        first.addCard(skip);
        second.addCard(attack);
        Card kitten = new Card(CardType.EXPLODING_KITTEN);
        Card tacocat = new Card(CardType.TACOCAT);
        Deck deck = deckOf(kitten, tacocat);
        GameState state = new GameState(List.of(first, second), deck);
        RecordingView view = new RecordingView();
        GamePlayController controller =
                new GamePlayController(TurnEngineFactory.create(state), view);
        List<TurnActions> newGames = new ArrayList<>();
        controller.setOnReturnToSetup(() -> newGames.add(
                TurnEngineFactory.create(new GameSetupController().startGame("2"))));
        controller.initialize();

        view.returnToSetup.run();

        assertTrue(newGames.isEmpty());

        view.draw.run();

        assertEquals(List.of("draw.player-eliminated"), view.messages);
        assertTrue(first.isEliminated());
        assertTrue(first.getHand().isEmpty());
        assertFalse(second.isEliminated());
        assertSame(second, state.getCurrentPlayer());
        GameSnapshot gameOver = view.snapshot;
        assertEquals(TurnPhase.GAME_OVER, gameOver.getPhase());
        assertEquals(OptionalInt.of(1), gameOver.getWinnerIndex());
        assertEquals(2, gameOver.getDiscardPileSize());
        assertEquals(1, gameOver.getDeckSize());
        assertEquals(List.of(true, false), eliminatedFlags(gameOver));

        view.positions.add(OptionalInt.of(0));
        view.draw.run();
        view.playCard.accept(0);
        view.chooseDefusePosition.run();

        assertEquals(List.of("draw.player-eliminated", "game.over", "game.over",
                "defuse.not-awaiting"), view.messages);
        assertEquals(List.of(attack), second.getHand());
        assertEquals(List.of(tacocat), deck.peekTop(deck.size()));
        assertEquals(TurnPhase.GAME_OVER, view.snapshot.getPhase());
        assertEquals(OptionalInt.of(1), view.snapshot.getWinnerIndex());
        assertEquals(2, view.snapshot.getDiscardPileSize());

        view.returnToSetup.run();

        assertEquals(1, newGames.size());
        GameSnapshot newGame = newGames.get(0).getSnapshot();
        assertEquals(TurnPhase.ACTIONS_ALLOWED, newGame.getPhase());
        assertEquals(2, newGame.getAlivePlayerCount());
        assertEquals(8, newGame.getCurrentPlayerHand().size());
        assertEquals(OptionalInt.empty(), newGame.getWinnerIndex());
    }

    // W9-IT03
    @Test
    public void IT03_DefuseKittenAsOnlyCard_ClosingAndInvalidPositionChangeNothing() {
        Player first = new Player("Player 1");
        Player second = new Player("Player 2");
        Card defuse = new Card(CardType.DEFUSE);
        Card skip = new Card(CardType.SKIP);
        Card attack = new Card(CardType.ATTACK);
        first.addCard(defuse);
        first.addCard(skip);
        second.addCard(attack);
        Card kitten = new Card(CardType.EXPLODING_KITTEN);
        Deck deck = deckOf(kitten);
        GameState state = new GameState(List.of(first, second), deck);
        RecordingView view = new RecordingView();
        new GamePlayController(TurnEngineFactory.create(state), view).initialize();

        view.positions.add(OptionalInt.empty());
        view.draw.run();

        assertEquals(List.of("draw.defuse-position-required"), view.messages);
        assertEquals(List.of(List.of(0, 0)), view.positionRanges);
        assertPendingDefuseUnchanged(view, state, deck, List.of(defuse, skip));

        view.draw.run();
        view.playCard.accept(1);

        assertEquals(List.of("draw.defuse-position-required", "draw.pending-defuse",
                "play.defuse-required"), view.messages);
        assertPendingDefuseUnchanged(view, state, deck, List.of(defuse, skip));

        view.positions.add(OptionalInt.of(1));
        view.chooseDefusePosition.run();

        assertEquals("defuse.invalid-position", lastMessage(view));
        assertEquals(List.of(List.of(0, 0), List.of(0, 0)), view.positionRanges);
        assertPendingDefuseUnchanged(view, state, deck, List.of(defuse, skip));

        view.positions.add(OptionalInt.of(0));
        view.chooseDefusePosition.run();

        assertEquals("defuse.success", lastMessage(view));
        assertEquals(3, view.positionRanges.size());
        assertEquals(List.of(skip), first.getHand());
        assertEquals(List.of(attack), second.getHand());
        assertEquals(List.of(kitten), deck.peekTop(deck.size()));
        assertSame(second, state.getCurrentPlayer());
        assertEquals(TurnPhase.ACTIONS_ALLOWED, view.snapshot.getPhase());
        assertEquals(1, view.snapshot.getCurrentPlayerIndex());
        assertEquals(1, view.snapshot.getDiscardPileSize());
        assertEquals(1, view.snapshot.getDeckSize());
        assertTrue(view.positions.isEmpty());
    }

    private static void assertPendingDefuseUnchanged(
            RecordingView view, GameState state, Deck deck, List<Card> firstHand) {
        Player first = state.getPlayers().get(0);
        assertEquals(TurnPhase.AWAITING_DEFUSE_POSITION, view.snapshot.getPhase());
        assertSame(first, state.getCurrentPlayer());
        assertEquals(firstHand, first.getHand());
        assertEquals(0, deck.size());
        assertEquals(0, view.snapshot.getDiscardPileSize());
        assertFalse(first.isEliminated());
    }

    private static String lastMessage(RecordingView view) {
        return view.messages.get(view.messages.size() - 1);
    }

    private static List<Boolean> eliminatedFlags(GameSnapshot snapshot) {
        List<Boolean> flags = new ArrayList<>();
        for (PlayerSummary player : snapshot.getPlayers()) {
            flags.add(player.isEliminated());
        }
        return flags;
    }

    private static Deck deckOf(Card... cards) {
        Deck deck = new Deck();
        for (CardType type : CardType.values()) {
            deck.removeCards(type, deck.countOf(type));
        }
        deck.addCards(List.of(cards));
        return deck;
    }

    private static final class RecordingView implements GameOverViewPort {
        private final List<String> messages = new ArrayList<>();
        private final List<List<Integer>> positionRanges = new ArrayList<>();
        private final Queue<OptionalInt> positions = new ArrayDeque<>();
        private GameSnapshot snapshot;
        private Runnable draw;
        private IntConsumer playCard;
        private Runnable chooseDefusePosition;
        private Runnable returnToSetup;

        @Override
        public void setOnDraw(Runnable action) {
            draw = action;
        }

        @Override
        public void setOnPlayCard(IntConsumer action) {
            playCard = action;
        }

        @Override
        public void setOnChooseDefusePosition(Runnable action) {
            chooseDefusePosition = action;
        }

        @Override
        public void setOnReturnToSetup(Runnable action) {
            returnToSetup = action;
        }

        @Override
        public void render(GameSnapshot gameSnapshot) {
            snapshot = gameSnapshot;
        }

        @Override
        public void showMessage(String messageKey) {
            messages.add(messageKey);
        }

        @Override
        public void showFutureCards(List<CardType> cards) {
            throw new AssertionError("No card in these scenarios reveals the future.");
        }

        @Override
        public OptionalInt requestDefusePosition(int minimum, int maximum) {
            positionRanges.add(List.of(minimum, maximum));
            OptionalInt position = positions.poll();
            if (position == null) {
                throw new AssertionError("Unexpected Defuse position request.");
            }
            return position;
        }
    }
}
