package domain;

import java.util.Objects;

public class ExplodingKittenResolver {

    private final DiscardPile discardPile;

    public ExplodingKittenResolver(DiscardPile discardPile) {
        this.discardPile = Objects.requireNonNull(
                discardPile, "Discard pile must not be null");
    }

    public ExplosionOutcome begin(Player player, Card kitten) {
        Objects.requireNonNull(kitten, "Kitten must not be null");
        if (player.hasCard(CardType.DEFUSE)) {
            return ExplosionOutcome.DEFUSE_POSITION_REQUIRED;
        }
        player.eliminate();
        discardPile.discardAll(player.removeAllCards());
        discardPile.discard(kitten);
        return ExplosionOutcome.PLAYER_ELIMINATED;
    }
}
