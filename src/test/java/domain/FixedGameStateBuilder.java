package domain;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Builds a game state with chosen hands and draw-pile order for tests and manual checks. */
public final class FixedGameStateBuilder {
    private final List<String> names = new ArrayList<>();
    private final List<List<CardType>> hands = new ArrayList<>();
    private final List<Boolean> eliminated = new ArrayList<>();
    private List<CardType> deck = List.of();
    private int currentSeat;

    public FixedGameStateBuilder player(String name, CardType... hand) {
        return addSeat(name, hand, false);
    }

    public FixedGameStateBuilder eliminatedPlayer(String name) {
        return addSeat(name, new CardType[0], true);
    }

    private FixedGameStateBuilder addSeat(String name, CardType[] hand, boolean out) {
        names.add(Objects.requireNonNull(name, "Player name must not be null."));
        hands.add(checkedTypes(hand));
        eliminated.add(out);
        return this;
    }

    public FixedGameStateBuilder deck(CardType... topToBottom) {
        deck = checkedTypes(topToBottom);
        return this;
    }

    public FixedGameStateBuilder currentPlayer(int seat) {
        if (seat < 0) {
            throw new IllegalArgumentException("Seat must not be negative.");
        }
        currentSeat = seat;
        return this;
    }

    public GameState build() {
        if (names.isEmpty()) {
            throw new IllegalStateException("At least one player is required.");
        }
        if (currentSeat >= names.size() || eliminated.get(currentSeat)) {
            throw new IllegalStateException(
                    "Current seat " + currentSeat + " must hold a player who is still in the game.");
        }
        List<Player> players = new ArrayList<>();
        for (int seat = 0; seat < names.size(); seat++) {
            players.add(createPlayer(seat));
        }
        GameState state = new GameState(players, Deck.fromTopToBottom(cardsOf(deck)));
        Player current = players.get(currentSeat);
        for (int step = 0; step < players.size() && state.getCurrentPlayer() != current; step++) {
            state.advanceCurrentPlayer();
        }
        return state;
    }

    private Player createPlayer(int seat) {
        Player player = new Player(names.get(seat));
        for (Card card : cardsOf(hands.get(seat))) {
            player.addCard(card);
        }
        if (eliminated.get(seat)) {
            player.eliminate();
        }
        return player;
    }

    private static List<CardType> checkedTypes(CardType[] types) {
        List<CardType> checked = new ArrayList<>();
        for (CardType type : types) {
            checked.add(Objects.requireNonNull(type, "Card type must not be null."));
        }
        return List.copyOf(checked);
    }

    private static List<Card> cardsOf(List<CardType> types) {
        List<Card> cards = new ArrayList<>();
        for (CardType type : types) {
            cards.add(new Card(type));
        }
        return cards;
    }
}
