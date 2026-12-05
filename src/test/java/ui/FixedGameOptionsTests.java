package ui;

import java.util.List;
import java.util.Optional;
import localization.Language;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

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

    private static final List<Language> LANGUAGES = List.of(
            new Language("en", "English"), new Language("zh-CN", "Simplified Chinese"));
}
