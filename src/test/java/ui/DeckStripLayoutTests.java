package ui;

import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

public class DeckStripLayoutTests {
    private static final double DELTA = 1e-9;

    @Test
    public void Create_NegativeCards_Throws() {
        assertThrows(IllegalArgumentException.class, () -> layout(-1));
    }

    // ---- helpers ----

    private static DeckStripLayout layout(int cards) {
        return new DeckStripLayout(cards, 680, 40, 56, 30);
    }
}
