package ui;

import domain.CardType;
import domain.NopeDecision;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.stage.Window;

/**
 * Asks one player who holds a Nope whether to play it on the latest card.
 * Pass, Esc or closing the window lets the card happen.
 */
final class NopeDialog {

    private static final int CONTENT_WIDTH = 560;

    private NopeDialog() {
    }

    static NopeDecision ask(Window owner, String stylesheet, String responderName,
                            String cardPlayerName, CardType card) {
        Stage stage = new Stage();
        NopeDecision[] answer = {NopeDecision.PASS};

        CardCatalog.Info nope = CardCatalog.lookup(CardType.NOPE.name());
        HBox header = new HBox(14, PixelArt.view(CardCatalog.icon(nope, false)),
                PixelArt.textView(Texts.get("nope.title"), 3, GameTheme.CREAM));
        header.setAlignment(Pos.CENTER_LEFT);

        String cardName = CardCatalog.lookup(card.name()).displayName();
        Node prompt = PixelArt.paragraphView(
                Texts.get("nope.prompt", responderName, cardPlayerName, cardName),
                2, GameTheme.SAND, CONTENT_WIDTH);

        Button play = button("nope.play", "nope-play", stage);
        play.setOnAction(event -> {
            answer[0] = NopeDecision.PLAY_NOPE;
            stage.close();
        });
        Button pass = button("nope.pass", "nope-pass", stage);
        HBox buttons = new HBox(12, play, pass);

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
            if (owner != null) {
                stage.setX(owner.getX() + (owner.getWidth() - stage.getWidth()) / 2);
                stage.setY(owner.getY() + (owner.getHeight() - stage.getHeight()) / 2);
            }
        });
        stage.showAndWait();
        return answer[0];
    }

    private static Button button(String key, String styleClass, Stage stage) {
        Button button = new Button();
        button.getStyleClass().addAll("dialog-button", "cancel-button", styleClass);
        button.setGraphic(PixelArt.textView(Texts.get(key), 2, GameTheme.CREAM));
        button.setAccessibleText(Texts.get(key));
        button.setOnAction(event -> stage.close());
        return button;
    }
}
