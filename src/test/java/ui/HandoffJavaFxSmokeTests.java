package ui;

import domain.Card;
import domain.CardType;
import domain.Deck;
import domain.GameState;
import domain.Player;
import java.util.List;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@EnabledIfEnvironmentVariable(named = "CS380_RUN_JAVAFX_SMOKE", matches = "1")
class HandoffJavaFxSmokeTests {
    @BeforeAll
    static void startJavaFx() throws Exception {
        JavaFxToolkit.start();
    }

    @Test
    void FixedGame_DrawPassesTurn_HidesTableUntilNextPlayerIsReady() throws Exception {
        JavaFxToolkit.run(() -> {
            Deck deck = new Deck();
            for (CardType type : CardType.values()) {
                deck.removeCards(type, deck.countOf(type));
            }
            deck.addCards(List.of(new Card(CardType.TACOCAT), new Card(CardType.BEARD_CAT)));
            GameState state = new GameState(List.of(new Player("Ada"), new Player("Bo")), deck);
            Stage stage = new Stage();
            Scene scene = new Scene(new StackPane(), 960, 760);
            stage.setScene(scene);
            try {
                stage.show();
                MainApp.showGameplay(scene, state);
                Node handoff = scene.lookup("#handoff");
                Node draw = scene.lookup("#draw-card");
                assertNotNull(handoff);
                assertFalse(handoff.isVisible(), "No handoff before the first action.");

                ((Button) draw).fire();

                assertTrue(handoff.isVisible(), "The handoff screen covers the table.");
                assertFalse(treeVisible(draw), "Bo's table stays hidden until Bo is ready.");

                ((Button) scene.lookup("#handoff-ready")).fire();

                assertFalse(handoff.isVisible());
                assertTrue(treeVisible(draw));
                assertTrue(scene.lookup("#seat-1").getAccessibleText().contains("Bo"));
            } finally {
                stage.close();
            }
        });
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
