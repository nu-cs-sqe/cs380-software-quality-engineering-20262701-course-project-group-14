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
        GAMES.put("cards", FixedGames::defuse);
        GAMES.put("defuse-master", FixedGames::defuse);
    }

    private FixedGames() {
    }

    static List<String> names() {
        return List.copyOf(GAMES.keySet());
    }

    static GameState create(String name) {
        return GAMES.get(name).get();
    }

    private static GameState sniff() {
        return new FixedGameStateBuilder()
                .player("Ada", CardType.SNIFF_TEST, CardType.SKIP)
                .player("Bo", CardType.SKIP)
                .deck(CardType.EXPLODING_KITTEN, CardType.TACOCAT, CardType.CATTERMELON)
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
