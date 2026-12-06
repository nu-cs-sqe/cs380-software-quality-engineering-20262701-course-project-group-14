package controller;

import domain.Card;
import domain.CardType;
import domain.Deck;
import domain.GameState;
import domain.Player;
import domain.StartingHandDealer;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;

public class GameSetupController {
    private static final int MINIMUM_PLAYER_COUNT = 2;
    private static final int MAXIMUM_PLAYER_COUNT = 5;
    private static final int TOTAL_EXPLODING_KITTENS = 4;
    private static final int TOTAL_DEFUSES = 6;
    private static final int EXTRA_DEFUSES_FOR_SMALL_GAME = 2;
    private static final int SNIFF_TEST_COPIES = 4;
    private static final int CAT_TAX_COPIES = 4;
    /** Message key; the view shows the text in the player's language. */
    private static final String PLAYER_COUNT_ERROR_MESSAGE = "setup.error.player-count";
    private static final int MAXIMUM_NAME_LENGTH = 12;
    private static final String NAME_LENGTH_ERROR_MESSAGE = "setup.error.name-length";
    private static final String NAME_DUPLICATE_ERROR_MESSAGE = "setup.error.name-duplicate";
    private static final String NAME_BLANK_ERROR_MESSAGE = "setup.error.name-blank";
    private static final String NAME_CHARACTERS_ERROR_MESSAGE = "setup.error.name-characters";
    /** Character types that cannot be shown: invisible formatting, private use, unassigned. */
    private static final Set<Integer> HIDDEN_CHARACTER_TYPES = Set.of(
            (int) Character.FORMAT, (int) Character.PRIVATE_USE,
            (int) Character.UNASSIGNED, (int) Character.SURROGATE);

    private final Supplier<Deck> deckSource;

    public GameSetupController() {
        this(Deck::new);
    }

    /** Testing seam: lets a test supply the deck that setup deals from. */
    GameSetupController(Supplier<Deck> deckSource) {
        this.deckSource = Objects.requireNonNull(deckSource, "Deck source must not be null.");
    }

    public GameState startGame(String playerCountText) {
        int playerCount = parsePlayerCount(playerCountText);
        validatePlayerCount(playerCount);
        return setUp(createPlayers(playerCount));
    }

    public GameState startNamedGame(List<String> playerNames) {
        Objects.requireNonNull(playerNames, "Player names must not be null.");
        validatePlayerCount(playerNames.size());
        List<Player> players = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (String name : playerNames) {
            Objects.requireNonNull(name, "Player name must not be null.");
            String collapsed = Normalizer.normalize(name, Normalizer.Form.NFC).replaceAll("(?U)\\s+", " ");
            if (!collapsed.codePoints().allMatch(GameSetupController::isDisplayable)) {
                throw new IllegalArgumentException(NAME_CHARACTERS_ERROR_MESSAGE);
            }
            String trimmed = collapsed.strip();
            if (trimmed.isEmpty()) {
                throw new IllegalArgumentException(NAME_BLANK_ERROR_MESSAGE);
            }
            if (trimmed.length() > MAXIMUM_NAME_LENGTH) {
                throw new IllegalArgumentException(NAME_LENGTH_ERROR_MESSAGE);
            }
            if (!seen.add(trimmed.toLowerCase(Locale.ROOT))) {
                throw new IllegalArgumentException(NAME_DUPLICATE_ERROR_MESSAGE);
            }
            players.add(new Player(trimmed));
        }
        return setUp(players);
    }

    private static boolean isDisplayable(int codePoint) {
        return !Character.isSupplementaryCodePoint(codePoint)
                && !Character.isISOControl(codePoint)
                && !HIDDEN_CHARACTER_TYPES.contains(Character.getType(codePoint));
    }

    private GameState setUp(List<Player> players) {
        int playerCount = players.size();
        Deck deck = deckSource.get();

        List<Card> explodingKittens = deck.removeCards(
                CardType.EXPLODING_KITTEN,
                TOTAL_EXPLODING_KITTENS
        );
        List<Card> defuses = deck.removeCards(
                CardType.DEFUSE,
                TOTAL_DEFUSES
        );

        List<Card> playerDefuses = new ArrayList<>(
                defuses.subList(0, playerCount)
        );
        addExtraDefusesToDeck(deck, defuses, playerCount);
        deck.shuffle();

        StartingHandDealer dealer = new StartingHandDealer();
        dealer.deal(players, deck, playerDefuses);

        addOriginalCardsToDeck(deck);
        addExplodingKittensToDeck(
                deck,
                explodingKittens,
                playerCount
        );
        deck.shuffle();

        return new GameState(players, deck);
    }

    private static void addOriginalCardsToDeck(Deck deck) {
        List<Card> originalCards = new ArrayList<>();
        addCopies(originalCards, CardType.SNIFF_TEST, SNIFF_TEST_COPIES);
        addCopies(originalCards, CardType.CAT_TAX, CAT_TAX_COPIES);
        deck.addCards(originalCards);
    }

    private static void addCopies(List<Card> cards, CardType type, int copies) {
        for (int i = 0; i < copies; i++) {
            cards.add(new Card(type));
        }
    }

    private void validatePlayerCount(int playerCount) {
        if (playerCount < MINIMUM_PLAYER_COUNT
                || playerCount > MAXIMUM_PLAYER_COUNT) {
            throw new IllegalArgumentException(
                    PLAYER_COUNT_ERROR_MESSAGE
            );
        }
    }

    private int parsePlayerCount(String playerCountText) {
        if (playerCountText == null) {
            throw new IllegalArgumentException(
                    PLAYER_COUNT_ERROR_MESSAGE
            );
        }

        try {
            return Integer.parseInt(playerCountText.trim());
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(
                    PLAYER_COUNT_ERROR_MESSAGE,
                    exception
            );
        }
    }

    private void addExtraDefusesToDeck(
            Deck deck,
            List<Card> defuses,
            int playerCount
    ) {
        int extraDefuseCount = calculateExtraDefuseCount(playerCount);
        List<Card> extraDefuses = new ArrayList<>(
                defuses.subList(
                        playerCount,
                        playerCount + extraDefuseCount
                )
        );

        deck.addCards(extraDefuses);
    }

    private void addExplodingKittensToDeck(
            Deck deck,
            List<Card> explodingKittens,
            int playerCount
    ) {
        List<Card> kittensForGame = new ArrayList<>(
                explodingKittens.subList(0, playerCount - 1)
        );

        deck.addCards(kittensForGame);
    }

    private int calculateExtraDefuseCount(int playerCount) {
        if (playerCount <= 3) {
            return EXTRA_DEFUSES_FOR_SMALL_GAME;
        }

        return TOTAL_DEFUSES - playerCount;
    }

    private List<Player> createPlayers(int playerCount) {
        List<Player> players = new ArrayList<>();

        for (int index = 0; index < playerCount; index++) {
            players.add(new Player("Player " + (index + 1)));
        }

        return players;
    }
}
