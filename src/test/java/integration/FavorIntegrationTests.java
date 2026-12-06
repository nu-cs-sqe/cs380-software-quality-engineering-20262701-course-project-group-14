package integration;

import controller.FavorViewPort;
import controller.GamePlayController;
import controller.HandoffViewPort;
import domain.Card;
import domain.CardType;
import domain.Deck;
import domain.FavorActions;
import domain.GameSnapshot;
import domain.GameState;
import domain.PlayFailure;
import domain.PlayResult;
import domain.PlayStatus;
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
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class FavorIntegrationTests {

    // W9-IT07
    @Test
    public void IT07_PlayFavor_OnlyValidGiftMovesOneCardAndTurnContinues() {
        Card favor = new Card(CardType.FAVOR);
        Card skip = new Card(CardType.SKIP);
        Card attack = new Card(CardType.ATTACK);
        Card tacocat = new Card(CardType.TACOCAT);
        Player ada = playerWith("Ada", favor, skip);
        Player bo = playerWith("Bo", attack, tacocat);
        Card shuffle = new Card(CardType.SHUFFLE);
        Card nope = new Card(CardType.NOPE);
        Deck deck = deckOf(shuffle, nope);
        GameState state = new GameState(List.of(ada, bo), deck);
        TurnActions actions = TurnEngineFactory.create(state);
        RecordingView view = new RecordingView();
        new GamePlayController(actions, view).initialize();

        view.targets.add(OptionalInt.of(1));
        view.gifts.add(OptionalInt.empty());
        view.playCard.accept(0);

        assertEquals(List.of(List.of(1)), view.targetSeats);
        assertEquals(List.of("Bo"), view.handoffs);
        assertEquals(List.of("Bo:[ATTACK, TACOCAT]"), view.giftRequests);
        assertTrue(view.messages.isEmpty());
        assertWaitingForBo(view, state, deck, List.of(skip), List.of(attack, tacocat));

        view.gifts.add(OptionalInt.empty());
        view.playCard.accept(0);

        assertEquals(List.of("Bo", "Bo"), view.handoffs);
        assertEquals(2, view.giftRequests.size());
        assertTrue(view.messages.isEmpty());
        assertWaitingForBo(view, state, deck, List.of(skip), List.of(attack, tacocat));

        view.gifts.add(OptionalInt.of(2));
        view.draw.run();

        assertEquals(List.of("draw.pending-action", "play.invalid-hand-index"), view.messages);
        assertEquals(3, view.giftRequests.size());
        assertWaitingForBo(view, state, deck, List.of(skip), List.of(attack, tacocat));

        PlayResult wrongResponder = ((FavorActions) actions).submitFavorGift(0, 0);

        assertEquals(PlayStatus.REJECTED, wrongResponder.getStatus());
        assertEquals(PlayFailure.INVALID_RESPONDER, wrongResponder.getFailure());
        assertWaitingForBo(view, state, deck, List.of(skip), List.of(attack, tacocat));

        view.gifts.add(OptionalInt.of(1));
        view.draw.run();

        assertEquals(List.of("draw.pending-action", "play.invalid-hand-index",
                "draw.pending-action", "favor.gift-given"), view.messages);
        assertEquals(List.of("Bo", "Bo", "Bo", "Bo", "Ada"), view.handoffs);
        assertEquals(List.of(skip, tacocat), ada.getHand());
        assertEquals(List.of(attack), bo.getHand());
        assertSame(ada, state.getCurrentPlayer());
        assertEquals(List.of(shuffle, nope), deck.peekTop(deck.size()));
        GameSnapshot afterGift = view.snapshot;
        assertEquals(TurnPhase.ACTIONS_ALLOWED, afterGift.getPhase());
        assertEquals(OptionalInt.empty(), afterGift.getPendingFavorTargetIndex());
        assertEquals(0, afterGift.getCurrentPlayerIndex());
        assertEquals(1, afterGift.getRemainingTurns());
        assertEquals(1, afterGift.getDiscardPileSize());
        assertTrue(view.gifts.isEmpty());

        view.playCard.accept(0);

        assertSame(bo, state.getCurrentPlayer());
        assertEquals(List.of(tacocat), ada.getHand());
        assertEquals(2, view.snapshot.getDiscardPileSize());
        assertEquals("Bo", view.handoffs.get(view.handoffs.size() - 1));
    }

    private static void assertWaitingForBo(RecordingView view, GameState state, Deck deck,
                                           List<Card> adaHand, List<Card> boHand) {
        GameSnapshot snapshot = view.snapshot;
        assertEquals(TurnPhase.AWAITING_FAVOR_GIFT, snapshot.getPhase());
        assertEquals(OptionalInt.of(1), snapshot.getPendingFavorTargetIndex());
        assertEquals(0, snapshot.getCurrentPlayerIndex());
        assertEquals(1, snapshot.getRemainingTurns());
        assertEquals(1, snapshot.getDiscardPileSize());
        assertEquals(adaHand, state.getPlayers().get(0).getHand());
        assertEquals(boHand, state.getPlayers().get(1).getHand());
        assertEquals(2, deck.size());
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

    private static final class RecordingView implements FavorViewPort, HandoffViewPort {
        private final List<String> messages = new ArrayList<>();
        private final List<String> handoffs = new ArrayList<>();
        private final List<List<Integer>> targetSeats = new ArrayList<>();
        private final List<String> giftRequests = new ArrayList<>();
        private final Queue<OptionalInt> targets = new ArrayDeque<>();
        private final Queue<OptionalInt> gifts = new ArrayDeque<>();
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
            throw new AssertionError("No card in this scenario reveals the future.");
        }

        @Override
        public OptionalInt requestDefusePosition(int minimum, int maximum) {
            throw new AssertionError("No Defuse position is expected.");
        }

        @Override
        public OptionalInt requestTargetPlayer(List<PlayerSummary> candidates) {
            List<Integer> seats = new ArrayList<>();
            for (PlayerSummary candidate : candidates) {
                seats.add(candidate.getPlayerIndex());
            }
            targetSeats.add(seats);
            return answer(targets, "target");
        }

        @Override
        public OptionalInt requestFavorGift(PlayerSummary giver, List<CardType> privateHand) {
            giftRequests.add(giver.getName() + ":" + privateHand);
            return answer(gifts, "gift");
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
