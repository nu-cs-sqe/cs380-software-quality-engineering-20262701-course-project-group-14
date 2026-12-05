package domain;

import java.util.ArrayList;
import java.util.List;

/** Builds a game state with chosen hands and draw-pile order for tests and manual checks. */
public final class FixedGameStateBuilder {
    private final List<String> names = new ArrayList<>();
    private final List<List<CardType>> hands = new ArrayList<>();
    private List<CardType> deck = List.of();
    private int currentSeat;

    public FixedGameStateBuilder player(String name, CardType... hand) {
        names.add(name);
        hands.add(List.of(hand));
        return this;
    }

    public FixedGameStateBuilder deck(CardType... topToBottom) {
        deck = List.of(topToBottom);
        return this;
    }

    public FixedGameStateBuilder currentPlayer(int seat) {
        currentSeat = seat;
        return this;
    }

    public GameState build() {
        List<Player> players = new ArrayList<>();
        for (int seat = 0; seat < names.size(); seat++) {
            Player player = new Player(names.get(seat));
            for (CardType type : hands.get(seat)) {
                player.addCard(new Card(type));
            }
            players.add(player);
        }
        GameState state = new GameState(players, Deck.fromTopToBottom(cardsOf(deck)));
        Player current = players.get(currentSeat);
        for (int step = 0; step < players.size() && state.getCurrentPlayer() != current; step++) {
            state.advanceCurrentPlayer();
        }
        return state;
    }

    private static List<Card> cardsOf(List<CardType> types) {
        List<Card> cards = new ArrayList<>();
        for (CardType type : types) {
            cards.add(new Card(type));
        }
        return cards;
    }
}
