package domain;

import java.util.Objects;

public class ExplodingKittenResolver {

    public ExplodingKittenResolver(DiscardPile discardPile) {
        Objects.requireNonNull(
                discardPile, "Discard pile must not be null");
    }
}
