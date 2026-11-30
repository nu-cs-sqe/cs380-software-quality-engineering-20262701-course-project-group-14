package domain;

import java.util.List;
import java.util.Objects;

public final class CatTaxEffect implements CardEffect {
    private final List<Player> players;

    public CatTaxEffect(List<Player> players, RandomSource random) {
        this.players = List.copyOf(
                Objects.requireNonNull(players, "Players must not be null."));
        Objects.requireNonNull(random, "Random source must not be null.");
    }

    @Override
    public boolean canPlay(Player player, Deck deck) {
        Objects.requireNonNull(player, "Player must not be null.");
        Objects.requireNonNull(deck, "Deck must not be null.");
        if (!players.contains(player)) {
            throw new IllegalArgumentException("Player must be in the game.");
        }
        if (!player.hasCard(CardType.CAT_TAX)) {
            return false;
        }
        int handSizeAfterPlaying = player.getHand().size() - 1;
        for (Player other : players) {
            if (other != player && !other.isEliminated()
                    && other.getHand().size() > handSizeAfterPlaying) {
                return true;
            }
        }
        return false;
    }

    @Override
    public EffectOutcome play(Player player, Deck deck) {
        throw new UnsupportedOperationException("Not implemented yet");
    }
}
