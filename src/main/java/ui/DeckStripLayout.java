package ui;

/**
 * Geometry of the Kitten placement screen: the draw pile as a row of face-down cards with
 * one open gap. Slot 0 is the top of the draw pile and slot {@code cards} the bottom.
 */
final class DeckStripLayout {
    private final int cards;
    private final double cardWidth;
    private final double gapWidth;
    private final double step;
    private final double left;

    DeckStripLayout(int cards, double width, double cardWidth, double gapWidth, double maxStep) {
        if (cards < 0) {
            throw new IllegalArgumentException("Card count must not be negative.");
        }
        this.cards = cards;
        this.cardWidth = cardWidth;
        this.gapWidth = gapWidth;
        double room = width - cardWidth - gapWidth;
        this.step = cards <= 1 ? 0 : Math.max(0, Math.min(maxStep, room / (cards - 1)));
        double span = cards == 0 ? gapWidth : (cards - 1) * step + cardWidth + gapWidth;
        this.left = (width - span) / 2;
    }

    /** Left edge of {@code card} while the gap is open at {@code slot}. */
    double cardX(int card, int slot) {
        return left + card * step + (card >= slot ? gapWidth : 0);
    }

    /** Horizontal centre of the gap when it is open at {@code slot}. */
    double holeCenter(int slot) {
        double start = slot == 0 ? left : left + (slot - 1) * step + cardWidth;
        double end = slot == cards ? start + gapWidth : left + slot * step + gapWidth;
        return (start + end) / 2;
    }

    /** The slot whose gap centre is closest to {@code x}; a tie goes to the slot nearer the top. */
    int nearestSlot(double x) {
        int best = 0;
        for (int slot = 1; slot <= cards; slot++) {
            if (Math.abs(holeCenter(slot) - x) < Math.abs(holeCenter(best) - x)) {
                best = slot;
            }
        }
        return best;
    }
}
