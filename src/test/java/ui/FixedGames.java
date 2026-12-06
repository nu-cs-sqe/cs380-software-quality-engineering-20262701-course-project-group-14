package ui;

import domain.CardType;
import domain.FixedGameStateBuilder;
import domain.GameState;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/** Fixed games that {@code ./gradlew runFixed} can start; see docs/testing/fixed-games.md. */
final class FixedGames {
    static final String DEFAULT_NAME = "defuse";
    private static final Map<String, Supplier<GameState>> GAMES = new LinkedHashMap<>();

    static {
        GAMES.put("defuse", FixedGames::defuse);
        GAMES.put("sniff", FixedGames::sniff);
        GAMES.put("cards", FixedGames::cards);
        GAMES.put("defuse-master", FixedGames::defuseMaster);
    }

    private FixedGames() {
    }

    static List<String> names() {
        return List.copyOf(GAMES.keySet());
    }

    static GameState create(String name) {
        Supplier<GameState> game = GAMES.get(name);
        if (game == null) {
            throw new IllegalArgumentException("Unknown fixed game \"" + name + "\". Choose one of: "
                    + String.join(", ", GAMES.keySet()) + ".");
        }
        return game.get();
    }

    private static GameState sniff() {
        return new FixedGameStateBuilder()
                .player("Ada", CardType.SNIFF_TEST, CardType.SKIP)
                .player("Bo", CardType.SKIP)
                .deck(CardType.EXPLODING_KITTEN, CardType.TACOCAT, CardType.CATTERMELON)
                .build();
    }

    private static GameState cards() {
        return new FixedGameStateBuilder()
                .player("Ada", CardType.ATTACK, CardType.SKIP, CardType.FAVOR, CardType.SNIFF_TEST,
                        CardType.TACOCAT, CardType.TACOCAT, CardType.DEFUSE)
                .player("Bo", CardType.CATTERMELON, CardType.BEARD_CAT, CardType.SKIP)
                .eliminatedPlayer("Cy")
                .deck(CardType.TACOCAT, CardType.EXPLODING_KITTEN, CardType.SKIP, CardType.ATTACK,
                        CardType.CATTERMELON, CardType.HAIRY_POTATO_CAT)
                .build();
    }

    private static GameState defuseMaster() {
        return new FixedGameStateBuilder()
                .player("Ada", CardType.DEFUSE, CardType.DEFUSE, CardType.DEFUSE, CardType.DEFUSE,
                        CardType.SKIP)
                .player("Bo", CardType.SKIP)
                .deck(CardType.EXPLODING_KITTEN, CardType.TACOCAT, CardType.CATTERMELON,
                        CardType.BEARD_CAT, CardType.HAIRY_POTATO_CAT)
                .build();
    }

    private static GameState defuse() {
        return new FixedGameStateBuilder()
                .player("Ada", CardType.DEFUSE, CardType.SKIP, CardType.ATTACK)
                .player("Bo", CardType.SKIP, CardType.TACOCAT)
                .deck(CardType.EXPLODING_KITTEN, CardType.CATTERMELON, CardType.BEARD_CAT)
                .build();
    }
}
