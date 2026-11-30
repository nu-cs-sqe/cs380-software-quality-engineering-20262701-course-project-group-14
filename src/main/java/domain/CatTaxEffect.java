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
        Objects.requireNonNull(player, "Player must not be null.");
        Objects.requireNonNull(deck, "Deck must not be null.");
        if (!players.contains(player)) {
            throw new IllegalArgumentException("Player must be in the game.");
        }
        findPayer(player).ifPresent(payer -> takeRandomCard(payer, player));
        return new EffectOutcome(false, List.of());
    }

    private Optional<Player> findPayer(Player player) {
        Player payer = null;
        int mostCards = player.getHand().size();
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

    private void takeRandomCard(Player payer, Player player) {
        List<Card> hand = payer.getHand();
        CardType type = hand.get(random.nextInt(hand.size())).getType();
        payer.removeOne(type).ifPresent(player::addCard);
    }
}
