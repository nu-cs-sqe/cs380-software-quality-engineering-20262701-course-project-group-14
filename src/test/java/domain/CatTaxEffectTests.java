package domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class CatTaxEffectTests {

    // CT-01
    @Test
    public void Create_NullPlayers_Throws() {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> new CatTaxEffect(null, bound -> 0)
        );
        assertEquals("Players must not be null.", exception.getMessage());
    }
}
