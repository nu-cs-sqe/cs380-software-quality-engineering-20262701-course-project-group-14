package integration;

import controller.FavorViewPort;
import controller.GamePlayController;
import controller.HandoffViewPort;
import controller.NopeViewPort;
import domain.Card;
import domain.CardType;
import domain.Deck;
import domain.GameSnapshot;
import domain.GameState;
import domain.PlayFailure;
import domain.PlayResult;
import domain.PlayStatus;
import domain.Player;
import domain.PlayerSummary;
import domain.TurnEngine;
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
import static org.junit.jupiter.api.Assertions.assertTrue;

public class NopeIntegrationTests {

    // W9-IT08a
    @Test
    public void IT08a_OneNope_CancelsSkipAndTheTurnContinues() {
        Card skip = new Card(CardType.SKIP);
        Card nope = new Card(CardType.NOPE);
        Card tacocat = new Card(CardType.TACOCAT);
        Player ada = playerWith("Ada", skip);
        Player bo = playerWith("Bo", nope, tacocat);
        Deck deck = deckOf(new Card(CardType.BEARD_CAT), new Card(CardType.CATTERMELON));
        GameState state = new GameState(List.of(ada, bo), deck);
        RecordingView view = startGame(state);

        view.nopes.add(OptionalInt.of(1));
        view.playCard.accept(0);

        assertEquals(List.of("Ada:SKIP:[1]"), view.nopeRequests);
        assertEquals(List.of("nope.cancelled"), view.messages);
        assertTrue(view.handoffs.isEmpty());
        assertEquals(List.of(), ada.getHand());
        assertEquals(List.of(tacocat), bo.getHand());
        assertEquals(2, deck.size());
        assertTurnContinues(view.snapshot, 0, 2);
    }

    // W9-IT08b
    @Test
    public void IT08b_TwoNopes_RestoreSkipAndTheTurnPasses() {
        Card skip = new Card(CardType.SKIP);
        Card adaNope = new Card(CardType.NOPE);
        Card boNope = new Card(CardType.NOPE);
        Player ada = playerWith("Ada", skip, adaNope);
        Player bo = playerWith("Bo", boNope);
        Deck deck = deckOf(new Card(CardType.BEARD_CAT), new Card(CardType.CATTERMELON));
        GameState state = new GameState(List.of(ada, bo), deck);
        RecordingView view = startGame(state);

        view.nopes.add(OptionalInt.of(1));
        view.nopes.add(OptionalInt.of(0));
        view.playCard.accept(0);

        assertEquals(List.of("Ada:SKIP:[1]", "Bo:NOPE:[0]"), view.nopeRequests);
        assertTrue(view.messages.stream().noneMatch("nope.cancelled"::equals));
        assertEquals(List.of("Bo"), view.handoffs);
        assertEquals(List.of(), ada.getHand());
        assertEquals(List.of(), bo.getHand());
        assertEquals(2, deck.size());
        GameSnapshot snapshot = view.snapshot;
        assertEquals(TurnPhase.ACTIONS_ALLOWED, snapshot.getPhase());
        assertEquals(1, snapshot.getCurrentPlayerIndex());
        assertEquals(3, snapshot.getDiscardPileSize());
        assertEquals(CardType.NOPE, snapshot.getTopDiscard().orElseThrow());
    }

    // W9-IT08c
    @Test
    public void IT08c_ClosingTheQuestion_CountsAsNobodyAndSkipTakesEffect() {
        Card skip = new Card(CardType.SKIP);
        Card nope = new Card(CardType.NOPE);
        Player ada = playerWith("Ada", skip);
        Player bo = playerWith("Bo", nope);
        Deck deck = deckOf(new Card(CardType.BEARD_CAT), new Card(CardType.CATTERMELON));
        GameState state = new GameState(List.of(ada, bo), deck);
        RecordingView view = startGame(state);

        view.nopes.add(OptionalInt.empty());
        view.playCard.accept(0);

        assertEquals(List.of("Ada:SKIP:[1]"), view.nopeRequests);
        assertEquals(List.of("Bo"), view.handoffs);
        assertEquals(List.of(), ada.getHand());
        assertEquals(List.of(nope), bo.getHand());
        assertEquals(2, deck.size());
        GameSnapshot snapshot = view.snapshot;
        assertEquals(TurnPhase.ACTIONS_ALLOWED, snapshot.getPhase());
        assertEquals(1, snapshot.getCurrentPlayerIndex());
        assertEquals(1, snapshot.getDiscardPileSize());
        assertEquals(CardType.SKIP, snapshot.getTopDiscard().orElseThrow());
    }

    // W9-IT08d
    @Test
    public void IT08d_WrongResponder_IsRejectedAndChangesNothing() {
        Card skip = new Card(CardType.SKIP);
        Card boNope = new Card(CardType.NOPE);
        Card cyNope = new Card(CardType.NOPE);
        Player ada = playerWith("Ada", skip);
        Player bo = playerWith("Bo", boNope);
        Player cy = playerWith("Cy", cyNope);
        Deck deck = deckOf(new Card(CardType.BEARD_CAT), new Card(CardType.CATTERMELON));
        GameState state = new GameState(List.of(ada, bo, cy), deck);
        TurnEngine engine = TurnEngineFactory.create(state, bound -> 0);

        assertEquals(PlayStatus.AWAITING_NOPE, engine.playCard(0).getStatus());
        PlayResult wrong = engine.respondToNope(2, true);

        assertEquals(PlayStatus.REJECTED, wrong.getStatus());
        assertEquals(PlayFailure.INVALID_RESPONDER, wrong.getFailure());
        assertEquals(List.of(cyNope), cy.getHand());
        GameSnapshot waiting = engine.getSnapshot();
        assertEquals(TurnPhase.AWAITING_NOPE, waiting.getPhase());
        assertEquals(List.of(1, 2), waiting.getNopeRound());
        assertEquals(1, waiting.getDiscardPileSize());

        engine.respondToNope(1, false);
        PlayResult resolved = engine.respondToNope(2, false);

        assertEquals(PlayStatus.TURN_ENDED, resolved.getStatus());
        assertEquals(1, engine.getSnapshot().getCurrentPlayerIndex());
        assertEquals(List.of(boNope), bo.getHand());
        assertEquals(List.of(cyNope), cy.getHand());
    }

    // W9-IT08e
    @Test
    public void IT08e_NopedFavor_DoesNotAskForAGift() {
        Card favor = new Card(CardType.FAVOR);
        Card nope = new Card(CardType.NOPE);
        Card attack = new Card(CardType.ATTACK);
        Player ada = playerWith("Ada", favor);
        Player bo = playerWith("Bo", nope, attack);
        Deck deck = deckOf(new Card(CardType.BEARD_CAT), new Card(CardType.CATTERMELON));
        GameState state = new GameState(List.of(ada, bo), deck);
        RecordingView view = startGame(state);

        view.targets.add(OptionalInt.of(1));
        view.nopes.add(OptionalInt.of(1));
        view.playCard.accept(0);

        assertEquals(List.of("Ada:FAVOR:[1]"), view.nopeRequests);
        assertTrue(view.giftRequests.isEmpty());
        assertEquals(List.of("nope.cancelled"), view.messages);
        assertEquals(List.of(), ada.getHand());
        assertEquals(List.of(attack), bo.getHand());
        assertTurnContinues(view.snapshot, 0, 2);
    }

    private static RecordingView startGame(GameState state) {
        RecordingView view = new RecordingView();
        new GamePlayController(TurnEngineFactory.create(state), view).initialize();
        return view;
    }

    private static void assertTurnContinues(GameSnapshot snapshot, int seat, int discards) {
        assertEquals(TurnPhase.ACTIONS_ALLOWED, snapshot.getPhase());
        assertEquals(seat, snapshot.getCurrentPlayerIndex());
        assertEquals(1, snapshot.getRemainingTurns());
        assertEquals(discards, snapshot.getDiscardPileSize());
        assertEquals(CardType.NOPE, snapshot.getTopDiscard().orElseThrow());
    }

    private static Player playerWith(String name, Card... cards) {
        Player player = new Player(name);
        for (Card card : cards) {
            player.addCard(card);
        }
        return player;
    }

    private static Deck deckOf(Card... cards) {
        Deck deck = new Deck();
        for (CardType type : CardType.values()) {
            deck.removeCards(type, deck.countOf(type));
        }
        deck.addCards(List.of(cards));
        return deck;
    }

    private static final class RecordingView implements FavorViewPort, NopeViewPort, HandoffViewPort {
        private final List<String> messages = new ArrayList<>();
        private final List<String> handoffs = new ArrayList<>();
        private final List<String> nopeRequests = new ArrayList<>();
        private final List<String> giftRequests = new ArrayList<>();
        private final Queue<OptionalInt> nopes = new ArrayDeque<>();
        private final Queue<OptionalInt> targets = new ArrayDeque<>();
        private GameSnapshot snapshot;
        private IntConsumer playCard;

        @Override
        public void setOnDraw(Runnable action) {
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
            throw new AssertionError("No card in this scenario reveals the future.");
        }

        @Override
        public OptionalInt requestDefusePosition(int minimum, int maximum) {
            throw new AssertionError("No Defuse position is expected.");
        }

        @Override
        public OptionalInt requestNope(List<PlayerSummary> holders, PlayerSummary cardPlayer,
                                       CardType card) {
            List<Integer> seats = new ArrayList<>();
            for (PlayerSummary holder : holders) {
                seats.add(holder.getPlayerIndex());
            }
            nopeRequests.add(cardPlayer.getName() + ":" + card + ":" + seats);
            return answer(nopes, "Nope");
        }

        @Override
        public OptionalInt requestTargetPlayer(List<PlayerSummary> candidates) {
            return answer(targets, "target");
        }

        @Override
        public OptionalInt requestFavorGift(PlayerSummary giver, List<CardType> privateHand) {
            giftRequests.add(giver.getName() + ":" + privateHand);
            throw new AssertionError("A Noped Favor must not ask for a gift.");
        }

        @Override
        public void showHandoff(String nextPlayerName, Runnable onReady) {
            handoffs.add(nextPlayerName);
            onReady.run();
        }

        private static OptionalInt answer(Queue<OptionalInt> answers, String request) {
            OptionalInt answer = answers.poll();
            if (answer == null) {
                throw new AssertionError("Unexpected " + request + " request.");
            }
            return answer;
        }
    }
}
