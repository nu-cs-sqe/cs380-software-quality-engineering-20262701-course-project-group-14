package ui;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import localization.Language;

/** The fixed game and optional language given to {@code ./gradlew runFixed --args="<game> [language]"}. */
final class FixedGameOptions {
    static final String USAGE = "Usage: ./gradlew runFixed --args=\"<game> [language]\"";
    private final String gameName;
    private final Language language;

    private FixedGameOptions(String gameName, Language language) {
        this.gameName = gameName;
        this.language = language;
    }

    static FixedGameOptions parse(List<String> args, List<Language> languages) {
        if (args.size() > 2) {
            throw new IllegalArgumentException(USAGE);
        }
        String gameName = args.isEmpty() ? FixedGames.DEFAULT_NAME : args.get(0);
        FixedGames.create(gameName);
        Language language = args.size() > 1 ? findLanguage(args.get(1), languages) : null;
        return new FixedGameOptions(gameName, language);
    }

    private static Language findLanguage(String code, List<Language> languages) {
        List<String> codes = new ArrayList<>();
        for (Language candidate : languages) {
            if (candidate.getCode().equals(code)) {
                return candidate;
            }
            codes.add(candidate.getCode());
        }
        throw new IllegalArgumentException("Unknown language \"" + code + "\". Choose one of: "
                + String.join(", ", codes) + ".");
    }

    String getGameName() {
        return gameName;
    }

    Optional<Language> getLanguage() {
        return Optional.ofNullable(language);
    }
}
