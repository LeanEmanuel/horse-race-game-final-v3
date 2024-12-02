package org.horseracegame;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.horseracegame.controllers.GameController;
import org.horseracegame.model.GameHorsesRace;
import org.horseracegame.model.PlayerManager;
import org.horseracegame.view.ConsoleView;

import java.util.Objects;


public class Main extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        BorderPane root = FXMLLoader.load(Objects.requireNonNull(getClass().getResource("WelcomeView.fxml")));
        Scene scene = new Scene(root);
        scene.getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());
        primaryStage.setTitle("Game Horse Race");
        primaryStage.setScene(scene);
        primaryStage.setResizable(false);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }


    /**
     * Entry point for the Horse Race Betting game application.
     *
     * <p>This class initializes the main components of the game, including:
     * <ul>
     *     <li>{@link org.horseracegame.model.PlayerManager} - Manages the players and their states.</li>
     *     <li>{@link org.horseracegame.model.GameHorsesRace} - Core game logic and flow control for the race.</li>
     *     <li>{@link org.horseracegame.view.ConsoleView} - Console-based user interface for interaction and display.</li>
     * </ul>
     * <p>The main method creates an instance of the {@link org.horseracegame.controllers.GameController},
     * passing the initialized components to it, and starts the game by calling {@code gameController.init()}.
     * <hr>
     *
     * @see org.horseracegame.controllers.GameController
     * @see org.horseracegame.model.PlayerManager
     * @see org.horseracegame.model.GameHorsesRace
     * @see org.horseracegame.view.ConsoleView
     *
     * @author Samuel Mateos
     * @author Leandro Struni
     * @author Roger Navarro
     */

/*
    public static void main(String[] args) {

        PlayerManager playerManager = new PlayerManager();
        GameHorsesRace gameHorsesRace = new GameHorsesRace();
        ConsoleView consoleView = new ConsoleView();

        GameController gameController = new GameController(playerManager, gameHorsesRace, consoleView);

        gameController.init();
    }
*/
}