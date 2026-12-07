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
class NopeJavaFxSmokeTests {
    @BeforeAll
    static void startJavaFx() throws Exception {
        JavaFxToolkit.start();
    }

    @Test
    void FixedGame_BoPlaysNopeOnAdasSkip_AdaKeepsHerTurn() throws Exception {
        JavaFxToolkit.run(() -> {
            Player ada = playerWith("Ada", CardType.SKIP, CardType.SHUFFLE);
            Player bo = playerWith("Bo", CardType.NOPE, CardType.ATTACK);
            GameState state = new GameState(List.of(ada, bo), deckOf(CardType.FAVOR));
            Stage stage = new Stage();
            Scene scene = new Scene(new StackPane(), 960, 760);
            stage.setScene(scene);
            try {
                stage.show();
                MainApp.showGameplay(scene, state);
                List<Boolean> seenWhileAsking = new ArrayList<>();
                Platform.runLater(() -> {
                    Scene question = dialog(stage);
                    seenWhileAsking.add(shown(scene.lookup("#hand-card-0")));
                    seenWhileAsking.add(question.getFocusOwner().getStyleClass().contains("nope-pass"));
                    ((Button) question.getRoot().lookup(".nope-play-1")).fire();
                });

                ((Button) scene.lookup("#hand-card-0")).fire();

                assertEquals(List.of(false, true), seenWhileAsking, "Hand hidden and Nobody focused.");
                assertTrue(shown(scene.lookup("#hand-card-0")), "The hand is shown again.");
                assertEquals(List.of(CardType.SHUFFLE), typesOf(ada));
                assertEquals(List.of(CardType.ATTACK), typesOf(bo));
                assertSame(ada, state.getCurrentPlayer());
            } finally {
                stage.close();
            }
        });
    }

    @Test
    void FixedGame_EscapeOnTheNopeQuestion_LetsTheSkipHappen() throws Exception {
        JavaFxToolkit.run(() -> {
            Player ada = playerWith("Ada", CardType.SKIP, CardType.SHUFFLE);
            Player bo = playerWith("Bo", CardType.NOPE, CardType.ATTACK);
            GameState state = new GameState(List.of(ada, bo), deckOf(CardType.FAVOR));
            Stage stage = new Stage();
            Scene scene = new Scene(new StackPane(), 960, 760);
            stage.setScene(scene);
            try {
                stage.show();
                MainApp.showGameplay(scene, state);
                Platform.runLater(() -> dialog(stage).getRoot().fireEvent(new KeyEvent(KeyEvent.KEY_PRESSED,
                        "", "", KeyCode.ESCAPE, false, false, false, false)));

                ((Button) scene.lookup("#hand-card-0")).fire();

                assertEquals(List.of(CardType.NOPE, CardType.ATTACK), typesOf(bo));
                assertSame(bo, state.getCurrentPlayer());
            } finally {
                stage.close();
            }
        });
    }

    private static boolean shown(Node node) {
        for (Node current = node; current != null; current = current.getParent()) {
            if (!current.isVisible()) {
                return false;
            }
        }
        return true;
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
