package domain;

import java.util.Objects;

public final class TimeReversalEffect {

    public boolean canPlay(Player player, Deck deck) {
        Objects.requireNonNull(player, "Player must not be null.");
        Objects.requireNonNull(deck, "Deck must not be null.");
        return true;
    }
}
