package org.horseracegame.controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import org.horseracegame.database.DBLoadData;
import org.horseracegame.model.GameHorsesRace;
import org.horseracegame.model.PlayerManager;
import org.horseracegame.model.deck.Card;
import org.horseracegame.model.sessionmanager.CurrentGame;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;


public class LoadGameController {

    private PlayerManager playerManager;
    private GameHorsesRace gameHorsesRace;

    @FXML
    public ImageView loadGameImage;
    @FXML
    public ComboBox<String> savedGamesComboBox;
    @FXML
    public Button loadGameButton, backGameButton;

    /**
     * Initializes the "Load Game" controller.
     * <p>
     * This method disables the "Load Game" button initially and sets up a listener
     * for the ComboBox to enable the button when a valid game is selected.
     * It also calls {@code initData} to populate the list of saved games.
     * </p>
     */
    public void initialize() {
        loadGameButton.setDisable(true);
        savedGamesComboBox.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            loadGameButton.setDisable(newValue == null || newValue.isEmpty());
        });
        initData();
    }

    /**
     * Prepares the "Load Game" view for user interaction.
     * <p>
     * This method loads the necessary data from the database and initializes
     * the UI components by calling {@code initData} and {@code initUI}.
     * </p>
     */
    public void initView() {
        initData();
        initUI();
    }

    /**
     * Loads available saved games from the database.
     * <p>
     * This method clears the ComboBox and retrieves the list of saved games
     * from the database using {@code DBLoadData}. It then updates the ComboBox
     * with the retrieved games.
     * </p>
     */
    private void initData() {
        DBLoadData dbLoadData = new DBLoadData();
        savedGamesComboBox.getItems().clear();
        List<String> availableGames = dbLoadData.getAvailableGames();
        savedGamesComboBox.getItems().addAll(availableGames);
    }

    /**
     * Initializes the UI components for the "Load Game" view.
     * <p>
     * This method sets up the main image displayed in the view, adjusting
     * its size and appearance.
     * </p>
     */
    private void initUI() {
        Image image = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/images/loadGameCut.jpg")));
        loadGameImage.setImage(image);
        loadGameImage.setFitWidth(800);
        loadGameImage.setPreserveRatio(true);
        loadGameImage.setSmooth(true);
    }

    /**
     * Loads the selected game and navigates to the appropriate view.
     * <p>
     * If the selected game is active, this method navigates to the race view.
     * Otherwise, it navigates back to the title screen with the loaded game data.
     * If the game data fails to load, it prints an error message to the console.
     * </p>
     *
     * @param event The action event triggered by clicking the "Load Game" button.
     */
    public void loadGame(ActionEvent event) {
        if (!getGameData()) {
            System.out.println("Error loading game data.");
            return;
        }
        System.out.println(gameHorsesRace.getActive());
        if (gameHorsesRace.getActive()) {
            goToRaceViewWithLoadedData(event);
        } else {
            backToTitleWithLoadedData(event);
        }
    }

    /**
     * Retrieves and restores the data for the selected game from the database.
     * <p>
     * This method retrieves the game ID from the selected item in the ComboBox
     * and uses it to load the game's state, players, pot, board, and other details
     * from the database. If the game is active, it also restores the board state,
     * drawn cards, current turn, and the last drawn card. Logs error messages if
     * data loading fails.
     * </p>
     *
     * @return {@code true} if the game data was successfully loaded, {@code false} otherwise.
     */
    private boolean getGameData() {
        String selectedGame = savedGamesComboBox.getValue();

        if (selectedGame == null || selectedGame.isEmpty()) {
            System.out.println("No game was selected.");
            return false;
        }

        int gameId = Integer.parseInt(selectedGame.replace("Game ", ""));
        CurrentGame.getInstance().setCurrentGameId(gameId);

        DBLoadData dbLoadData = new DBLoadData();

        try {
            // Load the game state
            gameHorsesRace = dbLoadData.loadGameState(gameId);
            System.out.println("carga de game horse race correcta");

            playerManager = dbLoadData.loadPlayers(gameId);

            System.out.println("carga de players correcta " + playerManager.getPlayers());

            // Load the pot
            int pot = dbLoadData.loadPot(gameId);
            playerManager.setPot(pot);

            if (gameHorsesRace.getActive()) {
                // Load the board and drawn card from active games
                List<int[]> boardState = dbLoadData.loadGameBoard(gameId);
                ArrayList<Card> drawnCards = dbLoadData.loadDrawnCards(gameId);

                // Creates the horse list
                ArrayList<Card> horses = dbLoadData.loadHorses();

                // Restore the game state
                gameHorsesRace.restoreState(boardState, drawnCards, horses);

                // Restore the turn and the last drawn card
                gameHorsesRace.setCurrentTurn(dbLoadData.loadCurrentTurn(gameId));
                gameHorsesRace.setLastDrawnCard(dbLoadData.loadLastDrawnCard(gameId));
            }
            return true;
        } catch (SQLException e) {
            System.out.println("Error al cargar los datos de la partida: " + e.getMessage());
            return false;
        }
    }

    /**
     * Sets the {@code PlayerManager} for the controller.
     * <p>
     * This method assigns the provided {@code PlayerManager} instance to the controller,
     * allowing it to manage and access the game's player data.
     * </p>
     *
     * @param playerManager The {@code PlayerManager} to be assigned.
     */
    public void setPlayerManager(PlayerManager playerManager) {
        this.playerManager = playerManager;
    }

    /**
     * Navigates to the race view with the loaded game data.
     * <p>
     * This method initializes the race view and passes the loaded
     * game and player data to the controller.
     * </p>
     *
     * @param event The action event triggered to load the race view.
     */
    private void goToRaceViewWithLoadedData(ActionEvent event) {
        FXMLLoader raceLoader = new FXMLLoader(getClass().getResource("/org/horseracegame/RaceView.fxml"));

        BorderPane raceRoot = null;
        try {
            raceRoot = raceLoader.load();
        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
        }

        RaceController raceController = raceLoader.getController();
        raceController.initView(playerManager, gameHorsesRace);

        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();

        Scene raceScene = new Scene(raceRoot);
        raceScene.getStylesheets().add(Objects.requireNonNull(getClass().getResource("/raceView-style.css")).toExternalForm());

        stage.setScene(raceScene);
        stage.show();
    }


    /**
     * Navigates back to the title view with the loaded game data.
     * <p>
     * This method initializes the title view and passes the loaded
     * player data to the controller.
     * </p>
     *
     * @param event The action event triggered to return to the title view.
     */
    private void backToTitleWithLoadedData(ActionEvent event) {
        FXMLLoader welcomeViewLoader = new FXMLLoader(getClass().getResource("/org/horseracegame/WelcomeView.fxml"));
        BorderPane welcomeViewRoot = null;
        try {
            welcomeViewRoot = welcomeViewLoader.load();
        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
        }
        WelcomeController welcomeController = welcomeViewLoader.getController();
        welcomeController.initView(playerManager);

        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        Scene welcomeViewScene = new Scene(welcomeViewRoot);
        welcomeViewScene.getStylesheets().add(Objects.requireNonNull(getClass().getResource("/welcomeView-style.css")).toExternalForm());
        stage.setScene(welcomeViewScene);
        stage.show();
    }

    @FXML
    private void backToWelcome(ActionEvent event) {
        FXMLLoader welcomeViewLoader = new FXMLLoader(getClass().getResource("/org/horseracegame/WelcomeView.fxml"));
        BorderPane welcomeViewRoot;

        try {
            welcomeViewRoot = welcomeViewLoader.load();
        } catch (IOException e) {
            System.out.println("Error al cargar WelcomeView: " + e.getMessage());
            return;
        }

        // Obtains the controller from WelcomeView
        WelcomeController welcomeController = welcomeViewLoader.getController();

        // Pass the 'playerManager' to the controller before the view initialization
        if (playerManager != null) {
            welcomeController.initView(playerManager);
        } else {
            System.out.println("Error: PlayerManager no inicializado.");
        }

        // Changes the scene
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        Scene welcomeViewScene = new Scene(welcomeViewRoot);
        welcomeViewScene.getStylesheets().add(Objects.requireNonNull(getClass().getResource("/welcomeView-style.css")).toExternalForm());
        stage.setScene(welcomeViewScene);
        stage.show();
    }
}