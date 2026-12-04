package ui;

import domain.CardType;
import java.util.List;
import java.util.OptionalInt;
import javafx.event.Event;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.image.ImageView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.stage.Window;

/**
 * "Pick a card to give": the Favor target sees their own hand and clicks the card they give
 * away. The rules require a gift, so the dialog has no cancel button and ignores close requests.
 */
final class FavorGiftDialog {

    private static final int CONTENT_WIDTH = 620;

    private int picked = -1;

    private FavorGiftDialog() {
    }

    static OptionalInt show(Window owner, String stylesheet, String giverName, List<CardType> hand) {
        return new FavorGiftDialog().open(owner, stylesheet, giverName, hand);
    }

    private OptionalInt open(Window owner, String stylesheet, String giverName, List<CardType> hand) {
        Stage stage = new Stage();

        ImageView gift = PixelArt.view(CardCatalog.icon(CardCatalog.lookup("FAVOR"), false));
        ImageView title = PixelArt.textView(Texts.get("favor.dialog.title"), 3, GameTheme.CREAM);
        HBox header = new HBox(14, gift, title);
        header.setAlignment(Pos.CENTER_LEFT);

        Node prompt = PixelArt.paragraphView(
                Texts.get("favor.dialog.prompt", giverName), 2, GameTheme.SAND, CONTENT_WIDTH);

        FlowPane cards = new FlowPane(10, 10);
        cards.setPrefWrapLength(CONTENT_WIDTH);
        for (int index = 0; index < hand.size(); index++) {
            int handIndex = index;
            Button card = cardButton(CardCatalog.lookup(hand.get(index).name()));
            card.setOnAction(event -> {
                picked = handIndex;
                stage.close();
            });
            cards.getChildren().add(card);
        }

        ImageView note = PixelArt.textView(Texts.get("favor.dialog.note"), 2, GameTheme.MUTED);

        VBox root = new VBox(14, header, prompt, cards, note);
        root.getStyleClass().add("dialog-root");
        Texts.applyFont(root);
        root.setAlignment(Pos.TOP_LEFT);
        root.setPadding(new Insets(26, 28, 24, 28));

        Scene scene = new Scene(root);
        scene.getStylesheets().add(stylesheet);

        if (owner != null) {
            stage.initOwner(owner);
        }
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.initStyle(StageStyle.UNDECORATED);
        stage.setTitle(Texts.get("favor.dialog.window"));
        stage.setScene(scene);
        stage.setOnCloseRequest(Event::consume);
        stage.setOnShown(event -> {
            if (owner != null) {
                stage.setX(owner.getX() + (owner.getWidth() - stage.getWidth()) / 2);
                stage.setY(owner.getY() + (owner.getHeight() - stage.getHeight()) / 2);
            }
            if (!cards.getChildren().isEmpty()) {
                cards.getChildren().get(0).requestFocus();
            }
        });
        stage.showAndWait();

        return picked < 0 ? OptionalInt.empty() : OptionalInt.of(picked);
    }

    private static Button cardButton(CardCatalog.Info info) {
        ImageView face = PixelArt.view(CardCatalog.face(info, true, CardCatalog.Face.READY));
        ImageView name = PixelArt.textView(info.displayName(), 2, GameTheme.CREAM);
        VBox graphic = new VBox(6, face, name);
        graphic.setAlignment(Pos.CENTER);

        Button button = new Button();
        button.getStyleClass().addAll("dialog-button", "cancel-button", "favor-gift-card");
        button.setGraphic(graphic);
        button.setAccessibleText(info.displayName());
        return button;
    }
}
