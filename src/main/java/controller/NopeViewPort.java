package controller;

import domain.CardType;
import domain.NopeDecision;
import domain.PlayerSummary;

/** A view that asks a player who holds a Nope whether to play it on the latest card. */
public interface NopeViewPort extends GamePlayViewPort {
    /** Closing the question without choosing counts as {@link NopeDecision#PASS}. */
    NopeDecision requestNopeResponse(PlayerSummary responder, PlayerSummary cardPlayer, CardType card);
}
