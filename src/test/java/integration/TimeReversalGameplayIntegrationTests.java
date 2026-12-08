package integration;

import controller.GamePlayController;
import controller.GamePlayViewPort;
import domain.Card;
import domain.CardType;
import domain.Deck;
import domain.GameSnapshot;
import domain.GameState;
import domain.Player;
import domain.TurnEngineFactory;
import domain.TurnPhase;
import java.util.List;
import java.util.OptionalInt;
import java.util.function.IntConsumer;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

public class TimeReversalGameplayIntegrationTests {

    // TR-IT01
    @Test
    public void PlayTimeReversal_ThroughController_ReversesDeckAndShowsNewOrder() {
        Player first = new Player("Player 1");
        Player second = new Player("Player 2");
        Card timeReversal = new Card(CardType.TIME_REVERSAL);
        Card shuffle = new Card(CardType.SHUFFLE);
        Card attack = new Card(CardType.ATTACK);
        first.addCard(timeReversal);
        first.addCard(shuffle);
        second.addCard(attack);

        Deck deck = deckOf(
                new Card(CardType.ATTACK),
                new Card(CardType.SKIP),
                new Card(CardType.FAVOR),
                new Card(CardType.DEFUSE)
        );
        GameState state = new GameState(List.of(first, second), deck);
        RecordingView view = new RecordingView();
        GamePlayController controller = new GamePlayController(
                TurnEngineFactory.create(state),
                view
        );
        controller.initialize();

        view.playCard.accept(0);

        assertEquals(List.of(shuffle), first.getHand());
        assertEquals(List.of(attack), second.getHand());
        assertEquals(
                List.of(
                        CardType.FAVOR,
                        CardType.SKIP,
                        CardType.ATTACK,
                        CardType.DEFUSE
                ),
                cardTypes(deck)
        );
        assertEquals(
                List.of(
                        CardType.FAVOR,
                        CardType.SKIP,
                        CardType.ATTACK
                ),
                view.revealedCards
        );
        assertSame(first, state.getCurrentPlayer());
        assertEquals(1, view.snapshot.getDiscardPileSize());
        assertEquals(
                CardType.TIME_REVERSAL,
                view.snapshot.getTopDiscard().orElseThrow()
        );
        assertEquals(4, view.snapshot.getDeckSize());
        assertEquals(0, view.snapshot.getCurrentPlayerIndex());
        assertEquals(1, view.snapshot.getRemainingTurns());
        assertEquals(TurnPhase.ACTIONS_ALLOWED, view.snapshot.getPhase());
    }

    private static Deck deckOf(Card... cards) {
        Deck deck = new Deck();

        for (CardType type : CardType.values()) {
            deck.removeCards(type, deck.countOf(type));
        }

        deck.addCards(List.of(cards));
        return deck;
    }

    private static List<CardType> cardTypes(Deck deck) {
        return deck.peekTop(deck.size()).stream()
                .map(Card::getType)
                .collect(Collectors.toList());
    }

    private static final class RecordingView implements GamePlayViewPort {
        private IntConsumer playCard;
        private GameSnapshot snapshot;
        private List<CardType> revealedCards = List.of();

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
            throw new AssertionError(
                    "Successful Time Reversal should not show an error message: "
                            + messageKey
            );
        }

        @Override
        public void showFutureCards(List<CardType> cards) {
            revealedCards = List.copyOf(cards);
        }

        @Override
        public OptionalInt requestDefusePosition(
                int minimum,
                int maximum
        ) {
            throw new AssertionError(
                    "Time Reversal should not request a Defuse position."
            );
        }
    }
}
