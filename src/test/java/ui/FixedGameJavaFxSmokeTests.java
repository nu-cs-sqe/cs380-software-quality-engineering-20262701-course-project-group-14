package ui;

import java.util.List;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@EnabledIfEnvironmentVariable(named = "CS380_RUN_JAVAFX_SMOKE", matches = "1")
class FixedGameJavaFxSmokeTests {
    @BeforeAll
    static void startJavaFx() throws Exception {
        JavaFxToolkit.start();
    }

    @Test
    void EveryFixedGame_OpensTheTableWithAdaToPlay() throws Exception {
        for (String name : FixedGames.names()) {
            JavaFxToolkit.run(() -> {
                Stage stage = new Stage();
                try {
                    FixedGameApp.open(stage, FixedGameOptions.parse(List.of(name), Texts.languages()));
                    Scene scene = stage.getScene();
                    Node draw = scene.lookup("#draw-card");
                    assertNotNull(draw, name);
                    assertFalse(draw.isDisabled(), name);
                    assertTrue(scene.lookup("#seat-0").getAccessibleText().contains("Ada"), name);
                    assertTrue(stage.getTitle().endsWith(" - " + name), name);
                } finally {
                    stage.close();
                }
            });
        }
    }
}
