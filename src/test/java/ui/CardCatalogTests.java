package ui;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class CardCatalogTests {

    @Test
    public void IsWired_WithSeeTheFuture_ReturnsTrue() {
        CardCatalog.Info info = CardCatalog.lookup("SEE_THE_FUTURE");

        assertTrue(CardCatalog.isWired(info));
    }

    @Test
    public void IsWired_WithShuffle_ReturnsTrue() {
        CardCatalog.Info info = CardCatalog.lookup("SHUFFLE");

        assertTrue(CardCatalog.isWired(info));
    }

    @Test
    public void Lookup_WithTimeReversal_ReturnsConfiguredCard() {
        CardCatalog.Info info = CardCatalog.lookup("TIME_REVERSAL");

        assertEquals("DECK", info.tag);
        assertEquals("Time Reversal", info.displayName());
        assertEquals(
                "Reverse and reveal up to the top 3 cards of the draw pile. Your turn continues.",
                info.effectText());
        assertNotEquals(CardCatalog.Icon.CAT_BEARD, info.icon);
        assertTrue(CardCatalog.isWired(info));
    }
}
