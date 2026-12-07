package controller;

import domain.CardType;
import domain.PlayerSummary;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;

/**
 * A view that offers three of a kind when the current player holds three or more cards with
 * one title, and asks for its target and the card the player names.
 */
public interface ThreeOfAKindViewPort extends GamePlayViewPort {
    /**
     * Lets the player pick more cards with the same title as the clicked one. Returns the
     * chosen hand indices from {@code candidates} (possibly none), or empty to cancel.
     */
    Optional<List<Integer>> requestMatchingCards(int clickedIndex, List<Integer> candidates);

    OptionalInt requestTargetPlayer(List<PlayerSummary> candidates);

    Optional<CardType> requestCardName(PlayerSummary owner, List<CardType> names);
}
