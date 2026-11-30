package domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class ExplodingKittenResolverTests {

    // EKR-01
    @Test
    public void Create_ValidDiscardPile_Succeeds() {
        DiscardPile discardPile = new DiscardPile();

        assertDoesNotThrow(() -> new ExplodingKittenResolver(discardPile));
    }

    // EKR-02
    @Test
    public void Create_NullDiscardPile_Throws() {
        assertThrows(
                NullPointerException.class,
                () -> new ExplodingKittenResolver(null)
        );
    }
}
