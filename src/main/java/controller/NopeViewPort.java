package controller;

import domain.CardType;
import domain.PlayerSummary;
import java.util.List;
import java.util.OptionalInt;

/** A view that asks every player who may answer the latest card whether one of them plays a Nope. */
public interface NopeViewPort extends GamePlayViewPort {
    /**
     * Returns the seat of the player who plays a Nope, or empty when nobody does.
     * Closing the question counts as nobody.
     */
    OptionalInt requestNope(List<PlayerSummary> holders, PlayerSummary cardPlayer, CardType card);
}
