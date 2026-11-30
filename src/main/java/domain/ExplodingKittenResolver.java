package domain;

import java.util.Objects;

public class ExplodingKittenResolver {

    public ExplodingKittenResolver(DiscardPile discardPile) {
        Objects.requireNonNull(
                discardPile, "Discard pile must not be null");
    }

    public ExplosionOutcome begin(Player player, Card kitten) {
        return ExplosionOutcome.DEFUSE_POSITION_REQUIRED;
    }
}
