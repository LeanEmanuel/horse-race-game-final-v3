package org.horseracegame;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import org.horseracegame.controllers.GameController;
import org.horseracegame.controllers.WelcomeController;
import org.horseracegame.model.GameHorsesRace;
import org.horseracegame.model.PlayerManager;
import org.horseracegame.view.ConsoleView;

import java.io.IOException;
import java.util.Objects;


public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {
        FXMLLoader mainLoader = new FXMLLoader(getClass().getResource("WelcomeView.fxml"));
        BorderPane root = null;
        try {
            root = mainLoader.load();
        } catch (IOException e) {
            System.out.println("Error: "+ e.getMessage());;
        }
        Scene scene = new Scene(root);
        scene.getStylesheets().add(Objects.requireNonNull(getClass().getResource("/welcomeView-style.css")).toExternalForm());
        WelcomeController welcomeController = mainLoader.getController();
        welcomeController.initView(new PlayerManager());
        primaryStage.setTitle("Horse Race Game");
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
     *     <li>{@link PlayerManager} - Manages the players and their states.</li>
     *     <li>{@link GameHorsesRace} - Core game logic and flow control for the race.</li>
     *     <li>{@link ConsoleView} - Console-based user interface for interaction and display.</li>
     * </ul>
     * <p>The main method creates an instance of the {@link GameController},
     * passing the initialized components to it, and starts the game by calling {@code gameController.init()}.
     * <hr>
     *
     * @see GameController
     * @see PlayerManager
     * @see GameHorsesRace
     * @see ConsoleView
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