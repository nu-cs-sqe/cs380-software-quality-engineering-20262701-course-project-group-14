package domain;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

public final class CatTaxEffect implements CardEffect {
    private final List<Player> players;
    private final RandomSource random;

    public CatTaxEffect(List<Player> players, RandomSource random) {
        this.players = List.copyOf(
                Objects.requireNonNull(players, "Players must not be null."));
        this.random = Objects.requireNonNull(random, "Random source must not be null.");
    }

    @Override
    public boolean canPlay(Player player, Deck deck) {
        validate(player, deck);
        if (!player.hasCard(CardType.CAT_TAX)) {
            return false;
        }
        int handSizeAfterPlaying = player.getHand().size() - 1;
        return findPayer(player, handSizeAfterPlaying).isPresent();
    }

    @Override
    // Reports the collected card so the player can be told whether anyone paid.
    public EffectOutcome play(Player player, Deck deck) {
        validate(player, deck);
        List<CardType> collected = findPayer(player, player.getHand().size())
                .map(payer -> List.of(takeRandomCard(payer, player)))
                .orElse(List.of());
        return new EffectOutcome(false, collected);
    }

    private void validate(Player player, Deck deck) {
        Objects.requireNonNull(player, "Player must not be null.");
        Objects.requireNonNull(deck, "Deck must not be null.");
        if (!players.contains(player)) {
            throw new IllegalArgumentException("Player must be in the game.");
        }
    }

    // Checks players in turn order, so the first tied player pays.
    private Optional<Player> findPayer(Player player, int handSize) {
        Player payer = null;
        int mostCards = handSize;
        int playerIndex = players.indexOf(player);
        for (int offset = 1; offset < players.size(); offset++) {
            Player other = players.get((playerIndex + offset) % players.size());
            if (!other.isEliminated() && other.getHand().size() > mostCards) {
                payer = other;
                mostCards = other.getHand().size();
            }
        }
        return Optional.ofNullable(payer);
    }

    private CardType takeRandomCard(Player payer, Player player) {
        List<Card> hand = payer.getHand();
        CardType type = hand.get(random.nextInt(hand.size())).getType();
        payer.removeOne(type).ifPresent(player::addCard);
        return type;
    }
}
