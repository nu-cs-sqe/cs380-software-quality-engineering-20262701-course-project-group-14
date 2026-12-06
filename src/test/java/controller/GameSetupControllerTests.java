package controller;

import domain.CardType;
import domain.Deck;
import domain.GameState;
import domain.Player;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class GameSetupControllerTests {

    @Test
    public void StartGame_WithPlayerCountBelowMinimum_ThrowsIllegalArgumentException() {
        GameSetupController controller = new GameSetupController();

        assertThrows(
                IllegalArgumentException.class,
                () -> controller.startGame("1")
        );
    }

    @Test
    public void StartGame_WithMinimumPlayerCount_ReturnsReadyGameState() {
        GameSetupController controller = new GameSetupController();

        GameState gameState = controller.startGame("2");

        assertEquals(2, gameState.getPlayers().size());

        for (Player player : gameState.getPlayers()) {
            assertEquals(8, player.getHand().size());

            long defuseCount = player.getHand().stream()
                    .filter(card -> card.getType() == CardType.DEFUSE)
                    .count();

            assertTrue(defuseCount >= 1);
        }

        assertEquals(
                1,
                gameState.getDeck().countOf(CardType.EXPLODING_KITTEN)
        );
        assertSame(
                gameState.getPlayers().get(0),
                gameState.getCurrentPlayer()
        );

    }
    @Test
    public void StartGame_WithMinimumPlayerCount_AddsFourSniffTestsToDrawPile() {
        GameSetupController controller = new GameSetupController();

        GameState gameState = controller.startGame("2");

        assertEquals(4, gameState.getDeck().countOf(CardType.SNIFF_TEST));
        assertEquals(43, gameState.getDeck().size());
        for (Player player : gameState.getPlayers()) {
            assertTrue(player.getHand().stream()
                    .noneMatch(card -> card.getType() == CardType.SNIFF_TEST));
        }
    }

    @Test
    public void StartGame_WithMaximumPlayerCount_AddsFourSniffTestsToDrawPile() {
        GameSetupController controller = new GameSetupController();

        GameState gameState = controller.startGame("5");

        assertEquals(4, gameState.getDeck().countOf(CardType.SNIFF_TEST));
        assertEquals(24, gameState.getDeck().size());
        for (Player player : gameState.getPlayers()) {
            assertTrue(player.getHand().stream()
                    .noneMatch(card -> card.getType() == CardType.SNIFF_TEST));
        }
    }

    @Test
    public void StartGame_WithMinimumPlayerCount_AddsFourCatTaxCardsToDrawPile() {
        GameSetupController controller = new GameSetupController();

        GameState gameState = controller.startGame("2");

        assertEquals(4, gameState.getDeck().countOf(CardType.CAT_TAX));
        assertEquals(43, gameState.getDeck().size());
        for (Player player : gameState.getPlayers()) {
            assertTrue(player.getHand().stream()
                    .noneMatch(card -> card.getType() == CardType.CAT_TAX));
        }
    }

    @Test
    public void StartGame_WithMaximumPlayerCount_AddsFourCatTaxCardsToDrawPile() {
        GameSetupController controller = new GameSetupController();

        GameState gameState = controller.startGame("5");

        assertEquals(4, gameState.getDeck().countOf(CardType.CAT_TAX));
        assertEquals(24, gameState.getDeck().size());
        for (Player player : gameState.getPlayers()) {
            assertTrue(player.getHand().stream()
                    .noneMatch(card -> card.getType() == CardType.CAT_TAX));
        }
    }

    @Test
    public void StartGame_WithMinimumPlayerCount_ShufflesAfterAddingKittensAndOriginalCards() {
        ShuffleRecordingDeck deck = new ShuffleRecordingDeck();
        GameSetupController controller = new GameSetupController(() -> deck);

        GameState gameState = controller.startGame("2");

        ShuffledPile lastShuffle = deck.lastShuffle();
        assertEquals(43, lastShuffle.size());
        assertEquals(1, lastShuffle.explodingKittens());
        assertEquals(4, lastShuffle.sniffTests());
        assertEquals(4, lastShuffle.catTaxes());
        assertEquals(gameState.getDeck().size(), lastShuffle.size());
    }

    @Test
    public void StartGame_WithMaximumPlayerCount_ShufflesAfterAddingKittensAndOriginalCards() {
        ShuffleRecordingDeck deck = new ShuffleRecordingDeck();
        GameSetupController controller = new GameSetupController(() -> deck);

        GameState gameState = controller.startGame("5");

        ShuffledPile lastShuffle = deck.lastShuffle();
        assertEquals(24, lastShuffle.size());
        assertEquals(4, lastShuffle.explodingKittens());
        assertEquals(4, lastShuffle.sniffTests());
        assertEquals(4, lastShuffle.catTaxes());
        assertEquals(gameState.getDeck().size(), lastShuffle.size());
    }

    @Test
    public void StartGame_WithMinimumPlayerCount_ShufflesBeforeDealingStartingHands() {
        ShuffleRecordingDeck deck = new ShuffleRecordingDeck();
        GameSetupController controller = new GameSetupController(() -> deck);

        controller.startGame("2");

        ShuffledPile firstShuffle = deck.firstShuffle();
        assertEquals(48, firstShuffle.size());
        assertEquals(2, firstShuffle.defuses());
        assertEquals(0, firstShuffle.explodingKittens());
        assertEquals(0, firstShuffle.sniffTests());
        assertEquals(0, firstShuffle.catTaxes());
    }

    @Test
    public void StartGame_WithMaximumPlayerCount_ShufflesBeforeDealingStartingHands() {
        ShuffleRecordingDeck deck = new ShuffleRecordingDeck();
        GameSetupController controller = new GameSetupController(() -> deck);

        controller.startGame("5");

        ShuffledPile firstShuffle = deck.firstShuffle();
        assertEquals(47, firstShuffle.size());
        assertEquals(1, firstShuffle.defuses());
        assertEquals(0, firstShuffle.explodingKittens());
        assertEquals(0, firstShuffle.sniffTests());
        assertEquals(0, firstShuffle.catTaxes());
    }

    @Test
    public void StartGame_WithThreePlayers_ReturnsReadyGameState() {
        GameSetupController controller = new GameSetupController();

        GameState gameState = controller.startGame("3");

        assertEquals(3, gameState.getPlayers().size());

        for (Player player : gameState.getPlayers()) {
            assertEquals(8, player.getHand().size());

            long defuseCount = player.getHand().stream()
                    .filter(card -> card.getType() == CardType.DEFUSE)
                    .count();

            assertTrue(defuseCount >= 1);
        }

        assertEquals(
                2,
                gameState.getDeck().countOf(CardType.EXPLODING_KITTEN)
        );
        assertSame(
                gameState.getPlayers().get(0),
                gameState.getCurrentPlayer()
        );
    }
    @Test
    public void StartGame_WithFourPlayers_ReturnsReadyGameState() {
        GameSetupController controller = new GameSetupController();

        GameState gameState = controller.startGame("4");

        assertEquals(4, gameState.getPlayers().size());

        for (Player player : gameState.getPlayers()) {
            assertEquals(8, player.getHand().size());

            long defuseCount = player.getHand().stream()
                    .filter(card -> card.getType() == CardType.DEFUSE)
                    .count();

            assertTrue(defuseCount >= 1);
        }

        assertEquals(
                3,
                gameState.getDeck().countOf(CardType.EXPLODING_KITTEN)
        );
        assertSame(
                gameState.getPlayers().get(0),
                gameState.getCurrentPlayer()
        );
    }
    @Test
    public void StartGame_WithMaximumPlayerCount_ReturnsReadyGameState() {
        GameSetupController controller = new GameSetupController();

        GameState gameState = controller.startGame("5");

        assertEquals(5, gameState.getPlayers().size());

        for (Player player : gameState.getPlayers()) {
            assertEquals(8, player.getHand().size());

            long defuseCount = player.getHand().stream()
                    .filter(card -> card.getType() == CardType.DEFUSE)
                    .count();

            assertTrue(defuseCount >= 1);
        }

        assertEquals(
                4,
                gameState.getDeck().countOf(CardType.EXPLODING_KITTEN)
        );
        assertSame(
                gameState.getPlayers().get(0),
                gameState.getCurrentPlayer()
        );
    }
    @Test
    public void StartGame_WithPlayerCountAboveMaximum_ThrowsIllegalArgumentException() {
        GameSetupController controller = new GameSetupController();

        assertThrows(
                IllegalArgumentException.class,
                () -> controller.startGame("6")
        );
    }
    @Test
    public void StartGame_WithNullPlayerCount_ThrowsIllegalArgumentException() {
        GameSetupController controller = new GameSetupController();

        assertThrows(
                IllegalArgumentException.class,
                () -> controller.startGame(null)
        );
    }
    @Test
    public void StartGame_WithEmptyPlayerCount_ThrowsIllegalArgumentException() {
        GameSetupController controller = new GameSetupController();

        assertThrows(
                IllegalArgumentException.class,
                () -> controller.startGame("")
        );
    }
    @Test
    public void StartGame_WithBlankPlayerCount_ThrowsIllegalArgumentException() {
        GameSetupController controller = new GameSetupController();

        assertThrows(
                IllegalArgumentException.class,
                () -> controller.startGame("   ")
        );
    }
    @Test
    public void StartGame_WithNonNumericPlayerCount_ThrowsClearIllegalArgumentException() {
        GameSetupController controller = new GameSetupController();

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> controller.startGame("abc")
        );

        assertEquals("setup.error.player-count", exception.getMessage());
    }
    @Test
    public void StartGame_WithDecimalPlayerCount_ThrowsClearIllegalArgumentException() {
        GameSetupController controller = new GameSetupController();

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> controller.startGame("2.5")
        );

        assertEquals("setup.error.player-count", exception.getMessage());
    }
    @Test
    public void StartNamedGame_WithTwoNames_NamesPlayersInSeatOrder() {
        GameSetupController controller = new GameSetupController();

        GameState gameState = controller.startNamedGame(List.of("Ada", "Bo"));

        assertEquals("Ada", gameState.getPlayers().get(0).getName());
        assertEquals("Bo", gameState.getPlayers().get(1).getName());
        assertEquals(8, gameState.getPlayers().get(1).getHand().size());
    }

    @Test
    public void StartNamedGame_WithSurroundingWhitespace_TrimsName() {
        GameSetupController controller = new GameSetupController();

        GameState gameState = controller.startNamedGame(List.of("  Ada ", "Bo"));

        assertEquals("Ada", gameState.getPlayers().get(0).getName());
    }

    @Test
    public void StartNamedGame_WithFiveNamesOfMaximumLength_KeepsEveryName() {
        GameSetupController controller = new GameSetupController();

        List<String> names = List.of("AAAAAAAAAAAA", "BBBBBBBBBBBB", "CCCCCCCCCCCC",
                "DDDDDDDDDDDD", "EEEEEEEEEEEE");

        GameState gameState = controller.startNamedGame(names);

        assertEquals(5, gameState.getPlayers().size());
        for (int seat = 0; seat < 5; seat++) {
            assertEquals(names.get(seat), gameState.getPlayers().get(seat).getName());
        }
    }

    @Test
    public void StartNamedGame_WithThirteenCharacterName_ThrowsNameLengthKey() {
        GameSetupController controller = new GameSetupController();

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> controller.startNamedGame(List.of("Ada", "ABCDEFGHIJKLM")));

        assertEquals("setup.error.name-length", exception.getMessage());
    }

    @Test
    public void StartNamedGame_WithNamesDifferingOnlyInCase_ThrowsDuplicateKey() {
        GameSetupController controller = new GameSetupController();

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> controller.startNamedGame(List.of("Ada", "ada")));

        assertEquals("setup.error.name-duplicate", exception.getMessage());
    }

    @Test
    public void StartNamedGame_WithBlankName_ThrowsNameBlankKey() {
        GameSetupController controller = new GameSetupController();

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> controller.startNamedGame(List.of("Ada", "   ")));

        assertEquals("setup.error.name-blank", exception.getMessage());
    }

    @Test
    public void StartNamedGame_WithOneName_ThrowsPlayerCountKey() {
        GameSetupController controller = new GameSetupController();

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> controller.startNamedGame(List.of("Ada")));

        assertEquals("setup.error.player-count", exception.getMessage());
    }

    @Test
    public void StartNamedGame_WithSixNames_ThrowsPlayerCountKey() {
        GameSetupController controller = new GameSetupController();

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> controller.startNamedGame(List.of("A", "B", "C", "D", "E", "F")));

        assertEquals("setup.error.player-count", exception.getMessage());
    }

    @Test
    public void StartNamedGame_WithNullList_ThrowsNullPointerException() {
        GameSetupController controller = new GameSetupController();

        NullPointerException exception = assertThrows(NullPointerException.class,
                () -> controller.startNamedGame(null));

        assertEquals("Player names must not be null.", exception.getMessage());
    }

    @Test
    public void StartNamedGame_WithWhitespaceRunInside_CollapsesToOneSpace() {
        GameSetupController controller = new GameSetupController();

        GameState gameState = controller.startNamedGame(List.of("Ada \t  Lovelace", "Bo"));

        assertEquals("Ada Lovelace", gameState.getPlayers().get(0).getName());
    }

    @Test
    public void StartNamedGame_WithComposedAndDecomposedAccent_ThrowsDuplicateKey() {
        GameSetupController controller = new GameSetupController();

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> controller.startNamedGame(List.of("\u00e9", "e\u0301")));

        assertEquals("setup.error.name-duplicate", exception.getMessage());
    }

    @Test
    public void StartNamedGame_WithEmoji_ThrowsNameCharactersKey() {
        GameSetupController controller = new GameSetupController();

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> controller.startNamedGame(List.of("Ada\uD83D\uDE00", "Bo")));

        assertEquals("setup.error.name-characters", exception.getMessage());
    }

    @Test
    public void StartNamedGame_WithControlCharacter_ThrowsNameCharactersKey() {
        GameSetupController controller = new GameSetupController();

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> controller.startNamedGame(List.of("A\u0007da", "Bo")));

        assertEquals("setup.error.name-characters", exception.getMessage());
    }

    @Test
    public void StartNamedGame_WithZeroWidthSpaceOnly_ThrowsNameCharactersKey() {
        GameSetupController controller = new GameSetupController();

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> controller.startNamedGame(List.of("Ada", "\u200B")));

        assertEquals("setup.error.name-characters", exception.getMessage());
    }

    @Test
    public void StartNamedGame_WithTwelveChineseCharacters_KeepsName() {
        GameSetupController controller = new GameSetupController();

        GameState gameState = controller.startNamedGame(List.of("一二三四五六七八九十甲乙", "Bo"));

        assertEquals("一二三四五六七八九十甲乙", gameState.getPlayers().get(0).getName());
    }

    @Test
    public void StartNamedGame_WithTwelveDecomposedAccents_CountsTwelveCharacters() {
        GameSetupController controller = new GameSetupController();

        GameState gameState = controller.startNamedGame(List.of("e\u0301".repeat(12), "Bo"));

        assertEquals("\u00e9".repeat(12), gameState.getPlayers().get(0).getName());
    }

    @Test
    public void StartNamedGame_WithNullName_ThrowsNullPointerException() {
        GameSetupController controller = new GameSetupController();

        NullPointerException exception = assertThrows(NullPointerException.class,
                () -> controller.startNamedGame(Arrays.asList("Ada", null)));

        assertEquals("Player name must not be null.", exception.getMessage());
    }

    @Test
    public void StartNamedGame_WithTrailingFullWidthSpace_ThrowsDuplicateKey() {
        GameSetupController controller = new GameSetupController();

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> controller.startNamedGame(List.of("Ada", "Ada\u3000")));

        assertEquals("setup.error.name-duplicate", exception.getMessage());
    }

    @Test
    public void StartNamedGame_WithNonBreakingSpaceOnly_ThrowsBlankKey() {
        GameSetupController controller = new GameSetupController();

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> controller.startNamedGame(List.of("Ada", "\u00A0")));

        assertEquals("setup.error.name-blank", exception.getMessage());
    }

    @Test
    public void StartGame_WithSurroundingWhitespace_ReturnsReadyGameState() {
        GameSetupController controller = new GameSetupController();

        GameState gameState = controller.startGame(" 3 ");

        assertEquals(3, gameState.getPlayers().size());

        for (Player player : gameState.getPlayers()) {
            assertEquals(8, player.getHand().size());

            long defuseCount = player.getHand().stream()
                    .filter(card -> card.getType() == CardType.DEFUSE)
                    .count();

            assertTrue(defuseCount >= 1);
        }

        assertEquals(
                2,
                gameState.getDeck().countOf(CardType.EXPLODING_KITTEN)
        );
        assertSame(
                gameState.getPlayers().get(0),
                gameState.getCurrentPlayer()
        );
    }

    /** The draw pile's size and card counts at one shuffle. */
    private static final class ShuffledPile {
        private final int size;
        private final int explodingKittens;
        private final int sniffTests;
        private final int catTaxes;
        private final int defuses;

        ShuffledPile(Deck deck) {
            size = deck.size();
            explodingKittens = deck.countOf(CardType.EXPLODING_KITTEN);
            sniffTests = deck.countOf(CardType.SNIFF_TEST);
            catTaxes = deck.countOf(CardType.CAT_TAX);
            defuses = deck.countOf(CardType.DEFUSE);
        }

        int size() {
            return size;
        }

        int explodingKittens() {
            return explodingKittens;
        }

        int sniffTests() {
            return sniffTests;
        }

        int catTaxes() {
            return catTaxes;
        }

        int defuses() {
            return defuses;
        }
    }

    /** Records the draw pile's contents each time setup shuffles it. */
    private static final class ShuffleRecordingDeck extends Deck {
        private final List<ShuffledPile> shuffles = new ArrayList<>();

        @Override
        public void shuffle() {
            shuffles.add(new ShuffledPile(this));
            super.shuffle();
        }

        ShuffledPile firstShuffle() {
            assertFalse(shuffles.isEmpty(), "Setup must shuffle the draw pile.");
            return shuffles.get(0);
        }

        ShuffledPile lastShuffle() {
            assertFalse(shuffles.isEmpty(), "Setup must shuffle the draw pile.");
            return shuffles.get(shuffles.size() - 1);
        }
    }
}
