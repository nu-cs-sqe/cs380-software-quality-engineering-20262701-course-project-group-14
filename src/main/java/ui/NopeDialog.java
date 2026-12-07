package ui;

import domain.CardType;
import domain.PlayerSummary;
import java.util.List;
import java.util.OptionalInt;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.stage.Window;

/**
 * Asks every player who may answer the latest card at once: each of them has a "Nope" button,
 * and "Nobody", Esc or closing the window lets the card happen.
 */
final class NopeDialog {

    private static final int CONTENT_WIDTH = 560;

    private NopeDialog() {
    }

    static OptionalInt ask(Window owner, String stylesheet, List<PlayerSummary> holders,
                           String cardPlayerName, CardType card) {
        Stage stage = new Stage();
        OptionalInt[] answer = {OptionalInt.empty()};

        CardCatalog.Info nope = CardCatalog.lookup(CardType.NOPE.name());
        HBox header = new HBox(14, PixelArt.view(CardCatalog.icon(nope, false)),
                PixelArt.textView(Texts.get("nope.title"), 3, GameTheme.CREAM));
        header.setAlignment(Pos.CENTER_LEFT);

        String cardName = CardCatalog.lookup(card.name()).displayName();
        Node prompt = PixelArt.paragraphView(Texts.get("nope.prompt", cardPlayerName, cardName),
                2, GameTheme.SAND, CONTENT_WIDTH);

        FlowPane buttons = new FlowPane(12, 12);
        buttons.setPrefWrapLength(CONTENT_WIDTH);
        for (PlayerSummary holder : holders) {
            Button play = button(Texts.get("nope.play", holder.getName()),
                    "nope-play-" + holder.getPlayerIndex(), stage);
            play.setOnAction(event -> {
                answer[0] = OptionalInt.of(holder.getPlayerIndex());
                stage.close();
            });
            buttons.getChildren().add(play);
        }
        Button nobody = button(Texts.get("nope.pass"), "nope-pass", stage);
        buttons.getChildren().add(nobody);

        VBox root = new VBox(14, header, prompt, buttons);
        root.getStyleClass().add("dialog-root");
        Texts.applyFont(root);
        root.setAlignment(Pos.TOP_LEFT);
        root.setPadding(new Insets(26, 28, 24, 28));

        Scene scene = new Scene(root);
        scene.getStylesheets().add(stylesheet);
        scene.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ESCAPE) {
                stage.close();
            }
        });
        if (owner != null) {
            stage.initOwner(owner);
        }
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.initStyle(StageStyle.UNDECORATED);
        stage.setTitle(Texts.get("nope.window"));
        stage.setScene(scene);
        stage.setOnShown(event -> {
            // Focus "Nobody" so a stray Space key never plays a Nope by accident.
            nobody.requestFocus();
            if (owner != null) {
                stage.setX(owner.getX() + (owner.getWidth() - stage.getWidth()) / 2);
                stage.setY(owner.getY() + (owner.getHeight() - stage.getHeight()) / 2);
            }
        });
        stage.showAndWait();
        return answer[0];
    }

    private static Button button(String text, String styleClass, Stage stage) {
        Button button = new Button();
        button.getStyleClass().addAll("dialog-button", "cancel-button", styleClass);
        button.setGraphic(PixelArt.textView(text, 2, GameTheme.CREAM));
        button.setAccessibleText(text);
        button.setOnAction(event -> stage.close());
        return button;
    }
}
