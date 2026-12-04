package ui;

import java.util.ArrayList;
import java.util.OptionalInt;
import java.util.function.Consumer;
import javafx.application.Platform;
import javafx.event.Event;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;
import javafx.stage.Window;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

import static org.junit.jupiter.api.Assertions.assertEquals;

@EnabledIfEnvironmentVariable(named = "CS380_RUN_JAVAFX_SMOKE", matches = "1")
class DefusePositionDialogJavaFxSmokeTests {
    @BeforeAll
    static void startJavaFx() throws Exception {
        JavaFxToolkit.start();
    }

    @Test
    void ArrowKeysThenEnter_SlipsKittenIntoChosenGap() throws Exception {
        assertEquals(OptionalInt.of(2), choose(4, scene -> {
            press(scene, KeyCode.RIGHT);
            press(scene, KeyCode.RIGHT);
            press(scene, KeyCode.ENTER);
        }));
    }

    @Test
    void LeftOfTopAndRightOfBottom_StayInRange() throws Exception {
        assertEquals(OptionalInt.of(0), choose(2, scene -> {
            press(scene, KeyCode.LEFT);
            press(scene, KeyCode.ENTER);
        }));
        assertEquals(OptionalInt.of(2), choose(2, scene -> {
            press(scene, KeyCode.END);
            press(scene, KeyCode.RIGHT);
            press(scene, KeyCode.ENTER);
        }));
    }

    @Test
    void BottomButtonThenConfirm_PlacesKittenAtTheBottom() throws Exception {
        assertEquals(OptionalInt.of(4), choose(4, scene -> {
            button(scene, Texts.get("defuse.dialog.place-bottom")).fire();
            button(scene, Texts.get("defuse.dialog.confirm")).fire();
        }));
    }

    @Test
    void Escape_CancelsWithoutAPosition() throws Exception {
        assertEquals(OptionalInt.empty(), choose(4, scene -> press(scene, KeyCode.ESCAPE)));
    }

    private static OptionalInt choose(int maximum, Consumer<Scene> actions) throws Exception {
        OptionalInt[] result = new OptionalInt[1];
        JavaFxToolkit.run(() -> {
            GamePlayView view = new GamePlayView();
            Stage owner = new Stage();
            owner.setScene(new Scene(view, 960, 760));
            owner.show();
            Platform.runLater(() -> {
                for (Window window : new ArrayList<>(Window.getWindows())) {
                    if (window != owner && window.isShowing() && window.getScene() != null
                            && window.getScene().getRoot().getStyleClass().contains("dialog-root")) {
                        actions.accept(window.getScene());
                    }
                }
            });
            try {
                result[0] = view.requestDefusePosition(0, maximum);
            } finally {
                owner.close();
            }
        });
        return result[0];
    }

    private static void press(Scene scene, KeyCode code) {
        Event.fireEvent(scene.getRoot(),
                new KeyEvent(KeyEvent.KEY_PRESSED, "", "", code, false, false, false, false));
    }

    private static Button button(Scene scene, String text) {
        for (Node node : scene.getRoot().lookupAll(".dialog-button")) {
            if (text.equals(node.getAccessibleText())) {
                return (Button) node;
            }
        }
        throw new AssertionError("No button " + text);
    }
}
