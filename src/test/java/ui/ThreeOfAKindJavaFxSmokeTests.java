package ui;

import domain.Card;
import domain.CardType;
import domain.Deck;
import domain.GameState;
import domain.Player;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import javafx.application.Platform;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.stage.Window;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

@EnabledIfEnvironmentVariable(named = "CS380_RUN_JAVAFX_SMOKE", matches = "1")
class ThreeOfAKindJavaFxSmokeTests {
    @BeforeAll
    static void startJavaFx() throws Exception {
        JavaFxToolkit.start();
    }

    @Test
    void FixedGame_PickThreeTacocatsInTheHand_NameDefuseAndTakeIt() throws Exception {
        JavaFxToolkit.run(() -> {
            Player ada = playerWith("Ada", CardType.TACOCAT, CardType.SKIP, CardType.TACOCAT,
                    CardType.TACOCAT);
            Player bo = playerWith("Bo", CardType.ATTACK, CardType.DEFUSE);
            GameState state = new GameState(List.of(ada, bo), deckOf(CardType.SHUFFLE));
            Stage stage = new Stage();
            Scene scene = new Scene(new StackPane(), 960, 760);
            stage.setScene(scene);
            try {
                stage.show();
                MainApp.showGameplay(scene, state);
                List<String> names = new ArrayList<>();
                Platform.runLater(() -> {
                    press(scene.lookup("#hand-card-2"));
                    press(scene.lookup("#hand-card-1"));
                    press(scene.lookup("#hand-card-3"));
                    Platform.runLater(() -> {
                        Scene nameDialog = dialog(stage);
                        nameDialog.getRoot().lookupAll(".combo-name").forEach(
                                node -> names.add(((Button) node).getAccessibleText()));
                        ((Button) nameDialog.getRoot().lookup(".combo-name-DEFUSE")).fire();
                    });
                    press(scene.lookup("#hand-card-0"));
                });

                // Bo is the only target, so the target chooser picks Bo at once.
                ((Button) scene.lookup("#hand-card-0")).fire();

                assertTrue(names.contains("Defuse"));
                assertEquals(CardType.values().length - 1, names.size());
                assertEquals(List.of(CardType.SKIP, CardType.DEFUSE), typesOf(ada));
                assertEquals(List.of(CardType.ATTACK), typesOf(bo));
                assertSame(ada, state.getCurrentPlayer());
            } finally {
                stage.close();
            }
        });
    }

    @Test
    void FixedGame_EscapeWhilePickingCards_PlaysNothing() throws Exception {
        JavaFxToolkit.run(() -> {
            Player ada = playerWith("Ada", CardType.SKIP, CardType.SKIP, CardType.SKIP);
            Player bo = playerWith("Bo", CardType.DEFUSE);
            GameState state = new GameState(List.of(ada, bo), deckOf(CardType.SHUFFLE));
            Stage stage = new Stage();
            Scene scene = new Scene(new StackPane(), 960, 760);
            stage.setScene(scene);
            try {
                stage.show();
                MainApp.showGameplay(scene, state);
                Platform.runLater(() -> {
                    press(scene.lookup("#hand-card-1"));
                    scene.lookup("#hand-card-0").fireEvent(new KeyEvent(KeyEvent.KEY_PRESSED, "", "",
                            KeyCode.ESCAPE, false, false, false, false));
                });

                ((Button) scene.lookup("#hand-card-0")).fire();

                assertEquals(3, ada.getHand().size());
                assertSame(ada, state.getCurrentPlayer());
            } finally {
                stage.close();
            }
        });
    }

    private static void press(Node node) {
        node.fireEvent(new MouseEvent(MouseEvent.MOUSE_PRESSED, 0, 0, 0, 0, MouseButton.PRIMARY, 1,
                false, false, false, false, true, false, false, false, false, false, null));
    }

    private static Scene dialog(Stage owner) {
        for (Window window : new ArrayList<>(Window.getWindows())) {
            if (window != owner && window.isShowing() && window.getScene() != null
                    && window.getScene().getRoot().getStyleClass().contains("dialog-root")) {
                return window.getScene();
            }
        }
        throw new AssertionError("No dialog is showing.");
    }

    private static Player playerWith(String name, CardType... types) {
        Player player = new Player(name);
        for (CardType type : types) {
            player.addCard(new Card(type));
        }
        return player;
    }

    private static List<CardType> typesOf(Player player) {
        return player.getHand().stream().map(Card::getType).collect(Collectors.toList());
    }

    private static Deck deckOf(CardType... types) {
        Deck deck = new Deck();
        for (CardType type : CardType.values()) {
            deck.removeCards(type, deck.countOf(type));
        }
        for (CardType type : types) {
            deck.addCards(List.of(new Card(type)));
        }
        return deck;
    }
}
