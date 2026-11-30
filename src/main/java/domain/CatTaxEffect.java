package domain;

import java.util.List;
import java.util.Objects;

public final class CatTaxEffect implements CardEffect {

    public CatTaxEffect(List<Player> players, RandomSource random) {
        Objects.requireNonNull(players, "Players must not be null.");
        Objects.requireNonNull(random, "Random source must not be null.");
    }

    @Override
    public boolean canPlay(Player player, Deck deck) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    @Override
    public EffectOutcome play(Player player, Deck deck) {
        throw new UnsupportedOperationException("Not implemented yet");
    }
}
