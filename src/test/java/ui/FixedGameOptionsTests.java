package ui;

import java.util.List;
import java.util.Optional;
import localization.Language;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class FixedGameOptionsTests {

    @Test
    public void Parse_WithoutArguments_UsesTheDefaultGameAndKeepsTheLanguage() {
        FixedGameOptions options = FixedGameOptions.parse(List.of(), LANGUAGES);

        assertEquals("defuse", options.getGameName());
        assertEquals(Optional.empty(), options.getLanguage());
    }

    @Test
    public void Parse_WithGameName_UsesThatGame() {
        FixedGameOptions options = FixedGameOptions.parse(List.of("sniff"), LANGUAGES);

        assertEquals("sniff", options.getGameName());
        assertEquals(Optional.empty(), options.getLanguage());
    }

    @Test
    public void Parse_WithGameAndLanguageCode_UsesThatLanguage() {
        FixedGameOptions options = FixedGameOptions.parse(List.of("sniff", "zh-CN"), LANGUAGES);

        assertEquals("sniff", options.getGameName());
        assertEquals("zh-CN", options.getLanguage().orElseThrow().getCode());
    }

    @Test
    public void Parse_WithUnknownLanguage_ThrowsWithTheCodesToChooseFrom() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> FixedGameOptions.parse(List.of("sniff", "fr"), LANGUAGES));

        assertEquals("Unknown language \"fr\". Choose one of: en, zh-CN.", exception.getMessage());
    }

    @Test
    public void Parse_WithUnknownGame_ThrowsBeforeTheWindowOpens() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> FixedGameOptions.parse(List.of("nope"), LANGUAGES));

        assertEquals("Unknown fixed game \"nope\". Choose one of: defuse, sniff, cards, defuse-master.",
                exception.getMessage());
    }

    @Test
    public void Parse_WithThreeArguments_ThrowsUsage() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> FixedGameOptions.parse(List.of("sniff", "en", "extra"), LANGUAGES));

        assertEquals(FixedGameOptions.USAGE, exception.getMessage());
        assertEquals("Usage: ./gradlew runFixed --args=\"<game> [language]\"", FixedGameOptions.USAGE);
    }

    private static final List<Language> LANGUAGES = List.of(
            new Language("en", "English"), new Language("zh-CN", "Simplified Chinese"));
}
