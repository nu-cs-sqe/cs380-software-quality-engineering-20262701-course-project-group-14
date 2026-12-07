package ui;

import domain.CardType;
import java.util.List;
import java.util.Optional;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.stage.Window;

/**
 * "Name a card" for three of a kind: the player clicks the card they ask the target for.
 * Cancel or Esc closes it without naming a card.
 */
final class ThreeOfAKindDialog {

    private static final int CONTENT_WIDTH = 620;

    private final Stage stage = new Stage();
    private final Window owner;
    private final String stylesheet;
    private Object answer;

    private ThreeOfAKindDialog(Window owner, String stylesheet) {
        this.owner = owner;
        this.stylesheet = stylesheet;
    }

    /** Asks which card to name for {@code ownerName}; empty when cancelled. */
    static Optional<CardType> chooseName(Window owner, String stylesheet, String ownerName,
                                         List<CardType> names) {
        ThreeOfAKindDialog dialog = new ThreeOfAKindDialog(owner, stylesheet);
        FlowPane cards = new FlowPane(10, 10);
        cards.setPrefWrapLength(CONTENT_WIDTH);
        for (CardType type : names) {
            CardCatalog.Info info = CardCatalog.lookup(type.name());
            Button card = new Button();
            card.getStyleClass().addAll("dialog-button", "cancel-button", "combo-name", "combo-name-" + type.name());
            card.setGraphic(new VBox(4, PixelArt.view(CardCatalog.icon(info, false)),
                    PixelArt.textView(info.displayName(), 2, GameTheme.CREAM)));
            card.setAccessibleText(info.displayName());
            card.setOnAction(event -> {
                dialog.answer = type;
                dialog.stage.close();
            });
            cards.getChildren().add(card);
        }
        Node prompt = PixelArt.paragraphView(Texts.get("combo.name.prompt", ownerName),
                2, GameTheme.SAND, CONTENT_WIDTH);
        dialog.open(CardCatalog.lookup(names.get(0).name()), "combo.name", prompt, cards);
        return Optional.ofNullable((CardType) dialog.answer);
    }

    private void open(CardCatalog.Info icon, String keyPrefix, Node prompt, Node choices) {
        ImageView title = PixelArt.textView(Texts.get(keyPrefix + ".title"), 3, GameTheme.CREAM);
        HBox header = new HBox(14, PixelArt.view(CardCatalog.icon(icon, false)), title);
        header.setAlignment(Pos.CENTER_LEFT);

        Button cancel = new Button();
        cancel.getStyleClass().addAll("dialog-button", "cancel-button", "combo-cancel");
        cancel.setGraphic(PixelArt.textView(Texts.get("combo.cancel"), 2, GameTheme.CREAM));
        cancel.setAccessibleText(Texts.get("combo.cancel"));
        cancel.setOnAction(event -> stage.close());

        VBox root = new VBox(14, header, prompt, choices, cancel);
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
        stage.setTitle(Texts.get(keyPrefix + ".window"));
        stage.setScene(scene);
        stage.setOnShown(event -> {
            if (owner != null) {
                stage.setX(owner.getX() + (owner.getWidth() - stage.getWidth()) / 2);
                stage.setY(owner.getY() + (owner.getHeight() - stage.getHeight()) / 2);
            }
        });
        stage.showAndWait();
    }
}
