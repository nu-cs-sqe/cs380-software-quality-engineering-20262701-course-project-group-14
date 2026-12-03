package domain;

import java.util.List;

public class StartingHandDealer {

    private static final int CARDS_PER_PLAYER = 7;

    public void deal(List<Player> players, Deck deck, List<Card> playerDefuses) {
        validateCardCounts(players, deck, playerDefuses);
        dealCards(players, deck);
        dealDefuses(players, playerDefuses);
    }

    private static void validateCardCounts(
            List<Player> players, Deck deck, List<Card> playerDefuses) {
        if (deck.size() < CARDS_PER_PLAYER * players.size()) {
            throw new IllegalArgumentException(
                    "Not enough cards in the deck to deal starting hands.");
        }
        if (playerDefuses.size() != players.size()) {
            throw new IllegalArgumentException(
                    "The number of reserved Defuse cards must equal the number of players.");
        }
    }

    private static void dealCards(List<Player> players, Deck deck) {
        for (int round = 0; round < CARDS_PER_PLAYER; round++) {
            for (Player player : players) {
                player.addCard(deck.drawCard());
            }
        }
    }

    private static void dealDefuses(List<Player> players, List<Card> playerDefuses) {
        for (Player player : players) {
            player.addCard(playerDefuses.remove(0));
        }
    }
}
