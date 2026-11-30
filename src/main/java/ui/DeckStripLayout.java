package ui;

/**
 * Geometry of the Kitten placement screen: the draw pile as a row of face-down cards with
 * one open gap. Slot 0 is the top of the draw pile and slot {@code cards} the bottom.
 */
final class DeckStripLayout {
    DeckStripLayout(int cards, double width, double cardWidth, double gapWidth, double maxStep) {
        if (cards < 0) {
            throw new IllegalArgumentException("Card count must not be negative.");
        }
    }
}
