package domain;

import java.util.Objects;

public class ExplodingKittenResolver {

    public ExplodingKittenResolver(DiscardPile discardPile) {
        Objects.requireNonNull(
                discardPile, "Discard pile must not be null");
    }

    public ExplosionOutcome begin(Player player, Card kitten) {
        throw new UnsupportedOperationException("Not implemented yet");
    }
}
