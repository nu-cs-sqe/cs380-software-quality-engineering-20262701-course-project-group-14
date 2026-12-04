package controller;

import domain.CardType;
import domain.PlayerSummary;
import java.util.List;
import java.util.OptionalInt;

/** A view that lets the current player pick a Favor target and lets the target pick a gift. */
public interface FavorViewPort extends GamePlayViewPort {
    OptionalInt requestTargetPlayer(List<PlayerSummary> candidates);

    OptionalInt requestFavorGift(PlayerSummary giver, List<CardType> privateHand);
}
