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
import domain.TurnEngineFactory;
import domain.TurnPhase;
import java.util.ArrayList;
import java.util.List;
import java.util.OptionalInt;
import java.util.function.IntConsumer;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class ShuffleSeeTheFutureIntegrationTests {

    // W9-IT06
    @Test
    public void IT06_ShuffleThenSeeTheFuture_PreviewMatchesTheDeckAndTheDrawTakesItsFirstCard() {
        Card shuffle = new Card(CardType.SHUFFLE);
        Card seeTheFuture = new Card(CardType.SEE_THE_FUTURE);
        Card attack = new Card(CardType.ATTACK);
        Player ada = playerWith("Ada", shuffle, seeTheFuture);
        Player bo = playerWith("Bo", attack);
        Deck deck = deckOf(
                new Card(CardType.TACOCAT),
                new Card(CardType.BEARD_CAT),
                new Card(CardType.CATTERMELON),
                new Card(CardType.HAIRY_POTATO_CAT),
                new Card(CardType.RAINBOW_RALPHING_CAT)
        );
        List<CardType> cardsBefore = sorted(cardTypes(deck));
        GameState state = new GameState(List.of(ada, bo), deck);
        RecordingView view = new RecordingView();
        new GamePlayController(TurnEngineFactory.create(state), view).initialize();

        view.playCard.accept(0);

        assertEquals(List.of(List.of()), view.futureCards);
        assertEquals(List.of("shuffle.success"), view.messages);
        assertEquals(cardsBefore, sorted(cardTypes(deck)));
        assertActionsAllowedFor(view.snapshot, 0, 1);

        List<CardType> shuffledOrder = cardTypes(deck);
        view.playCard.accept(0);

        List<CardType> preview = view.futureCards.get(1);
        assertEquals(shuffledOrder.subList(0, 3), preview);
        assertEquals(shuffledOrder, cardTypes(deck));
        assertEquals(List.of(), ada.getHand());
        assertActionsAllowedFor(view.snapshot, 0, 2);

        view.draw.run();

        assertEquals(List.of(preview.get(0)), cardTypes(ada.getHand()));
        assertEquals(shuffledOrder.subList(1, 5), cardTypes(deck));
        assertEquals(List.of("Bo"), view.handoffs);
        assertEquals(List.of(attack), bo.getHand());
        assertActionsAllowedFor(view.snapshot, 1, 2);
    }

    private static void assertActionsAllowedFor(GameSnapshot snapshot, int seat, int discards) {
        assertEquals(TurnPhase.ACTIONS_ALLOWED, snapshot.getPhase());
        assertEquals(seat, snapshot.getCurrentPlayerIndex());
        assertEquals(1, snapshot.getRemainingTurns());
        assertEquals(discards, snapshot.getDiscardPileSize());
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

    private static List<CardType> cardTypes(Deck deck) {
        return cardTypes(deck.peekTop(deck.size()));
    }

    private static List<CardType> cardTypes(List<Card> cards) {
        return cards.stream().map(Card::getType).collect(Collectors.toList());
    }

    private static List<CardType> sorted(List<CardType> types) {
        return types.stream().sorted().collect(Collectors.toList());
    }

    private static final class RecordingView implements GamePlayViewPort, HandoffViewPort {
        private final List<String> messages = new ArrayList<>();
        private final List<String> handoffs = new ArrayList<>();
        private final List<List<CardType>> futureCards = new ArrayList<>();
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
            futureCards.add(List.copyOf(cards));
        }

        @Override
        public OptionalInt requestDefusePosition(int minimum, int maximum) {
            throw new AssertionError("No Defuse position is expected.");
        }

        @Override
        public void showHandoff(String nextPlayerName, Runnable onReady) {
            handoffs.add(nextPlayerName);
            onReady.run();
        }
    }
}
