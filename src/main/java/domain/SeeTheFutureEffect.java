package domain;

public final class SeeTheFutureEffect implements CardEffect {

    @Override
    public boolean canPlay(Player player, Deck deck) {
        return true;
    }

    @Override
    public EffectOutcome play(Player player, Deck deck) {
        throw new UnsupportedOperationException("Not implemented.");
    }
}
