package controller;

import domain.Card;
import domain.CardType;
import domain.CommandPlayActions;
import domain.Deck;
import domain.DefuseResult;
import domain.DrawResult;
import domain.GameSnapshot;
import domain.GameState;
import domain.PlayCommand;
import domain.PlayFailure;
import domain.PlayResult;
import domain.Player;
import domain.PlayerSummary;
import domain.TurnActions;
import domain.TurnEngineFactory;
import domain.TurnPhase;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.function.IntConsumer;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class GamePlayControllerThreeOfAKindTests {

    @Test
    public void HandlePlay_PickTwoMatchingTacocats_PlaysThreeOfAKindAndShowsReceived() {
        ComboView view = new ComboView();
        view.picked = Optional.of(List.of(2, 3));
        view.target = OptionalInt.of(1);
        view.name = Optional.of(CardType.DEFUSE);
        Player ada = player("Ada", CardType.TACOCAT, CardType.SKIP, CardType.TACOCAT, CardType.TACOCAT);
        Player bo = player("Bo", CardType.ATTACK, CardType.DEFUSE);
        GamePlayController controller = start(view, ada, bo);

        controller.handlePlayCard(0);

        assertEquals(List.of("render:Ada", "pick:0:[2, 3]", "target:[1]", "name:Bo",
                "message:triple.received", "render:Ada"), view.events);
        assertEquals(List.of(CardType.SKIP, CardType.DEFUSE), typesOf(ada));
        assertEquals(List.of(CardType.ATTACK), typesOf(bo));
    }

    @Test
    public void HandlePlay_ThreeOfAKindNamingMissingCard_ShowsMissed() {
        ComboView view = new ComboView();
        view.picked = Optional.of(List.of(1, 2));
        view.target = OptionalInt.of(1);
        view.name = Optional.of(CardType.NOPE);
        Player ada = player("Ada", CardType.TACOCAT, CardType.TACOCAT, CardType.TACOCAT, CardType.SKIP);
        Player bo = player("Bo", CardType.ATTACK, CardType.DEFUSE);
        GamePlayController controller = start(view, ada, bo);

        controller.handlePlayCard(0);

        assertEquals("message:triple.missed", view.events.get(4));
        assertEquals(List.of(CardType.SKIP), typesOf(ada));
        assertEquals(List.of(CardType.ATTACK, CardType.DEFUSE), typesOf(bo));
    }

    @Test
    public void HandlePlay_CardSelectionCancelled_PlaysNothing() {
        ComboView view = new ComboView();
        Player ada = player("Ada", CardType.TACOCAT, CardType.TACOCAT, CardType.TACOCAT);
        Player bo = player("Bo", CardType.DEFUSE);
        GamePlayController controller = start(view, ada, bo);

        controller.handlePlayCard(1);

        assertEquals(List.of("render:Ada", "pick:1:[0, 2]"), view.events);
        assertEquals(3, ada.getHand().size());
        assertEquals(1, bo.getHand().size());
    }

    @Test
    public void HandlePlay_PickOneMoreCat_PlaysAPairAgainstTheChosenTarget() {
        ComboView view = new ComboView();
        view.picked = Optional.of(List.of(2));
        view.target = OptionalInt.of(1);
        Player ada = player("Ada", CardType.TACOCAT, CardType.TACOCAT, CardType.TACOCAT);
        Player bo = player("Bo", CardType.DEFUSE);
        GamePlayController controller = start(view, ada, bo);

        controller.handlePlayCard(0);

        assertEquals(List.of("render:Ada", "pick:0:[1, 2]", "target:[1]", "render:Ada"), view.events);
        assertEquals(List.of(CardType.TACOCAT, CardType.DEFUSE), typesOf(ada));
        assertEquals(List.of(), typesOf(bo));
    }

    @Test
    public void HandlePlay_ThreeSkipsPickingNone_PlaysASingleSkip() {
        ComboView view = new ComboView();
        view.picked = Optional.of(List.of());
        Player ada = player("Ada", CardType.SKIP, CardType.SKIP, CardType.SKIP);
        Player bo = player("Bo", CardType.DEFUSE);
        GamePlayController controller = start(view, ada, bo);

        controller.handlePlayCard(2);

        assertEquals(List.of("render:Ada", "pick:2:[0, 1]", "render:Bo"), view.events);
        assertEquals(List.of(CardType.SKIP, CardType.SKIP), typesOf(ada));
    }

    @Test
    public void HandlePlay_OnlyTwoMatchingCats_DoesNotOpenTheSelection() {
        PairComboView view = new PairComboView();
        Player ada = player("Ada", CardType.TACOCAT, CardType.SKIP, CardType.TACOCAT);
        Player bo = player("Bo", CardType.DEFUSE);
        GamePlayController controller = start(view, ada, bo);

        controller.handlePlayCard(0);

        assertEquals(List.of("render:Ada", "second:0:[2]"), view.events);
    }

    private static final class PairComboView extends ComboView implements CatPairViewPort {
        @Override
        public void requestSecondCard(int firstHandIndex, List<Integer> candidates,
                                      IntConsumer onMatchSelected) {
            events.add("second:" + firstHandIndex + ":" + candidates);
        }
    }

    @Test
    public void HandlePlay_NoOtherPlayerHoldsCards_ShowsFeedbackWithoutAskingForAName() {
        ComboView view = new ComboView();
        view.picked = Optional.of(List.of(1, 2));
        Player ada = player("Ada", CardType.TACOCAT, CardType.TACOCAT, CardType.TACOCAT);
        Player bo = player("Bo");
        GamePlayController controller = start(view, ada, bo);

        controller.handlePlayCard(0);

        assertEquals(List.of("render:Ada", "pick:0:[1, 2]", "message:play.card-not-playable"),
                view.events);
        assertEquals(3, ada.getHand().size());
    }

    @Test
    public void HandlePlay_TargetChooserClosed_PlaysNothing() {
        ComboView view = new ComboView();
        view.picked = Optional.of(List.of(1, 2));
        Player ada = player("Ada", CardType.TACOCAT, CardType.TACOCAT, CardType.TACOCAT);
        Player bo = player("Bo", CardType.DEFUSE);
        GamePlayController controller = start(view, ada, bo);

        controller.handlePlayCard(0);

        assertEquals(List.of("render:Ada", "pick:0:[1, 2]", "target:[1]"), view.events);
        assertEquals(3, ada.getHand().size());
    }

    @Test
    public void HandlePlay_NameChooserClosed_PlaysNothing() {
        ComboView view = new ComboView();
        view.picked = Optional.of(List.of(1, 2));
        view.target = OptionalInt.of(1);
        Player ada = player("Ada", CardType.TACOCAT, CardType.TACOCAT, CardType.TACOCAT);
        Player bo = player("Bo", CardType.DEFUSE);
        GamePlayController controller = start(view, ada, bo);

        controller.handlePlayCard(0);

        assertEquals(List.of("render:Ada", "pick:0:[1, 2]", "target:[1]", "name:Bo"), view.events);
        assertEquals(3, ada.getHand().size());
        assertEquals(1, bo.getHand().size());
    }

    @Test
    public void HandlePlay_TargetSeatNotOffered_PlaysNothing() {
        ComboView view = new ComboView();
        view.picked = Optional.of(List.of(1, 2));
        view.target = OptionalInt.of(0);
        Player ada = player("Ada", CardType.TACOCAT, CardType.TACOCAT, CardType.TACOCAT);
        Player bo = player("Bo", CardType.DEFUSE);
        GamePlayController controller = start(view, ada, bo);

        controller.handlePlayCard(0);

        assertEquals(List.of("render:Ada", "pick:0:[1, 2]", "target:[1]"), view.events);
        assertEquals(3, ada.getHand().size());
    }

    @Test
    public void HandlePlay_ThreeOfAKind_OffersEveryCardExceptTheExplodingKitten() {
        NamesView view = new NamesView();
        view.picked = Optional.of(List.of(1, 2));
        view.target = OptionalInt.of(1);
        Player ada = player("Ada", CardType.TACOCAT, CardType.TACOCAT, CardType.TACOCAT);
        Player bo = player("Bo", CardType.DEFUSE);
        GamePlayController controller = start(view, ada, bo);

        controller.handlePlayCard(0);

        List<CardType> expected = new ArrayList<>(List.of(CardType.values()));
        expected.remove(CardType.EXPLODING_KITTEN);
        assertEquals(expected, view.offered);
    }

    private static final class NamesView extends ComboView {
        private List<CardType> offered;

        @Override
        public Optional<CardType> requestCardName(PlayerSummary owner, List<CardType> names) {
            offered = List.copyOf(names);
            return Optional.empty();
        }
    }

    @Test
    public void HandlePlay_ViewWithoutThreeOfAKind_KeepsThePairFlow() {
        PairOnlyView view = new PairOnlyView();
        Player ada = player("Ada", CardType.TACOCAT, CardType.TACOCAT, CardType.TACOCAT);
        Player bo = player("Bo", CardType.DEFUSE);
        GamePlayController controller = start(view, ada, bo);

        controller.handlePlayCard(0);

        assertEquals(List.of("second:0:[1, 2]"), view.asked);
    }

    private static final class PairOnlyView implements CatPairViewPort {
        private final List<String> asked = new ArrayList<>();

        @Override
        public void requestSecondCard(int firstHandIndex, List<Integer> candidates,
                                      IntConsumer onMatchSelected) {
            asked.add("second:" + firstHandIndex + ":" + candidates);
        }

        @Override
        public OptionalInt requestTargetPlayer(List<PlayerSummary> candidates) {
            throw new AssertionError("The pair flow was not completed.");
        }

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
        }

        @Override
        public void showMessage(String messageKey) {
        }

        @Override
        public void showFutureCards(List<CardType> cards) {
        }

        @Override
        public OptionalInt requestDefusePosition(int minimum, int maximum) {
            return OptionalInt.empty();
        }
    }

    @Test
    public void HandlePlay_EngineRejectsTheTriple_ShowsRejectionInsteadOfMissed() {
        ComboView view = new ComboView();
        view.picked = Optional.of(List.of(1, 2));
        view.target = OptionalInt.of(1);
        view.name = Optional.of(CardType.DEFUSE);
        Player ada = player("Ada", CardType.TACOCAT, CardType.TACOCAT, CardType.TACOCAT);
        Player bo = player("Bo", CardType.DEFUSE);
        Deck deck = new Deck();
        for (CardType type : CardType.values()) {
            deck.removeCards(type, deck.countOf(type));
        }
        TurnActions engine = TurnEngineFactory.create(new GameState(List.of(ada, bo), deck));
        GamePlayController controller = new GamePlayController(new RejectingActions(engine), view);
        controller.initialize();

        controller.handlePlayCard(0);

        assertEquals(List.of("render:Ada", "pick:0:[1, 2]", "target:[1]", "name:Bo",
                "message:play.card-not-playable", "render:Ada"), view.events);
        assertEquals(3, ada.getHand().size());
    }

    /** Delegates to a real engine but rejects every play command with INVALID_TARGET. */
    private static final class RejectingActions implements TurnActions, CommandPlayActions {
        private final TurnActions engine;

        private RejectingActions(TurnActions engine) {
            this.engine = engine;
        }

        @Override
        public PlayResult playCard(PlayCommand command) {
            return PlayResult.rejected(PlayFailure.INVALID_TARGET);
        }

        @Override
        public DrawResult draw() {
            return engine.draw();
        }

        @Override
        public PlayResult playCard(int handIndex) {
            return engine.playCard(handIndex);
        }

        @Override
        public DefuseResult resolveDefuse(int position) {
            return engine.resolveDefuse(position);
        }

        @Override
        public TurnPhase getPhase() {
            return engine.getPhase();
        }

        @Override
        public GameSnapshot getSnapshot() {
            return engine.getSnapshot();
        }
    }

    @Test
    public void HandlePlay_IndexPastTheHand_DoesNotOpenTheSelection() {
        ComboView view = new ComboView();
        Player ada = player("Ada", CardType.TACOCAT, CardType.TACOCAT, CardType.TACOCAT);
        Player bo = player("Bo", CardType.DEFUSE);
        GamePlayController controller = start(view, ada, bo);

        controller.handlePlayCard(3);

        assertEquals(List.of("render:Ada", "message:play.invalid-hand-index", "render:Ada"), view.events);
    }

    @Test
    public void HandlePlay_NegativeIndex_DoesNotOpenTheSelection() {
        ComboView view = new ComboView();
        Player ada = player("Ada", CardType.TACOCAT, CardType.TACOCAT, CardType.TACOCAT);
        Player bo = player("Bo", CardType.DEFUSE);
        GamePlayController controller = start(view, ada, bo);

        controller.handlePlayCard(-1);

        assertEquals(List.of("render:Ada", "message:play.invalid-hand-index", "render:Ada"), view.events);
    }

    @Test
    public void HandlePlay_AfterGameOver_DoesNotOpenTheSelection() {
        ComboView view = new ComboView();
        Player ada = player("Ada");
        Player bo = player("Bo", CardType.TACOCAT, CardType.TACOCAT, CardType.TACOCAT);
        Deck deck = new Deck();
        for (CardType type : CardType.values()) {
            deck.removeCards(type, deck.countOf(type));
        }
        deck.addCards(List.of(new Card(CardType.EXPLODING_KITTEN)));
        TurnActions engine = TurnEngineFactory.create(new GameState(List.of(ada, bo), deck));
        engine.draw();
        GamePlayController controller = new GamePlayController(engine, view);

        controller.handlePlayCard(0);

        assertEquals(List.of("message:game.over", "render:Bo"), view.events);
        assertEquals(3, bo.getHand().size());
    }

    @Test
    public void HandlePlay_ActionsWithoutPlayCommands_DoesNotOpenTheSelection() {
        ComboView view = new ComboView();
        Player ada = player("Ada", CardType.TACOCAT, CardType.TACOCAT, CardType.TACOCAT);
        Player bo = player("Bo", CardType.DEFUSE);
        Deck deck = new Deck();
        for (CardType type : CardType.values()) {
            deck.removeCards(type, deck.countOf(type));
        }
        TurnActions engine = TurnEngineFactory.create(new GameState(List.of(ada, bo), deck));
        GamePlayController controller = new GamePlayController(new SingleCardActions(engine), view);

        controller.handlePlayCard(0);

        assertEquals(List.of("message:play.card-not-playable", "render:Ada"), view.events);
        assertEquals(3, ada.getHand().size());
    }

    /** Offers only the single-card entry of a real engine, without play commands. */
    private static final class SingleCardActions implements TurnActions {
        private final TurnActions engine;

        private SingleCardActions(TurnActions engine) {
            this.engine = engine;
        }

        @Override
        public DrawResult draw() {
            return engine.draw();
        }

        @Override
        public PlayResult playCard(int handIndex) {
            return engine.playCard(handIndex);
        }

        @Override
        public DefuseResult resolveDefuse(int position) {
            return engine.resolveDefuse(position);
        }

        @Override
        public TurnPhase getPhase() {
            return engine.getPhase();
        }

        @Override
        public GameSnapshot getSnapshot() {
            return engine.getSnapshot();
        }
    }

    @Test
    public void HandlePlay_PickedCardNotOffered_PlaysNothing() {
        ComboView view = new ComboView();
        view.picked = Optional.of(List.of(3));
        Player ada = player("Ada", CardType.TACOCAT, CardType.TACOCAT, CardType.TACOCAT, CardType.SKIP);
        Player bo = player("Bo", CardType.DEFUSE);
        GamePlayController controller = start(view, ada, bo);

        controller.handlePlayCard(0);

        assertEquals(List.of("render:Ada", "pick:0:[1, 2]"), view.events);
        assertEquals(4, ada.getHand().size());
    }

    @Test
    public void HandlePlay_CatConfirmedAlone_ShowsFeedbackWithoutPlayingAPair() {
        PairComboView view = new PairComboView();
        view.picked = Optional.of(List.of());
        Player ada = player("Ada", CardType.TACOCAT, CardType.TACOCAT, CardType.TACOCAT);
        Player bo = player("Bo", CardType.DEFUSE);
        GamePlayController controller = start(view, ada, bo);

        controller.handlePlayCard(0);

        assertEquals(List.of("render:Ada", "pick:0:[1, 2]", "message:play.card-not-playable"),
                view.events);
        assertEquals(3, ada.getHand().size());
    }

    @Test
    public void HandlePlay_TwoSkips_ShowsFeedbackBecauseOnlyCatsPair() {
        ComboView view = new ComboView();
        view.picked = Optional.of(List.of(1));
        Player ada = player("Ada", CardType.SKIP, CardType.SKIP, CardType.SKIP);
        Player bo = player("Bo", CardType.DEFUSE);
        GamePlayController controller = start(view, ada, bo);

        controller.handlePlayCard(0);

        assertEquals(List.of("render:Ada", "pick:0:[1, 2]", "message:play.card-not-playable"),
                view.events);
        assertEquals(3, ada.getHand().size());
    }

    @Test
    public void HandlePlay_FourCats_ShowsFeedbackBecauseACardIsExtra() {
        ComboView view = new ComboView();
        view.picked = Optional.of(List.of(1, 2, 3));
        Player ada = player("Ada", CardType.TACOCAT, CardType.TACOCAT, CardType.TACOCAT,
                CardType.TACOCAT);
        Player bo = player("Bo", CardType.DEFUSE);
        GamePlayController controller = start(view, ada, bo);

        controller.handlePlayCard(0);

        assertEquals(List.of("render:Ada", "pick:0:[1, 2, 3]", "message:play.card-not-playable"),
                view.events);
        assertEquals(4, ada.getHand().size());
    }

    @Test
    public void HandlePlay_SameCardPickedTwice_PlaysNothing() {
        ComboView view = new ComboView();
        view.picked = Optional.of(List.of(1, 1));
        Player ada = player("Ada", CardType.TACOCAT, CardType.TACOCAT, CardType.TACOCAT);
        Player bo = player("Bo", CardType.DEFUSE);
        GamePlayController controller = start(view, ada, bo);

        controller.handlePlayCard(0);

        assertEquals(List.of("render:Ada", "pick:0:[1, 2]"), view.events);
        assertEquals(3, ada.getHand().size());
    }

    private static GamePlayController start(GamePlayViewPort view, Player... players) {
        Deck deck = new Deck();
        for (CardType type : CardType.values()) {
            deck.removeCards(type, deck.countOf(type));
        }
        deck.addCards(List.of(new Card(CardType.SHUFFLE)));
        GamePlayController controller = new GamePlayController(
                TurnEngineFactory.create(new GameState(List.of(players), deck)), view);
        controller.initialize();
        return controller;
    }

    private static Player player(String name, CardType... types) {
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

    /** Answers the three-of-a-kind questions from queues and records what it was asked. */
    private static class ComboView implements ThreeOfAKindViewPort {
        final List<String> events = new ArrayList<>();
        Optional<List<Integer>> picked = Optional.empty();
        OptionalInt target = OptionalInt.empty();
        Optional<CardType> name = Optional.empty();

        @Override
        public Optional<List<Integer>> requestMatchingCards(int clickedIndex, List<Integer> candidates) {
            events.add("pick:" + clickedIndex + ":" + candidates);
            return picked;
        }

        @Override
        public OptionalInt requestTargetPlayer(List<PlayerSummary> candidates) {
            List<Integer> seats = new ArrayList<>();
            for (PlayerSummary candidate : candidates) {
                seats.add(candidate.getPlayerIndex());
            }
            events.add("target:" + seats);
            return target;
        }

        @Override
        public Optional<CardType> requestCardName(PlayerSummary owner, List<CardType> names) {
            events.add("name:" + owner.getName());
            return name;
        }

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
            events.add("message:" + messageKey);
        }

        @Override
        public void showFutureCards(List<CardType> cards) {
            events.add("future:" + cards);
        }

        @Override
        public OptionalInt requestDefusePosition(int minimum, int maximum) {
            throw new AssertionError("No Defuse in these scenarios.");
        }
    }
}
