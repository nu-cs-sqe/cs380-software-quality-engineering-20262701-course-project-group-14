package domain;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public final class TimeReversalEffect implements CardEffect {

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
        deck.reverseTop(3);
        List<CardType> revealedCards = deck.peekTop(3).stream()
                .map(Card::getType)
                .collect(Collectors.toList());
        return new EffectOutcome(false, revealedCards);
    }
}
