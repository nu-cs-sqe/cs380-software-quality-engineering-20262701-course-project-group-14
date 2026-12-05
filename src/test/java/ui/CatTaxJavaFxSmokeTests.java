package ui;

import domain.Card;
import domain.CardType;
import domain.Deck;
import domain.GameState;
import domain.Player;
import java.util.List;
import java.util.stream.Collectors;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

@EnabledIfEnvironmentVariable(named = "CS380_RUN_JAVAFX_SMOKE", matches = "1")
class CatTaxJavaFxSmokeTests {
    @BeforeAll
    static void startJavaFx() throws Exception {
        JavaFxToolkit.start();
    }

    @Test
    void FixedGame_PlayCatTax_TakesOneCardFromRichestPlayer() throws Exception {
        JavaFxToolkit.run(() -> {
            Player ada = playerWith("Ada", CardType.CAT_TAX, CardType.SKIP);
            Player bo = playerWith("Bo", CardType.ATTACK, CardType.ATTACK, CardType.ATTACK);
            Player cy = playerWith("Cy", CardType.FAVOR);
            GameState state = new GameState(List.of(ada, bo, cy), deckOf(CardType.SHUFFLE));
            Stage stage = new Stage();
            Scene scene = new Scene(new StackPane(), 960, 760);
            stage.setScene(scene);
            try {
                stage.show();
                MainApp.showGameplay(scene, state);
                assertTrue(handCard(scene, 0).getAccessibleText().contains("Cat Tax"));

                handCard(scene, 0).fire();

                assertEquals(List.of(CardType.SKIP, CardType.ATTACK), typesOf(ada));
                assertEquals(List.of(CardType.ATTACK, CardType.ATTACK), typesOf(bo));
                assertEquals(List.of(CardType.FAVOR), typesOf(cy));
                assertFalse(scene.lookup("#handoff").isVisible(), "Ada's turn continues.");
                assertSame(ada, state.getCurrentPlayer());
                assertTrue(handCard(scene, 1).getAccessibleText().contains("Attack"));
            } finally {
                stage.close();
            }
        });
    }

    @Test
    void FixedGame_PlayCatTaxWithoutPayer_KeepsEveryHand() throws Exception {
        JavaFxToolkit.run(() -> {
            Player ada = playerWith("Ada", CardType.CAT_TAX, CardType.SKIP);
            Player bo = playerWith("Bo", CardType.ATTACK);
            GameState state = new GameState(List.of(ada, bo), deckOf(CardType.SHUFFLE));
            Stage stage = new Stage();
            Scene scene = new Scene(new StackPane(), 960, 760);
            stage.setScene(scene);
            try {
                stage.show();
                MainApp.showGameplay(scene, state);

                handCard(scene, 0).fire();

                assertEquals(List.of(CardType.CAT_TAX, CardType.SKIP), typesOf(ada));
                assertEquals(List.of(CardType.ATTACK), typesOf(bo));
                assertSame(ada, state.getCurrentPlayer());
            } finally {
                stage.close();
            }
        });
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
}
