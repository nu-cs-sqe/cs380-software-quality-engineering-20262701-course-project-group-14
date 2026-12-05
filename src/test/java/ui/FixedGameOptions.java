package ui;

import java.util.List;
import java.util.Optional;
import localization.Language;

/** The fixed game and optional language given to {@code ./gradlew runFixed --args="<game> [language]"}. */
final class FixedGameOptions {
    private final String gameName;
    private final Language language;

    private FixedGameOptions(String gameName, Language language) {
        this.gameName = gameName;
        this.language = language;
    }

    static FixedGameOptions parse(List<String> args, List<Language> languages) {
        String gameName = args.isEmpty() ? FixedGames.DEFAULT_NAME : args.get(0);
        Language language = null;
        if (args.size() > 1) {
            for (Language candidate : languages) {
                if (candidate.getCode().equals(args.get(1))) {
                    language = candidate;
                }
            }
        }
        return new FixedGameOptions(gameName, language);
    }

    String getGameName() {
        return gameName;
    }

    Optional<Language> getLanguage() {
        return Optional.ofNullable(language);
    }
}
