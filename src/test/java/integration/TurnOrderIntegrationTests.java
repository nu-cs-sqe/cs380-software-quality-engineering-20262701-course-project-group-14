package integration;

import controller.GamePlayController;
import controller.GamePlayViewPort;
import controller.HandoffViewPort;
import domain.Card;
import domain.CardType;
import domain.Deck;
import domain.GameSnapshot;
import domain.GameState;
import domain.Player;
import domain.PlayerSummary;
import domain.TurnEngineFactory;
import domain.TurnPhase;
import java.util.ArrayList;
import java.util.List;
import java.util.OptionalInt;
import java.util.function.IntConsumer;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class TurnOrderIntegrationTests {

    // W9-IT01
    @Test
    public void IT01_ThreePlayersOneEliminated_SkipsEliminatedSeatAndWrapsAround() {
        Player ada = playerWith("Ada", CardType.SKIP);
        Player bo = playerWith("Bo", CardType.ATTACK);
        Player cy = playerWith("Cy", CardType.SKIP);
        Deck deck = deckOf(CardType.TACOCAT, CardType.EXPLODING_KITTEN,
                CardType.CATTERMELON, CardType.BEARD_CAT, CardType.HAIRY_POTATO_CAT);
        GameState state = new GameState(List.of(ada, bo, cy), deck);
        RecordingView view = new RecordingView();
        new GamePlayController(TurnEngineFactory.create(state), view).initialize();

        for (int draw = 0; draw < 5; draw++) {
            view.draw.run();
        }

        assertEquals(List.of("draw.normal-card", "draw.player-eliminated",
                "draw.normal-card", "draw.normal-card", "draw.normal-card"), view.messages);
        assertEquals(List.of("Bo", "Cy", "Ada", "Cy", "Ada"), view.handoffs);
        assertEquals(List.of(1, 2, 0, 2, 0), view.currentSeats);
        assertTrue(bo.isEliminated());
        assertTrue(bo.getHand().isEmpty());
        assertEquals(List.of(CardType.SKIP, CardType.TACOCAT, CardType.BEARD_CAT), typesOf(ada));
        assertEquals(List.of(CardType.SKIP, CardType.CATTERMELON, CardType.HAIRY_POTATO_CAT),
                typesOf(cy));
        GameSnapshot last = view.snapshot;
        assertEquals(TurnPhase.ACTIONS_ALLOWED, last.getPhase());
        assertEquals(2, last.getAlivePlayerCount());
        assertEquals(2, last.getDiscardPileSize());
        assertEquals(0, last.getDeckSize());
        assertEquals(List.of(false, true, false), eliminatedFlags(last));
    }

    // W9-IT09
    @Test
    public void IT09_AttackedPlayerEliminated_NextPlayerGetsOneNormalTurn() {
        Player ada = playerWith("Ada", CardType.ATTACK);
        Player bo = playerWith("Bo", CardType.SKIP);
        Player cy = playerWith("Cy", CardType.SKIP);
        Deck deck = deckOf(CardType.EXPLODING_KITTEN, CardType.TACOCAT,
                CardType.CATTERMELON);
        GameState state = new GameState(List.of(ada, bo, cy), deck);
        RecordingView view = new RecordingView();
        new GamePlayController(TurnEngineFactory.create(state), view).initialize();

        view.playCard.accept(0);

        assertEquals(List.of("Bo"), view.handoffs);
        assertEquals(1, view.snapshot.getCurrentPlayerIndex());
        assertEquals(2, view.snapshot.getRemainingTurns());

        view.draw.run();

        assertTrue(bo.isEliminated());
        assertEquals(List.of("Bo", "Cy"), view.handoffs);
        assertEquals(2, view.snapshot.getCurrentPlayerIndex());
        assertEquals(1, view.snapshot.getRemainingTurns());
        assertEquals(TurnPhase.ACTIONS_ALLOWED, view.snapshot.getPhase());

        view.draw.run();

        assertEquals(List.of("draw.player-eliminated", "draw.normal-card"), view.messages);
        assertEquals(List.of("Bo", "Cy", "Ada"), view.handoffs);
        assertEquals(List.of(1, 2, 0), view.currentSeats);
        assertEquals(List.of(CardType.SKIP, CardType.TACOCAT), typesOf(cy));
        assertEquals(0, view.snapshot.getCurrentPlayerIndex());
        assertEquals(1, view.snapshot.getRemainingTurns());
        assertEquals(1, view.snapshot.getDeckSize());
        assertEquals(3, view.snapshot.getDiscardPileSize());
    }

    private static Player playerWith(String name, CardType... types) {
        Player player = new Player(name);
        for (CardType type : types) {
            player.addCard(new Card(type));
        }
        return player;
    }

    private static Deck deckOf(CardType... topToBottom) {
        Deck deck = new Deck();
        for (CardType type : CardType.values()) {
            deck.removeCards(type, deck.countOf(type));
        }
        List<Card> cards = new ArrayList<>();
        for (CardType type : topToBottom) {
            cards.add(new Card(type));
        }
        deck.addCards(cards);
        return deck;
    }

    private static List<CardType> typesOf(Player player) {
        List<CardType> types = new ArrayList<>();
        for (Card card : player.getHand()) {
            types.add(card.getType());
        }
        return types;
    }

    private static List<Boolean> eliminatedFlags(GameSnapshot snapshot) {
        List<Boolean> flags = new ArrayList<>();
        for (PlayerSummary player : snapshot.getPlayers()) {
            flags.add(player.isEliminated());
        }
        return flags;
    }

    private static final class RecordingView implements GamePlayViewPort, HandoffViewPort {
        private final List<String> messages = new ArrayList<>();
        private final List<String> handoffs = new ArrayList<>();
        private final List<Integer> currentSeats = new ArrayList<>();
        private GameSnapshot snapshot;
        private Runnable draw;
        private IntConsumer playCard;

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
            throw new AssertionError("No player in these scenarios holds a Defuse.");
        }

        @Override
        public void showHandoff(String nextPlayerName, Runnable onReady) {
            handoffs.add(nextPlayerName);
            currentSeats.add(snapshot.getCurrentPlayerIndex());
            onReady.run();
        }
    }
}
