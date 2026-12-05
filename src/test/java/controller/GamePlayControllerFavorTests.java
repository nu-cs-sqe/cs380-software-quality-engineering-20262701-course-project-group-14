package controller;

import static org.junit.jupiter.api.Assertions.assertEquals;

import domain.Card;
import domain.CardType;
import domain.CommandPlayActions;
import domain.Deck;
import domain.DefuseResult;
import domain.DrawResult;
import domain.FavorActions;
import domain.GameSnapshot;
import domain.GameState;
import domain.PlayCommand;
import domain.PlayFailure;
import domain.PlayResult;
import domain.Player;
import domain.PlayerSummary;
import domain.TurnActions;
import domain.TurnEngine;
import domain.TurnEngineFactory;
import domain.TurnPhase;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.OptionalInt;
import java.util.function.IntConsumer;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

public class GamePlayControllerFavorTests {

    // GPC-FV-01
    @Test
    public void PlayFavor_TargetChooserClosed_OffersOnlyPlayersWithCards() {
        FavorTable table = new FavorTable();

        table.controller.handlePlayCard(0);

        assertEquals(List.of("targets:[1]"), table.view.events);
        assertEquals(List.of(CardType.FAVOR, CardType.SKIP), typesOf(table.ada));
        assertEquals(TurnPhase.ACTIONS_ALLOWED, table.actions.getPhase());
    }

    // GPC-FV-02
    @Test
    public void PlayFavor_NoOpponentHasCards_ShowsRejectionWithoutChooser() {
        Player ada = player("Ada", CardType.FAVOR);
        FavorView view = new FavorView();
        TurnActions actions = TurnEngineFactory.create(
                new GameState(List.of(ada, player("Bo")), deckOf(CardType.SHUFFLE)));

        new GamePlayController(actions, view).handlePlayCard(0);

        assertEquals(List.of("message:play.card-not-playable"), view.events);
        assertEquals(List.of(CardType.FAVOR), typesOf(ada));
    }

    // GPC-FV-03
    @Test
    public void PlayFavor_GiftPickerClosed_HandsOverAndKeepsWaiting() {
        FavorTable table = new FavorTable();
        table.view.targetResponse = OptionalInt.of(1);

        table.controller.handlePlayCard(0);

        assertEquals(List.of("targets:[1]", "render:Ada:AWAITING_FAVOR_GIFT", "handoff:Bo",
                "gift:Bo:[ATTACK, TACOCAT]"), table.view.events);
        assertEquals(TurnPhase.AWAITING_FAVOR_GIFT, table.actions.getPhase());
        assertEquals(List.of(CardType.SKIP), typesOf(table.ada));
        assertEquals(List.of(CardType.ATTACK, CardType.TACOCAT), typesOf(table.bo));
    }

    // GPC-FV-04
    @Test
    public void PlayFavor_ChooserReturnsUnofferedSeat_PlaysNothing() {
        FavorTable table = new FavorTable();
        table.view.targetResponse = OptionalInt.of(0);

        table.controller.handlePlayCard(0);

        assertEquals(List.of("targets:[1]"), table.view.events);
        assertEquals(List.of(CardType.FAVOR, CardType.SKIP), typesOf(table.ada));
        assertEquals(TurnPhase.ACTIONS_ALLOWED, table.actions.getPhase());
    }

    // GPC-FV-05
    @Test
    public void SubmitGift_TargetPicksCard_HandsItOverAndReturnsToRequester() {
        FavorTable table = new FavorTable();
        table.view.targetResponse = OptionalInt.of(1);
        table.view.giftResponses.add(OptionalInt.of(1));

        table.controller.handlePlayCard(0);

        assertEquals(List.of("targets:[1]", "render:Ada:AWAITING_FAVOR_GIFT", "handoff:Bo",
                "gift:Bo:[ATTACK, TACOCAT]", "message:favor.gift-given",
                "render:Ada:ACTIONS_ALLOWED", "handoff:Ada"), table.view.events);
        assertEquals(List.of(CardType.SKIP, CardType.TACOCAT), typesOf(table.ada));
        assertEquals(List.of(CardType.ATTACK), typesOf(table.bo));
    }

    // GPC-FV-06
    @Test
    public void SubmitGift_IndexEqualToHandSize_ShowsErrorAndKeepsWaiting() {
        FavorTable table = new FavorTable();
        table.view.targetResponse = OptionalInt.of(1);
        table.view.giftResponses.add(OptionalInt.of(2));

        table.controller.handlePlayCard(0);

        assertEquals(List.of("targets:[1]", "render:Ada:AWAITING_FAVOR_GIFT", "handoff:Bo",
                "gift:Bo:[ATTACK, TACOCAT]", "message:play.invalid-hand-index",
                "render:Ada:AWAITING_FAVOR_GIFT"), table.view.events);
        assertEquals(TurnPhase.AWAITING_FAVOR_GIFT, table.actions.getPhase());
        assertEquals(List.of(CardType.ATTACK, CardType.TACOCAT), typesOf(table.bo));
    }

    // GPC-FV-07
    @Test
    public void PlayCard_WhileGiftPending_ReopensGiftPicker() {
        FavorTable table = new FavorTable().waitingForGift();
        table.view.giftResponses.add(OptionalInt.of(0));

        table.controller.handlePlayCard(0);

        assertEquals(List.of("handoff:Bo", "gift:Bo:[ATTACK, TACOCAT]", "message:favor.gift-given",
                "render:Ada:ACTIONS_ALLOWED", "handoff:Ada"), table.view.events);
        assertEquals(List.of(CardType.SKIP, CardType.ATTACK), typesOf(table.ada));
    }

    // GPC-FV-08
    @Test
    public void Draw_WhileGiftPending_ShowsPendingMessageAndReopensGiftPicker() {
        FavorTable table = new FavorTable().waitingForGift();

        table.controller.handleDraw();

        assertEquals(List.of("message:draw.pending-action", "render:Ada:AWAITING_FAVOR_GIFT",
                "handoff:Bo", "gift:Bo:[ATTACK, TACOCAT]"), table.view.events);
        assertEquals(List.of(CardType.SKIP), typesOf(table.ada));
        assertEquals(TurnPhase.AWAITING_FAVOR_GIFT, table.actions.getPhase());
    }

    // GPC-FV-09
    @Test
    public void PlayFavor_ViewWithoutFavorChooser_ShowsCardNotPlayable() {
        Player ada = player("Ada", CardType.FAVOR, CardType.SKIP);
        TurnActions actions = TurnEngineFactory.create(new GameState(
                List.of(ada, player("Bo", CardType.ATTACK)), deckOf(CardType.SHUFFLE)));
        PlainView view = new PlainView();

        new GamePlayController(actions, view).handlePlayCard(0);

        assertEquals(List.of("message:play.card-not-playable", "render:Ada:ACTIONS_ALLOWED"),
                view.events);
        assertEquals(List.of(CardType.FAVOR, CardType.SKIP), typesOf(ada));
    }

    // GPC-FV-10
    @Test
    public void HandlePlay_ActionPending_ShowsActionPendingMessage() {
        PlainView view = new PlainView();

        new GamePlayController(new RejectingActions(PlayFailure.ACTION_PENDING), view)
                .handlePlayCard(0);

        assertEquals(List.of("message:play.action-pending", "render:Ada:ACTIONS_ALLOWED"),
                view.events);
    }

    // GPC-FV-11
    @Test
    public void HandlePlay_NoPendingAction_ShowsCardNotPlayable() {
        PlainView view = new PlainView();

        new GamePlayController(new RejectingActions(PlayFailure.NO_PENDING_ACTION), view)
                .handlePlayCard(0);

        assertEquals(List.of("message:play.card-not-playable", "render:Ada:ACTIONS_ALLOWED"),
                view.events);
    }

    // GPC-FV-12
    @Test
    public void HandlePlay_InvalidResponder_ShowsCardNotPlayable() {
        PlainView view = new PlainView();

        new GamePlayController(new RejectingActions(PlayFailure.INVALID_RESPONDER), view)
                .handlePlayCard(0);

        assertEquals(List.of("message:play.card-not-playable", "render:Ada:ACTIONS_ALLOWED"),
                view.events);
    }

    // GPC-FV-13
    @Test
    public void Draw_WithoutPendingFavor_DrawsNormally() {
        FavorTable table = new FavorTable();

        table.controller.handleDraw();

        assertEquals(List.of("message:draw.normal-card", "render:Bo:ACTIONS_ALLOWED", "handoff:Bo"),
                table.view.events);
        assertEquals(List.of(CardType.FAVOR, CardType.SKIP, CardType.SHUFFLE), typesOf(table.ada));
    }

    // GPC-FV-14
    @Test
    public void PlayFavor_ActionsWithoutPlayCommands_PlaysSingleCard() {
        FavorTable table = new FavorTable();
        FavorView view = new FavorView();

        new GamePlayController(new TurnOnlyActions(table.engine()), view).handlePlayCard(0);

        assertEquals(List.of("message:play.card-not-playable", "render:Ada:ACTIONS_ALLOWED"),
                view.events);
        assertEquals(List.of(CardType.FAVOR, CardType.SKIP), typesOf(table.ada));
    }

    // GPC-FV-15
    @Test
    public void PlayFavor_ActionsWithoutFavorGifts_PlaysSingleCard() {
        FavorTable table = new FavorTable();
        FavorView view = new FavorView();

        new GamePlayController(new CommandOnlyActions(table.engine()), view).handlePlayCard(0);

        assertEquals(List.of("message:play.card-not-playable", "render:Ada:ACTIONS_ALLOWED"),
                view.events);
        assertEquals(List.of(CardType.FAVOR, CardType.SKIP), typesOf(table.ada));
    }

    // GPC-FV-16
    @Test
    public void PlayFavor_AfterGameOver_ShowsGameOverWithoutChooser() {
        Player bo = player("Bo", CardType.FAVOR);
        TurnActions actions = TurnEngineFactory.create(new GameState(
                List.of(player("Ada", CardType.SKIP), bo), deckOf(CardType.EXPLODING_KITTEN)));
        FavorView view = new FavorView();
        GamePlayController controller = new GamePlayController(actions, view);
        controller.handleDraw();
        view.events.clear();

        controller.handlePlayCard(0);

        assertEquals(List.of("message:game.over", "render:Bo:GAME_OVER"), view.events);
        assertEquals(List.of(CardType.FAVOR), typesOf(bo));
    }

    // GPC-FV-17
    @Test
    public void PlayFavor_NegativeIndex_ShowsInvalidIndexWithoutChooser() {
        FavorTable table = new FavorTable();

        table.controller.handlePlayCard(-1);

        assertEquals(List.of("message:play.invalid-hand-index", "render:Ada:ACTIONS_ALLOWED"),
                table.view.events);
        assertEquals(List.of(CardType.FAVOR, CardType.SKIP), typesOf(table.ada));
    }

    // GPC-FV-18
    @Test
    public void PlayFavor_IndexEqualToHandSize_ShowsInvalidIndexWithoutChooser() {
        FavorTable table = new FavorTable();

        table.controller.handlePlayCard(2);

        assertEquals(List.of("message:play.invalid-hand-index", "render:Ada:ACTIONS_ALLOWED"),
                table.view.events);
        assertEquals(List.of(CardType.FAVOR, CardType.SKIP), typesOf(table.ada));
    }

    // GPC-FV-19
    @Test
    public void PlayCard_SkipWithFavorChooser_PlaysSkipWithoutChooser() {
        FavorTable table = new FavorTable();

        table.controller.handlePlayCard(1);

        assertEquals(List.of("render:Bo:ACTIONS_ALLOWED", "handoff:Bo"), table.view.events);
        assertEquals(List.of(CardType.FAVOR), typesOf(table.ada));
    }

    // GPC-FV-20
    @Test
    public void PlayFavor_EngineRejectsTarget_ShowsRejectionWithoutGiftPicker() {
        FavorTable table = new FavorTable();
        FavorView view = new FavorView();
        view.targetResponse = OptionalInt.of(1);

        new GamePlayController(new TargetRejectingActions(table.engine()), view).handlePlayCard(0);

        assertEquals(List.of("targets:[1]", "message:play.card-not-playable",
                "render:Ada:ACTIONS_ALLOWED"), view.events);
        assertEquals(List.of(CardType.FAVOR, CardType.SKIP), typesOf(table.ada));
    }

    // GPC-FV-21
    @Test
    public void SubmitGift_ViewWithoutHandoff_AsksTargetDirectly() {
        FavorTable table = new FavorTable();
        ChooserView view = new ChooserView();
        view.targetResponse = OptionalInt.of(1);
        view.giftResponses.add(OptionalInt.of(1));

        new GamePlayController(table.actions, view).handlePlayCard(0);

        assertEquals(List.of("targets:[1]", "render:Ada:AWAITING_FAVOR_GIFT",
                "gift:Bo:[ATTACK, TACOCAT]", "message:favor.gift-given",
                "render:Ada:ACTIONS_ALLOWED"), view.events);
        assertEquals(List.of(CardType.SKIP, CardType.TACOCAT), typesOf(table.ada));
    }

    // ---- helpers ----

    private static Player player(String name, CardType... hand) {
        Player player = new Player(name);
        for (CardType type : hand) {
            player.addCard(new Card(type));
        }
        return player;
    }

    private static List<CardType> typesOf(Player player) {
        return player.getHand().stream().map(Card::getType).collect(Collectors.toList());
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

    /** Ada [FAVOR, SKIP] is current; Bo holds [ATTACK, TACOCAT]; Cy holds no cards. */
    private static final class FavorTable {
        private final Player ada = player("Ada", CardType.FAVOR, CardType.SKIP);
        private final Player bo = player("Bo", CardType.ATTACK, CardType.TACOCAT);
        private final TurnActions actions = TurnEngineFactory.create(new GameState(
                List.of(ada, bo, player("Cy")), deckOf(CardType.SHUFFLE, CardType.NOPE)));
        private final FavorView view = new FavorView();
        private final GamePlayController controller = new GamePlayController(actions, view);

        private TurnEngine engine() {
            return (TurnEngine) actions;
        }

        /** Plays Favor on Bo and closes the gift picker, then forgets the recorded events. */
        private FavorTable waitingForGift() {
            view.targetResponse = OptionalInt.of(1);
            controller.handlePlayCard(0);
            view.events.clear();
            return this;
        }
    }

    /** Records renders and messages in order. */
    private static class PlainView implements GamePlayViewPort {
        protected final List<String> events = new ArrayList<>();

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
            events.add("render:" + snapshot.getCurrentPlayerName() + ":" + snapshot.getPhase());
        }

        @Override
        public void showMessage(String messageKey) {
            events.add("message:" + messageKey);
        }

        @Override
        public void showFutureCards(List<CardType> cards) {
        }

        @Override
        public OptionalInt requestDefusePosition(int minimum, int maximum) {
            throw new AssertionError("No Defuse position is expected.");
        }
    }

    /** Also records the target chooser and the gift picker; has no handoff screen. */
    private static class ChooserView extends PlainView implements FavorViewPort {
        protected OptionalInt targetResponse = OptionalInt.empty();
        protected final Deque<OptionalInt> giftResponses = new ArrayDeque<>();

        @Override
        public OptionalInt requestTargetPlayer(List<PlayerSummary> candidates) {
            events.add("targets:" + candidates.stream().map(PlayerSummary::getPlayerIndex)
                    .collect(Collectors.toList()));
            return targetResponse;
        }

        @Override
        public OptionalInt requestFavorGift(PlayerSummary giver, List<CardType> privateHand) {
            events.add("gift:" + giver.getName() + ":" + privateHand);
            return giftResponses.isEmpty() ? OptionalInt.empty() : giftResponses.poll();
        }
    }

    /** Also records the handoff screens; the ready button is pressed at once. */
    private static final class FavorView extends ChooserView implements HandoffViewPort {
        @Override
        public void showHandoff(String nextPlayerName, Runnable onReady) {
            events.add("handoff:" + nextPlayerName);
            onReady.run();
        }
    }

    /** Rejects every play with one failure; Ada is current with [SKIP]. */
    private static final class RejectingActions implements TurnActions {
        private final PlayFailure failure;

        private RejectingActions(PlayFailure failure) {
            this.failure = failure;
        }

        @Override
        public DrawResult draw() {
            throw new AssertionError("No draw is expected.");
        }

        @Override
        public PlayResult playCard(int handIndex) {
            return PlayResult.rejected(failure);
        }

        @Override
        public DefuseResult resolveDefuse(int position) {
            throw new AssertionError("No Defuse is expected.");
        }

        @Override
        public TurnPhase getPhase() {
            return TurnPhase.ACTIONS_ALLOWED;
        }

        @Override
        public GameSnapshot getSnapshot() {
            return GameSnapshot.create("Ada", List.of(CardType.SKIP), 3, 0, 2,
                    TurnPhase.ACTIONS_ALLOWED);
        }
    }

    /** Passes every call to the real engine; offers only the basic turn actions. */
    private static class TurnOnlyActions implements TurnActions {
        protected final TurnEngine engine;

        private TurnOnlyActions(TurnEngine engine) {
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

    /** Accepts play commands but cannot take Favor gifts. */
    private static final class CommandOnlyActions extends TurnOnlyActions
            implements CommandPlayActions {
        private CommandOnlyActions(TurnEngine engine) {
            super(engine);
        }

        @Override
        public PlayResult playCard(PlayCommand command) {
            return engine.playCard(command);
        }
    }

    /** Supports Favor, but the engine rejects every play command with INVALID_TARGET. */
    private static final class TargetRejectingActions extends TurnOnlyActions
            implements CommandPlayActions, FavorActions {
        private TargetRejectingActions(TurnEngine engine) {
            super(engine);
        }

        @Override
        public PlayResult playCard(PlayCommand command) {
            return PlayResult.rejected(PlayFailure.INVALID_TARGET);
        }

        @Override
        public List<CardType> getFavorChoices(int respondingPlayerIndex) {
            throw new AssertionError("No Favor is pending.");
        }

        @Override
        public PlayResult submitFavorGift(int respondingPlayerIndex, int giftHandIndex) {
            throw new AssertionError("No Favor is pending.");
        }
    }
}
