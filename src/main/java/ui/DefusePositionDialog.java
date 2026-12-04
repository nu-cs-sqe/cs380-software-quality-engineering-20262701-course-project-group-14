package ui;

import java.util.OptionalInt;
import java.util.concurrent.ThreadLocalRandom;
import javafx.animation.AnimationTimer;
import javafx.animation.FadeTransition;
import javafx.animation.Animation;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.image.ImageView;
import javafx.scene.image.WritableImage;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.stage.Window;
import javafx.util.Duration;

/**
 * "Where does the Exploding Kitten go?": the draw pile is spread out face down, and the player
 * drags the Kitten into a gap (or moves it with the arrow keys). The cards part around the gap
 * under the pointer, and releasing the Kitten slips it in. Position {@code minimum} is the top of
 * the draw pile and {@code maximum} the bottom. Cancel, Esc or closing the window returns an
 * empty result; the caller keeps waiting.
 */
final class DefusePositionDialog {

    private static final double STRIP_WIDTH = 680;
    private static final double STRIP_HEIGHT = 196;
    private static final int CARD_WIDTH = 40;
    private static final int CARD_HEIGHT = 56;
    private static final double GAP_WIDTH = 60;
    private static final double MAX_STEP = 30;
    private static final double CARD_Y = 116;
    private static final double KITTEN_WIDTH = 54;
    private static final double EASE = 0.28;

    private int slot;
    private int cards;
    private boolean confirmed;
    private boolean dragging;
    private boolean dropping;
    private double grabX;
    private double grabY;
    private double kittenX;
    private double kittenY;
    private double bob;

    private DeckStripLayout layout;
    private ImageView[] backs;
    private double[] backX;
    private Region gap;
    private ImageView kitten;
    private StackPane status;
    private Stage stage;
    private AnimationTimer timer;

    private DefusePositionDialog() {
    }

    static OptionalInt show(Window owner, String stylesheet, int minimum, int maximum) {
        return new DefusePositionDialog().open(owner, stylesheet, minimum, maximum);
    }

    private OptionalInt open(Window owner, String stylesheet, int minimum, int maximum) {
        cards = Math.max(0, maximum - minimum);
        slot = 0;
        layout = new DeckStripLayout(cards, STRIP_WIDTH, CARD_WIDTH, GAP_WIDTH, MAX_STEP);

        ImageView warn = PixelArt.view(PixelArt.sprite(PixelData.WARN, 3, PixelArt.TAVERN_PALETTE));
        ImageView title = PixelArt.textView(Texts.get("defuse.dialog.title"), 3, GameTheme.CREAM);
        HBox header = new HBox(14, warn, title);
        header.setAlignment(Pos.CENTER_LEFT);

        String help = cards == 0
                ? Texts.get("defuse.dialog.only-card")
                : Texts.get("defuse.dialog.drag");
        Node description = PixelArt.paragraphView(help, 2, GameTheme.SAND, (int) STRIP_WIDTH);

        Pane strip = buildStrip();
        status = new StackPane();
        status.setAlignment(Pos.CENTER);
        status.setMinHeight(24);

        stage = new Stage();
        Button top = actionButton(Texts.get("defuse.dialog.place-top"), "cancel-button", 130);
        Button bottom = actionButton(Texts.get("defuse.dialog.place-bottom"), "cancel-button", 130);
        Button random = actionButton(Texts.get("defuse.dialog.random"), "cancel-button", 150);
        Button cancel = actionButton(Texts.get("defuse.dialog.cancel"), "cancel-button", 120);
        Button confirm = actionButton(Texts.get("defuse.dialog.confirm"), "confirm-button", 140);
        top.setOnAction(e -> select(0));
        bottom.setOnAction(e -> select(cards));
        random.setOnAction(e -> {
            select(ThreadLocalRandom.current().nextInt(cards + 1));
            drop();
        });
        cancel.setOnAction(e -> stage.close());
        confirm.setOnAction(e -> drop());
        top.setDisable(cards == 0);
        bottom.setDisable(cards == 0);
        random.setDisable(cards == 0);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox buttons = new HBox(10, top, bottom, random, spacer, cancel, confirm);
        buttons.setAlignment(Pos.CENTER_LEFT);

        ImageView keys = PixelArt.textView(Texts.get("defuse.dialog.keys"), 2, GameTheme.MUTED);

        VBox root = new VBox(14, header, description, strip, status, keys, buttons);
        root.getStyleClass().add("dialog-root");
        Texts.applyFont(root);
        root.setAlignment(Pos.TOP_LEFT);
        root.setPadding(new Insets(26, 28, 24, 28));

        Scene scene = new Scene(root);
        scene.getStylesheets().add(stylesheet);
        scene.addEventFilter(KeyEvent.KEY_PRESSED, event -> handleKey(event, scene, cancel));

        if (owner != null) {
            stage.initOwner(owner);
        }
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.initStyle(StageStyle.UNDECORATED);
        stage.setTitle(Texts.get("defuse.dialog.window"));
        stage.setScene(scene);
        stage.setOnShown(e -> {
            if (owner != null) {
                stage.setX(owner.getX() + (owner.getWidth() - stage.getWidth()) / 2);
                stage.setY(owner.getY() + (owner.getHeight() - stage.getHeight()) / 2);
            }
            confirm.requestFocus();
        });
        stage.setOnHidden(e -> timer.stop());
        refreshStatus();
        timer.start();
        stage.showAndWait();

        return confirmed ? OptionalInt.of(minimum + slot) : OptionalInt.empty();
    }

    private Pane buildStrip() {
        Pane strip = new Pane();
        strip.getStyleClass().add("kitten-strip");
        strip.setPrefSize(STRIP_WIDTH, STRIP_HEIGHT);
        strip.setMinSize(STRIP_WIDTH, STRIP_HEIGHT);
        strip.setMaxSize(STRIP_WIDTH, STRIP_HEIGHT);

        gap = new Region();
        gap.getStyleClass().add("kitten-gap");
        gap.setPrefSize(GAP_WIDTH - 10, CARD_HEIGHT + 18);
        gap.setMinSize(GAP_WIDTH - 10, CARD_HEIGHT + 18);
        gap.setMaxSize(GAP_WIDTH - 10, CARD_HEIGHT + 18);
        gap.setLayoutY(CARD_Y - 9);
        gap.setLayoutX(layout.holeCenter(0) - (GAP_WIDTH - 10) / 2);
        gap.setMouseTransparent(true);
        FadeTransition pulse = new FadeTransition(Duration.millis(700), gap);
        pulse.setFromValue(1.0);
        pulse.setToValue(0.45);
        pulse.setAutoReverse(true);
        pulse.setCycleCount(Animation.INDEFINITE);
        pulse.play();
        strip.getChildren().add(gap);

        WritableImage back = PixelArt.cardBack(CARD_WIDTH, CARD_HEIGHT);
        backs = new ImageView[cards];
        backX = new double[cards];
        for (int card = 0; card < cards; card++) {
            ImageView view = PixelArt.view(back);
            backX[card] = layout.cardX(card, slot);
            view.setLayoutX(backX[card]);
            view.setLayoutY(CARD_Y);
            view.setMouseTransparent(true);
            backs[card] = view;
            strip.getChildren().add(view);
        }

        ImageView topLabel = PixelArt.textView(Texts.get("defuse.dialog.top"), 2, GameTheme.BRASS);
        topLabel.setLayoutX(4);
        topLabel.setLayoutY(CARD_Y + CARD_HEIGHT + 16);
        ImageView bottomLabel = PixelArt.textView(Texts.get("defuse.dialog.bottom"), 2, GameTheme.BRASS);
        bottomLabel.setLayoutX(STRIP_WIDTH - bottomLabel.getImage().getWidth() - 4);
        bottomLabel.setLayoutY(CARD_Y + CARD_HEIGHT + 16);
        strip.getChildren().addAll(topLabel, bottomLabel);

        kitten = PixelArt.view(CardCatalog.face(
                CardCatalog.lookup("EXPLODING_KITTEN"), true, CardCatalog.Face.READY));
        kitten.setPreserveRatio(true);
        kitten.setFitWidth(KITTEN_WIDTH);
        kitten.setCursor(Cursor.OPEN_HAND);
        kitten.setAccessibleText(Texts.get("defuse.dialog.drag"));
        kittenX = idleX();
        kittenY = idleY();
        kitten.setLayoutX(kittenX);
        kitten.setLayoutY(kittenY);
        strip.getChildren().add(kitten);

        kitten.setOnMousePressed(event -> {
            if (dropping) {
                return;
            }
            dragging = true;
            grabX = event.getX();
            grabY = event.getY();
            kitten.setCursor(Cursor.CLOSED_HAND);
            event.consume();
        });
        kitten.setOnMouseDragged(event -> {
            if (!dragging) {
                return;
            }
            double x = kitten.getLayoutX() + event.getX();
            double y = kitten.getLayoutY() + event.getY();
            kittenX = clamp(x - grabX, -KITTEN_WIDTH / 2, STRIP_WIDTH - KITTEN_WIDTH / 2);
            kittenY = clamp(y - grabY, 0, CARD_Y);
            kitten.setLayoutX(kittenX);
            kitten.setLayoutY(kittenY);
            select(layout.nearestSlot(x));
            event.consume();
        });
        kitten.setOnMouseReleased(event -> {
            if (dragging) {
                dragging = false;
                kitten.setCursor(Cursor.OPEN_HAND);
                drop();
            }
            event.consume();
        });
        strip.addEventHandler(MouseEvent.MOUSE_CLICKED, event -> {
            if (!dropping && event.getTarget() != kitten) {
                select(layout.nearestSlot(event.getX()));
            }
        });

        timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                animate();
            }
        };
        return strip;
    }

    private void animate() {
        for (int card = 0; card < cards; card++) {
            backX[card] += (layout.cardX(card, slot) - backX[card]) * EASE;
            backs[card].setLayoutX(backX[card]);
        }
        double gapX = layout.holeCenter(slot) - (GAP_WIDTH - 10) / 2;
        gap.setLayoutX(gap.getLayoutX() + (gapX - gap.getLayoutX()) * EASE);
        if (dragging) {
            return;
        }
        double targetX = idleX();
        double targetY;
        if (dropping) {
            targetY = CARD_Y - (kitten.getBoundsInLocal().getHeight() - CARD_HEIGHT) / 2;
        } else {
            bob += 0.08;
            targetY = idleY() + Math.sin(bob) * 4;
        }
        kittenX += (targetX - kittenX) * EASE;
        kittenY += (targetY - kittenY) * EASE;
        kitten.setLayoutX(kittenX);
        kitten.setLayoutY(kittenY);
        if (dropping && Math.abs(targetX - kittenX) < 1 && Math.abs(targetY - kittenY) < 1) {
            confirmed = true;
            stage.close();
        }
    }

    private double idleX() {
        return layout.holeCenter(slot) - KITTEN_WIDTH / 2;
    }

    private double idleY() {
        return CARD_Y - kitten.getBoundsInLocal().getHeight() - 20;
    }

    private void select(int newSlot) {
        int clamped = Math.max(0, Math.min(cards, newSlot));
        if (clamped != slot) {
            slot = clamped;
            refreshStatus();
        }
    }

    private void drop() {
        dropping = true;
        dragging = false;
        kitten.setCursor(Cursor.DEFAULT);
    }

    private void handleKey(KeyEvent event, Scene scene, Button cancel) {
        if (dropping) {
            event.consume();
            return;
        }
        KeyCode code = event.getCode();
        if (code == KeyCode.LEFT || code == KeyCode.A) {
            select(slot - 1);
        } else if (code == KeyCode.RIGHT || code == KeyCode.D) {
            select(slot + 1);
        } else if (code == KeyCode.HOME) {
            select(0);
        } else if (code == KeyCode.END) {
            select(cards);
        } else if (code == KeyCode.ENTER) {
            if (scene.getFocusOwner() == cancel) {
                stage.close();
            } else {
                drop();
            }
        } else if (code == KeyCode.ESCAPE) {
            stage.close();
        } else {
            return;
        }
        event.consume();
    }

    private void refreshStatus() {
        String text;
        if (cards == 0) {
            text = Texts.get("defuse.dialog.only-card");
        } else if (slot == 0) {
            text = Texts.get("defuse.dialog.on-top");
        } else if (slot == cards) {
            text = Texts.get("defuse.dialog.at-bottom");
        } else {
            text = Texts.get("defuse.dialog.above", slot);
        }
        int color = slot == 0 && cards > 0 ? GameTheme.AMBER : GameTheme.CREAM;
        status.getChildren().setAll(PixelArt.textView(text, 2, color));
        if (kitten != null) {
            kitten.setAccessibleText(text);
        }
    }

    private static double clamp(double value, double low, double high) {
        return Math.max(low, Math.min(high, value));
    }

    private static Button actionButton(String text, String styleClass, double width) {
        Button button = new Button();
        button.getStyleClass().addAll("dialog-button", styleClass);
        button.setGraphic(PixelArt.textView(text, 2, styleClass.startsWith("confirm")
                ? GameTheme.PLATE : GameTheme.CREAM));
        button.setAccessibleText(text);
        button.setPrefSize(width, 48);
        return button;
    }
}
