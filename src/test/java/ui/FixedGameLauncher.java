package ui;

import java.util.Arrays;
import javafx.application.Application;

/**
 * Entry point of {@code ./gradlew runFixed --args="<game> [language]"}. It checks the arguments
 * before any window opens, then starts {@link FixedGameApp} from the test class path.
 */
public final class FixedGameLauncher {
    private FixedGameLauncher() {
    }

    public static void main(String[] args) {
        FixedGameOptions.parse(Arrays.asList(args), Texts.languages());
        Application.launch(FixedGameApp.class, args);
    }
}
