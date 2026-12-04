package domain;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class SeeTheFutureEffect implements CardEffect {

    @Override
    public boolean canPlay(Player player, Deck deck) {
        Objects.requireNonNull(player, "Player must not be null.");
        Objects.requireNonNull(deck, "Deck must not be null.");
        return true;
    }

    @Override
    public EffectOutcome play(Player player, Deck deck) {
        Objects.requireNonNull(player, "Player must not be null.");
        Objects.requireNonNull(deck, "Deck must not be null.");

        List<CardType> revealedCards = new ArrayList<>();
        for (Card card : deck.peekTop(3)) {
            revealedCards.add(card.getType());
        }
        return new EffectOutcome(false, revealedCards);
    }
}
