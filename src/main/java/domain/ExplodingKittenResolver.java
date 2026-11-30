package domain;

import java.util.Objects;
import java.util.Optional;

public class ExplodingKittenResolver {

    private final DiscardPile discardPile;

    public ExplodingKittenResolver(DiscardPile discardPile) {
        this.discardPile = Objects.requireNonNull(
                discardPile, "Discard pile must not be null");
    }

    public ExplosionOutcome begin(Player player, Card kitten) {
        Objects.requireNonNull(kitten, "Kitten must not be null");
        if (kitten.getType() != CardType.EXPLODING_KITTEN) {
            throw new IllegalArgumentException("Card must be an Exploding Kitten");
        }
        if (player.hasCard(CardType.DEFUSE)) {
            return ExplosionOutcome.DEFUSE_POSITION_REQUIRED;
        }
        player.eliminate();
        discardPile.discardAll(player.removeAllCards());
        discardPile.discard(kitten);
        return ExplosionOutcome.PLAYER_ELIMINATED;
    }

    public DefuseResult defuse(Player player, Card kitten, Deck deck, int position) {
        Objects.requireNonNull(kitten, "Kitten must not be null");
        if (kitten.getType() != CardType.EXPLODING_KITTEN) {
            throw new IllegalArgumentException("Card must be an Exploding Kitten");
        }
        if (position < 0 || position > deck.size()) {
            return DefuseResult.INVALID_POSITION;
        }
        Optional<Card> defuse = player.removeOne(CardType.DEFUSE);
        if (defuse.isEmpty()) {
            return DefuseResult.DEFUSE_NOT_FOUND;
        }
        discardPile.discard(defuse.get());
        deck.insertAt(kitten, position);
        return DefuseResult.DEFUSED;
    }
}
