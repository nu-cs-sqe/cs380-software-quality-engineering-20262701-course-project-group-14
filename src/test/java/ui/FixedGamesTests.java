package ui;

import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class FixedGamesTests {

    @Test
    public void Names_ListsTheFixedGamesWithDefuseFirst() {
        assertEquals(List.of("defuse", "sniff", "cards", "defuse-master"), FixedGames.names());
        assertEquals("defuse", FixedGames.DEFAULT_NAME);
    }
}
