package domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

public class ExplodingKittenResolverTests {

    // EKR-01
    @Test
    public void Create_ValidDiscardPile_Succeeds() {
        DiscardPile discardPile = new DiscardPile();

        assertDoesNotThrow(() -> new ExplodingKittenResolver(discardPile));
    }
}
