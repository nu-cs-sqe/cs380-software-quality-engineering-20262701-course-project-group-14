package ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

public class DeckStripLayoutTests {
    private static final double DELTA = 1e-9;

    @Test
    public void Create_NegativeCards_Throws() {
        assertThrows(IllegalArgumentException.class, () -> layout(-1));
    }

    @Test
    public void EmptyPile_OneCentredSlot() {
        DeckStripLayout layout = layout(0);

        assertEquals(340.0, layout.holeCenter(0), DELTA);
        assertEquals(0, layout.nearestSlot(0));
        assertEquals(0, layout.nearestSlot(680));
    }

    @Test
    public void PointerOutsideRow_SnapsToTopOrBottom() {
        DeckStripLayout layout = layout(3);

        assertEquals(0, layout.nearestSlot(-1000));
        assertEquals(3, layout.nearestSlot(5000));
    }

    @Test
    public void PointerBetweenTwoGaps_TieGoesToTop() {
        DeckStripLayout layout = layout(3);

        assertEquals(325.0, layout.holeCenter(1), DELTA);
        assertEquals(355.0, layout.holeCenter(2), DELTA);
        assertEquals(1, layout.nearestSlot(340));
        assertEquals(2, layout.nearestSlot(341));
    }

    @Test
    public void GapAtSlotOne_ShiftsOnlyCardsBelowIt() {
        DeckStripLayout layout = layout(3);

        assertEquals(262.0, layout.cardX(0, 1), DELTA);
        assertEquals(348.0, layout.cardX(1, 1), DELTA);
        assertEquals(378.0, layout.cardX(2, 1), DELTA);
    }

    @Test
    public void OneCard_GapsAboveAndBelow() {
        DeckStripLayout layout = layout(1);

        assertEquals(320.0, layout.holeCenter(0), DELTA);
        assertEquals(360.0, layout.holeCenter(1), DELTA);
    }

    @Test
    public void FortyCards_RowFillsWidth() {
        DeckStripLayout layout = layout(40);

        assertEquals(0.0, layout.cardX(0, 40), DELTA);
        assertEquals(652.0, layout.holeCenter(40), DELTA);
    }

    // ---- helpers ----

    private static DeckStripLayout layout(int cards) {
        return new DeckStripLayout(cards, 680, 40, 56, 30);
    }
}
