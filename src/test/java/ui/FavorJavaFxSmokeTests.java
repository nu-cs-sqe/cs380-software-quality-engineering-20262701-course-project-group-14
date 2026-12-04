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
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.stage.Window;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

@EnabledIfEnvironmentVariable(named = "CS380_RUN_JAVAFX_SMOKE", matches = "1")
class FavorJavaFxSmokeTests {
    @BeforeAll
    static void startJavaFx() throws Exception {
        JavaFxToolkit.start();
    }

    @Test
    void FixedGame_PlayFavor_TargetGivesCardBehindHandoffScreens() throws Exception {
        JavaFxToolkit.run(() -> {
            Player ada = playerWith("Ada", CardType.FAVOR, CardType.SKIP);
            Player bo = playerWith("Bo", CardType.ATTACK, CardType.TACOCAT);
            GameState state = new GameState(List.of(ada, bo), deckOf(CardType.SHUFFLE));
            Stage stage = new Stage();
            Scene scene = new Scene(new StackPane(), 960, 760);
            stage.setScene(scene);
            try {
                stage.show();
                MainApp.showGameplay(scene, state);
                Node handoff = scene.lookup("#handoff");
                Node draw = scene.lookup("#draw-card");
                assertTrue(handCard(scene, 0).getAccessibleText().contains("Favor"));

                // Bo is the only target, so the chooser picks Bo at once.
                handCard(scene, 0).fire();

                assertTrue(handoff.isVisible(), "The computer is handed to Bo first.");
                assertFalse(treeVisible(draw), "Ada's table stays hidden from Bo.");

                List<String> offered = new ArrayList<>();
                boolean[] tableHiddenWhileChoosing = new boolean[1];
                Platform.runLater(() -> {
                    Scene dialog = giftDialog(stage);
                    tableHiddenWhileChoosing[0] = !treeVisible(draw);
                    List<Button> cards = dialog.getRoot().lookupAll(".favor-gift-card").stream()
                            .map(Button.class::cast).collect(Collectors.toList());
                    cards.forEach(card -> offered.add(card.getAccessibleText()));
                    cards.get(1).fire();
                });
                ((Button) scene.lookup("#handoff-ready")).fire();

                assertEquals(List.of("Attack", "Tacocat"), offered);
                assertTrue(tableHiddenWhileChoosing[0], "Ada's hand stays hidden while Bo chooses.");
                assertEquals(List.of(CardType.SKIP, CardType.TACOCAT), typesOf(ada));
                assertEquals(List.of(CardType.ATTACK), typesOf(bo));
                assertTrue(handoff.isVisible(), "The computer is handed back to Ada.");
                assertFalse(treeVisible(draw));

                ((Button) scene.lookup("#handoff-ready")).fire();

                assertFalse(handoff.isVisible());
                assertTrue(treeVisible(draw));
                assertSame(ada, state.getCurrentPlayer());
                assertTrue(handCard(scene, 1).getAccessibleText().contains("Tacocat"));
            } finally {
                stage.close();
            }
        });
    }

    private static Scene giftDialog(Stage owner) {
        for (Window window : new ArrayList<>(Window.getWindows())) {
            if (window != owner && window.isShowing() && window.getScene() != null
                    && window.getScene().getRoot().getStyleClass().contains("dialog-root")) {
                return window.getScene();
            }
        }
        throw new AssertionError("The gift dialog is not showing.");
    }

    private static Button handCard(Scene scene, int index) {
        Button card = (Button) scene.lookup("#hand-card-" + index);
        assertNotNull(card);
        return card;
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

    private static boolean treeVisible(Node node) {
        for (Node current = node; current != null; current = current.getParent()) {
            if (!current.isVisible()) {
                return false;
            }
        }
        return true;
    }
}
