package controller;

import domain.Card;
import domain.CardType;
import domain.Deck;
import domain.GameSnapshot;
import domain.GameState;
import domain.Player;
import domain.PlayerSummary;
import domain.TurnEngineFactory;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.function.IntConsumer;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class GamePlayControllerNopeTests {
    private static final int NOBODY = -1;


    // GPC-NP-01
    @Test
    public void HandlePlay_WhenResponderPasses_AsksOnceAndRunsTheCard() {
        NopeView view = new NopeView(NOBODY);
        Player ada = player("Ada", CardType.SKIP);
        Player bo = player("Bo", CardType.NOPE);
        GamePlayController controller = start(view, ada, bo);

        controller.handlePlayCard(0);

        assertEquals(List.of("render:Ada", "nope:[Bo]:Ada:SKIP", "render:Bo"), view.events);
    }

    // GPC-NP-02
    @Test
    public void HandlePlay_WhenResponderPlaysNope_ShowsCancelledAndKeepsTheTurn() {
        NopeView view = new NopeView(1);
        Player ada = player("Ada", CardType.SKIP);
        Player bo = player("Bo", CardType.NOPE);
        GamePlayController controller = start(view, ada, bo);

        controller.handlePlayCard(0);

        assertEquals(List.of("render:Ada", "nope:[Bo]:Ada:SKIP", "message:nope.cancelled", "render:Ada"),
                view.events);
    }

    // GPC-NP-03
    @Test
    public void HandlePlay_WhenNopeIsNoped_AsksAboutTheNopeAndRunsTheCard() {
        NopeView view = new NopeView(1, 0);
        Player ada = player("Ada", CardType.SKIP, CardType.NOPE);
        Player bo = player("Bo", CardType.NOPE);
        GamePlayController controller = start(view, ada, bo);

        controller.handlePlayCard(0);

        assertEquals(List.of("render:Ada", "nope:[Bo]:Ada:SKIP", "nope:[Ada]:Bo:NOPE", "render:Bo"),
                view.events);
    }

    // GPC-NP-04
    @Test
    public void HandlePlay_WithViewWithoutNopeSupport_PassesForEveryResponder() {
        RecordingView view = new RecordingView();
        Player ada = player("Ada", CardType.SKIP);
        Player bo = player("Bo", CardType.NOPE);
        GamePlayController controller = start(view, ada, bo);

        controller.handlePlayCard(0);

        assertEquals(List.of("render:Ada", "render:Bo"), view.events);
        assertEquals(List.of(CardType.NOPE), typesOf(bo));
    }

    // GPC-NP-05
    @Test
    public void HandlePlay_WhenFavorIsNoped_NeverAsksForAGift() {
        ComboNopeView view = new ComboNopeView(2);
        view.target = OptionalInt.of(1);
        Player ada = player("Ada", CardType.FAVOR);
        Player bo = player("Bo", CardType.ATTACK);
        Player cy = player("Cy", CardType.NOPE);
        GamePlayController controller = start(view, ada, bo, cy);

        controller.handlePlayCard(0);

        assertEquals(List.of("render:Ada", "target", "nope:[Cy]:Ada:FAVOR", "message:nope.cancelled",
                "render:Ada"), view.events);
        assertEquals(List.of(CardType.ATTACK), typesOf(bo));
    }

    // GPC-NP-06
    @Test
    public void HandlePlay_WhenFavorTargetPasses_AsksTheTargetForAGift() {
        ComboNopeView view = new ComboNopeView(NOBODY);
        view.target = OptionalInt.of(1);
        Player ada = player("Ada", CardType.FAVOR);
        Player bo = player("Bo", CardType.ATTACK, CardType.NOPE);
        GamePlayController controller = start(view, ada, bo);

        controller.handlePlayCard(0);

        assertEquals(List.of("render:Ada", "target", "nope:[Bo]:Ada:FAVOR", "render:Ada", "gift:Bo"),
                view.events);
    }

    // GPC-NP-07
    @Test
    public void HandlePlay_WhenCatPairIsNoped_ShowsCancelledAndStealsNothing() {
        ComboNopeView view = new ComboNopeView(1);
        view.picked = Optional.of(List.of(1));
        view.target = OptionalInt.of(1);
        Player ada = player("Ada", CardType.TACOCAT, CardType.TACOCAT, CardType.TACOCAT);
        Player bo = player("Bo", CardType.ATTACK, CardType.NOPE);
        GamePlayController controller = start(view, ada, bo);

        controller.handlePlayCard(0);

        assertEquals(List.of("render:Ada", "pick", "target", "nope:[Bo]:Ada:TACOCAT",
                "message:nope.cancelled", "render:Ada"), view.events);
        assertEquals(List.of(CardType.TACOCAT), typesOf(ada));
        assertEquals(List.of(CardType.ATTACK), typesOf(bo));
    }

    // GPC-NP-08
    @Test
    public void HandlePlay_WhenThreeOfAKindIsNoped_ShowsCancelledInsteadOfMissed() {
        ComboNopeView view = new ComboNopeView(1);
        view.picked = Optional.of(List.of(1, 2));
        view.target = OptionalInt.of(1);
        view.name = Optional.of(CardType.DEFUSE);
        Player ada = player("Ada", CardType.TACOCAT, CardType.TACOCAT, CardType.TACOCAT);
        Player bo = player("Bo", CardType.DEFUSE, CardType.NOPE);
        GamePlayController controller = start(view, ada, bo);

        controller.handlePlayCard(0);

        assertEquals(List.of("render:Ada", "pick", "target", "name", "nope:[Bo]:Ada:TACOCAT",
                "message:nope.cancelled", "render:Ada"), view.events);
        assertEquals(List.of(CardType.DEFUSE), typesOf(bo));
    }

    // GPC-NP-09
    @Test
    public void HandlePlay_WhenSniffTestIsNoped_ShowsOnlyCancelled() {
        NopeView view = new NopeView(1);
        Player ada = player("Ada", CardType.SNIFF_TEST);
        Player bo = player("Bo", CardType.NOPE);
        GamePlayController controller = start(view, ada, bo);

        controller.handlePlayCard(0);

        assertEquals(List.of("render:Ada", "nope:[Bo]:Ada:SNIFF_TEST", "message:nope.cancelled",
                "render:Ada"), view.events);
    }

    // GPC-NP-10
    @Test
    public void HandlePlay_WhenCatTaxIsNoped_ShowsCancelledAndCollectsNothing() {
        NopeView view = new NopeView(1);
        Player ada = player("Ada", CardType.CAT_TAX);
        Player bo = player("Bo", CardType.NOPE, CardType.ATTACK);
        GamePlayController controller = start(view, ada, bo);

        controller.handlePlayCard(0);

        assertEquals(List.of("render:Ada", "nope:[Bo]:Ada:CAT_TAX", "message:nope.cancelled",
                "render:Ada"), view.events);
        assertEquals(List.of(), ada.getHand());
        assertEquals(List.of(CardType.ATTACK), typesOf(bo));
    }

    // GPC-NP-11
    @Test
    public void HandlePlay_WhenSniffTestIsNotNoped_ShowsTheSniffResult() {
        NopeView view = new NopeView(NOBODY);
        Player ada = player("Ada", CardType.SNIFF_TEST);
        Player bo = player("Bo", CardType.NOPE);
        GamePlayController controller = start(view, ada, bo);

        controller.handlePlayCard(0);

        assertEquals(List.of("render:Ada", "nope:[Bo]:Ada:SNIFF_TEST",
                "future:[SHUFFLE]", "message:sniff.safe", "render:Ada"), view.events);
    }

    // GPC-NP-12
    @Test
    public void HandlePlay_NopeOnOwnTurn_ExplainsWhenNopeCanBePlayed() {
        NopeView view = new NopeView();
        Player ada = player("Ada", CardType.NOPE, CardType.SKIP);
        Player bo = player("Bo", CardType.ATTACK);
        GamePlayController controller = start(view, ada, bo);

        controller.handlePlayCard(0);

        assertEquals(List.of("render:Ada", "message:nope.not-now", "render:Ada"), view.events);
        assertEquals(List.of(CardType.NOPE, CardType.SKIP), typesOf(ada));
    }

    // GPC-NP-13
    @Test
    public void HandlePlay_WithTwoNopeHolders_AsksBothInOneQuestion() {
        NopeView view = new NopeView(2, NOBODY);
        Player ada = player("Ada", CardType.SKIP);
        Player bo = player("Bo", CardType.NOPE);
        Player cy = player("Cy", CardType.NOPE);
        GamePlayController controller = start(view, ada, bo, cy);

        controller.handlePlayCard(0);

        assertEquals(List.of("render:Ada", "nope:[Bo,Cy]:Ada:SKIP", "nope:[Bo]:Cy:NOPE",
                "message:nope.cancelled", "render:Ada"), view.events);
        assertEquals(List.of(CardType.NOPE), typesOf(bo));
        assertEquals(List.of(), cy.getHand());
    }

    // GPC-NP-14
    @Test
    public void HandlePlay_WhenNobodyPlaysNope_AsksOnceAndRunsTheCard() {
        NopeView view = new NopeView(NOBODY);
        Player ada = player("Ada", CardType.SKIP);
        Player bo = player("Bo", CardType.NOPE);
        Player cy = player("Cy", CardType.NOPE);
        GamePlayController controller = start(view, ada, bo, cy);

        controller.handlePlayCard(0);

        assertEquals(List.of("render:Ada", "nope:[Bo,Cy]:Ada:SKIP", "render:Bo"), view.events);
        assertEquals(List.of(CardType.NOPE), typesOf(bo));
        assertEquals(List.of(CardType.NOPE), typesOf(cy));
    }

    // GPC-NP-15
    @Test
    public void HandlePlay_WhenAnUnofferedSeatIsChosen_CountsAsNobody() {
        NopeView view = new NopeView(0);
        Player ada = player("Ada", CardType.SKIP, CardType.NOPE);
        Player bo = player("Bo", CardType.NOPE);
        GamePlayController controller = start(view, ada, bo);

        controller.handlePlayCard(0);

        assertEquals(List.of("render:Ada", "nope:[Bo]:Ada:SKIP", "render:Bo"), view.events);
        assertEquals(List.of(CardType.NOPE), typesOf(ada));
    }

    // GPC-NP-16
    @Test
    public void HandlePlay_NopeWhileDefuseIsPending_ShowsTheDefuseMessage() {
        NopeView view = new NopeView();
        Player ada = player("Ada", CardType.DEFUSE, CardType.NOPE);
        Player bo = player("Bo", CardType.ATTACK);
        Deck deck = new Deck();
        for (CardType type : CardType.values()) {
            deck.removeCards(type, deck.countOf(type));
        }
        deck.addCards(List.of(new Card(CardType.EXPLODING_KITTEN), new Card(CardType.SHUFFLE)));
        GamePlayController controller = new GamePlayController(
                TurnEngineFactory.create(new GameState(List.of(ada, bo), deck), bound -> 0), view);
        controller.initialize();
        controller.handleDraw();
        view.events.clear();

        controller.handlePlayCard(1);

        assertEquals(List.of("message:play.defuse-required", "render:Ada"), view.events);
        assertEquals(List.of(CardType.DEFUSE, CardType.NOPE), typesOf(ada));
    }

    // GPC-NP-17
    @Test
    public void HandlePlay_WhenCatTaxRunsButNobodyCanPayAnyMore_ShowsNoPayer() {
        NopeView view = new NopeView(1, 2);
        Player ada = player("Ada", CardType.CAT_TAX, CardType.SKIP);
        Player bo = player("Bo", CardType.NOPE, CardType.ATTACK);
        Player cy = player("Cy", CardType.NOPE);
        GamePlayController controller = start(view, ada, bo, cy);

        controller.handlePlayCard(0);

        assertEquals(List.of("render:Ada", "nope:[Bo,Cy]:Ada:CAT_TAX", "nope:[Cy]:Bo:NOPE",
                "message:cattax.no-payer", "render:Ada"), view.events);
        assertEquals(List.of(CardType.SKIP), typesOf(ada));
    }

    // GPC-NP-18
    @Test
    public void HandlePlay_WhenFavorTargetSpentLastCardOnNope_SaysThereIsNothingToGive() {
        ComboNopeView view = new ComboNopeView(1, 0);
        view.target = OptionalInt.of(1);
        Player ada = player("Ada", CardType.FAVOR, CardType.NOPE);
        Player bo = player("Bo", CardType.NOPE);
        GamePlayController controller = start(view, ada, bo);

        controller.handlePlayCard(0);

        assertEquals(List.of("render:Ada", "target", "nope:[Bo]:Ada:FAVOR", "nope:[Ada]:Bo:NOPE",
                "message:favor.no-cards", "render:Ada"), view.events);
    }

    // GPC-NP-19
    @Test
    public void HandlePlay_WhenCatTaxPlayerAlsoSpendsANope_StillShowsCollected() {
        NopeView view = new NopeView(1, 0);
        Player ada = player("Ada", CardType.CAT_TAX, CardType.NOPE, CardType.SKIP);
        Player bo = player("Bo", CardType.NOPE, CardType.ATTACK, CardType.SHUFFLE, CardType.FAVOR);
        GamePlayController controller = start(view, ada, bo);

        controller.handlePlayCard(0);

        assertEquals(List.of("render:Ada", "nope:[Bo]:Ada:CAT_TAX", "nope:[Ada]:Bo:NOPE",
                "message:cattax.collected", "render:Ada"), view.events);
        assertEquals(List.of(CardType.SKIP, CardType.ATTACK), typesOf(ada));
    }

    // GPC-SH-04
    @Test
    public void HandlePlay_WhenShuffleIsNoped_KeepsSeeTheFuturePreview() {
        NopeView view = new NopeView(NOBODY, 1);
        Player ada = player("Ada", CardType.SEE_THE_FUTURE, CardType.SHUFFLE);
        Player bo = player("Bo", CardType.NOPE);
        GamePlayController controller = start(view, ada, bo);

        controller.handlePlayCard(0);
        controller.handlePlayCard(0);

        assertEquals(List.of(
                "render:Ada",
                "nope:[Bo]:Ada:SEE_THE_FUTURE",
                "future:[SHUFFLE, FAVOR, ATTACK]",
                "render:Ada",
                "nope:[Bo]:Ada:SHUFFLE",
                "message:nope.cancelled",
                "render:Ada"
        ), view.events);
        assertEquals(List.of(), typesOf(ada));
        assertEquals(List.of(), typesOf(bo));
    }

    // GPC-TR-02
    @Test
    public void HandlePlay_WhenTimeReversalIsNoped_DoesNotRevealCards() {
        NopeView view = new NopeView(1);
        Player ada = player("Ada", CardType.TIME_REVERSAL);
        Player bo = player("Bo", CardType.NOPE);
        GamePlayController controller = start(view, ada, bo);

        controller.handlePlayCard(0);

        assertEquals(List.of(
                "render:Ada",
                "nope:[Bo]:Ada:TIME_REVERSAL",
                "message:nope.cancelled",
                "render:Ada"
        ), view.events);
        assertEquals(List.of(), typesOf(ada));
        assertEquals(List.of(), typesOf(bo));
    }

    // GPC-TR-03
    @Test
    public void HandlePlay_WhenTimeReversalNopeIsNoped_RevealsReversedCards() {
        NopeView view = new NopeView(1, 0);
        Player ada = player("Ada", CardType.TIME_REVERSAL, CardType.NOPE);
        Player bo = player("Bo", CardType.NOPE);
        GamePlayController controller = start(view, ada, bo);

        controller.handlePlayCard(0);

        assertEquals(List.of(
                "render:Ada",
                "nope:[Bo]:Ada:TIME_REVERSAL",
                "nope:[Ada]:Bo:NOPE",
                "future:[ATTACK, FAVOR, SHUFFLE]",
                "render:Ada"
        ), view.events);
        assertEquals(List.of(), typesOf(ada));
        assertEquals(List.of(), typesOf(bo));
    }

    private static GamePlayController start(GamePlayViewPort view, Player... players) {
        Deck deck = new Deck();
        for (CardType type : CardType.values()) {
            deck.removeCards(type, deck.countOf(type));
        }
        deck.addCards(List.of(new Card(CardType.SHUFFLE), new Card(CardType.FAVOR),
                new Card(CardType.ATTACK), new Card(CardType.SKIP)));
        GamePlayController controller = new GamePlayController(
                TurnEngineFactory.create(new GameState(List.of(players), deck), bound -> 0), view);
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

    /** Answers Nope questions from a queue and records every call in order. */
    private static class NopeView extends RecordingView implements NopeViewPort {
        final Deque<Integer> answers = new ArrayDeque<>();

        NopeView(int... seats) {
            for (int seat : seats) {
                answers.add(seat);
            }
        }

        @Override
        public OptionalInt requestNope(List<PlayerSummary> holders, PlayerSummary cardPlayer, CardType card) {
            List<String> names = new ArrayList<>();
            for (PlayerSummary holder : holders) {
                names.add(holder.getName());
            }
            events.add("nope:" + names.toString().replace(" ", "") + ":" + cardPlayer.getName() + ":" + card);
            int seat = answers.removeFirst();
            return seat == NOBODY ? OptionalInt.empty() : OptionalInt.of(seat);
        }
    }

    /** Also picks Favor targets and gifts, and three-of-a-kind cards, targets and names. */
    private static final class ComboNopeView extends NopeView implements FavorViewPort, ThreeOfAKindViewPort {
        OptionalInt target = OptionalInt.empty();
        Optional<List<Integer>> picked = Optional.empty();
        Optional<CardType> name = Optional.empty();

        ComboNopeView(int... seats) {
            super(seats);
        }

        @Override
        public OptionalInt requestTargetPlayer(List<PlayerSummary> candidates) {
            events.add("target");
            return target;
        }

        @Override
        public OptionalInt requestFavorGift(PlayerSummary giver, List<CardType> privateHand) {
            events.add("gift:" + giver.getName());
            return OptionalInt.empty();
        }

        @Override
        public Optional<List<Integer>> requestMatchingCards(int clickedIndex, List<Integer> candidates) {
            events.add("pick");
            return picked;
        }

        @Override
        public Optional<CardType> requestCardName(PlayerSummary owner, List<CardType> names) {
            events.add("name");
            return name;
        }
    }

    /** Records every call in order and has no Nope support. */
    private static class RecordingView implements GamePlayViewPort {
        final List<String> events = new ArrayList<>();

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
            events.add("defuse-position");
            return OptionalInt.empty();
        }
    }
}
