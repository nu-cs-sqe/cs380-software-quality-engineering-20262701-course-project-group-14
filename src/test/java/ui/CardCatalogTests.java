package ui;

import org.junit.jupiter.api.Test;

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
}
