package ui;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

/** The game window opened on a fixed game instead of the setup screen. */
public final class FixedGameApp extends Application {
    @Override
    public void start(Stage stage) {
        open(stage, FixedGameOptions.parse(getParameters().getRaw(), Texts.languages()));
    }

    static void open(Stage stage, FixedGameOptions options) {
        options.getLanguage().ifPresent(Texts::use);
        Scene scene = new Scene(new StackPane(), 900, 760);
        MainApp.showGameplay(scene, FixedGames.create(options.getGameName()));
        stage.setTitle(Texts.get("window.title") + " - " + options.getGameName());
        stage.setMinWidth(780);
        stage.setMinHeight(700);
        stage.setScene(scene);
        stage.show();
    }
}
