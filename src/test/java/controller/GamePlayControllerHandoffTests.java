package controller;

import static org.junit.jupiter.api.Assertions.assertEquals;

import domain.Card;
import domain.CardType;
import domain.Deck;
import domain.GameSnapshot;
import domain.GameState;
import domain.Player;
import domain.TurnEngineFactory;
import java.util.ArrayList;
import java.util.List;
import java.util.OptionalInt;
import java.util.function.IntConsumer;
import org.junit.jupiter.api.Test;

public class GamePlayControllerHandoffTests {

    @Test
    public void HandleDraw_TurnPasses_ShowsHandoffForNextPlayer() {
        HandoffView view = new HandoffView();
        GamePlayController controller = start(view, deckOf(CardType.TACOCAT),
                player("Ada"), player("Bo"));

        controller.handleDraw();

        assertEquals(List.of("render:Ada", "render:Bo", "handoff:Bo"), view.events);
    }

    @Test
    public void HandlePlay_SkipPassesTurn_ShowsHandoffForNextPlayer() {
        HandoffView view = new HandoffView();
        GamePlayController controller = start(view, deckOf(CardType.TACOCAT),
                player("Ada", CardType.SKIP), player("Bo"));

        controller.handlePlayCard(0);

        assertEquals(List.of("render:Ada", "render:Bo", "handoff:Bo"), view.events);
    }

    @Test
    public void HandlePlay_RejectedPlay_ShowsNoHandoff() {
        HandoffView view = new HandoffView();
        GamePlayController controller = start(view, deckOf(CardType.TACOCAT),
                player("Ada", CardType.SKIP), player("Bo"));

        controller.handlePlayCard(1);

        assertEquals(List.of("render:Ada", "render:Ada"), view.events);
    }

    @Test
    public void HandleDraw_SecondAttackTurnForSamePlayer_ShowsNoSecondHandoff() {
        HandoffView view = new HandoffView();
        GamePlayController controller = start(view, deckOf(CardType.TACOCAT, CardType.BEARD_CAT),
                player("Ada", CardType.ATTACK), player("Bo"));
        controller.handlePlayCard(0);

        controller.handleDraw();

        assertEquals(List.of("render:Ada", "render:Bo", "handoff:Bo", "render:Bo"), view.events);
    }

    @Test
    public void HandleDraw_DefusedKitten_ShowsHandoffAfterPositionChoice() {
        HandoffView view = new HandoffView();
        view.positionResponse = OptionalInt.of(0);
        GamePlayController controller = start(view, deckOf(CardType.EXPLODING_KITTEN),
                player("Ada", CardType.DEFUSE), player("Bo"));

        controller.handleDraw();

        assertEquals(List.of("render:Ada", "render:Ada", "position", "render:Bo", "handoff:Bo"),
                view.events);
    }

    @Test
    public void HandleDraw_EliminationWithThreePlayers_ShowsHandoffForNextLivingPlayer() {
        HandoffView view = new HandoffView();
        GamePlayController controller = start(view, deckOf(CardType.EXPLODING_KITTEN, CardType.TACOCAT),
                player("Ada"), player("Bo"), player("Cy"));

        controller.handleDraw();

        assertEquals(List.of("render:Ada", "render:Bo", "handoff:Bo"), view.events);
    }

    @Test
    public void HandleDraw_LastOpponentEliminated_ShowsNoHandoff() {
        HandoffView view = new HandoffView();
        GamePlayController controller = start(view, deckOf(CardType.EXPLODING_KITTEN),
                player("Ada"), player("Bo"));

        controller.handleDraw();

        assertEquals(List.of("render:Ada", "render:Bo"), view.events);
    }

    // ---- helpers ----

    private static GamePlayController start(HandoffView view, Deck deck, Player... players) {
        GamePlayController controller = new GamePlayController(
                TurnEngineFactory.create(new GameState(List.of(players), deck)), view);
        controller.initialize();
        return controller;
    }

    private static Player player(String name, CardType... hand) {
        Player player = new Player(name);
        for (CardType type : hand) {
            player.addCard(new Card(type));
        }
        return player;
    }

    /** A deck holding exactly these cards; the first one is drawn first. */
    private static Deck deckOf(CardType... types) {
        Deck deck = new Deck();
        for (CardType type : CardType.values()) {
            deck.removeCards(type, deck.countOf(type));
        }
        for (CardType type : types) {
            deck.addCards(List.of(new Card(type)));
        }
        return deck;
    }

    /** Records renders, position requests and handoff screens in order. */
    private static final class HandoffView implements GamePlayViewPort, HandoffViewPort {
        private final List<String> events = new ArrayList<>();
        private OptionalInt positionResponse = OptionalInt.empty();

        @Override
        public void setOnDraw(Runnable action) {
        }

        @Override
        public void setOnPlayCard(IntConsumer action) {
        }

        @Override
        public void setOnChooseDefusePosition(Runnable action) {
        }

        @Override
        public void render(GameSnapshot snapshot) {
            events.add("render:" + snapshot.getCurrentPlayerName());
        }

        @Override
        public void showMessage(String messageKey) {
        }

        @Override
        public void showFutureCards(List<CardType> cards) {
        }

        @Override
        public OptionalInt requestDefusePosition(int minimum, int maximum) {
            events.add("position");
            return positionResponse;
        }

        @Override
        public void showHandoff(String nextPlayerName, Runnable onReady) {
            events.add("handoff:" + nextPlayerName);
        }
    }
}
