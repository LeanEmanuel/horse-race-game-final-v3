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
    public Button loadGameButton;

    public void initialize() {
        loadGameButton.setDisable(true);
        savedGamesComboBox.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            loadGameButton.setDisable(newValue == null || newValue.isEmpty());
        });
        initData();
    }

    public void initView() {
        initData();
        initUI();
    }

    private void initData() {
        DBLoadData dbLoadData = new DBLoadData();
        savedGamesComboBox.getItems().clear();
        List<String> availableGames = dbLoadData.getAvailableGames();
        savedGamesComboBox.getItems().addAll(availableGames);
    }

    private void initUI() {
        Image image = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/images/loadGameCut.jpg")));
        loadGameImage.setImage(image);
        loadGameImage.setFitWidth(800);
        loadGameImage.setPreserveRatio(true);
        loadGameImage.setSmooth(true);
    }

    public void loadGame(ActionEvent event) {
        getGameData();
        if (false) { // TODO comprobar si hay una carrera activa
            goToRaceViewWithLoadedData(event);
        } else {
            backToTitleWithLoadedData(event);
        }
    }

    private void getGameData() {
        String selectedGame = savedGamesComboBox.getValue();
        if(selectedGame==null || selectedGame.isEmpty()){
            System.out.println("No se seleccionó ninguna partida");
            return;
        }

        int gameId = Integer.parseInt(selectedGame.replace("Game ", ""));
        DBLoadData dbLoadData = new DBLoadData();

        try{
            //cargar estado de la partida
            gameHorsesRace = dbLoadData.loadGameState(gameId);
            playerManager = dbLoadData.loadPlayers(gameId);

            if (gameHorsesRace.getActive()) {
                // Cargar el tablero y cartas extraídas para carreras activas
                List<int[]> boardState = dbLoadData.loadGameBoard(gameId);
                ArrayList<Card> drawnCards = dbLoadData.loadDrawnCards(gameId);

                //Crear la lista de caballos
                ArrayList<Card> horses = dbLoadData.loadHorses();

                gameHorsesRace.restoreState(boardState, drawnCards, horses);

                // Quitar las cartas extraídas del mazo
                for (Card card : drawnCards) {
                    gameHorsesRace.getCardsDeck().removeCard(card);
                }

                System.out.println("Carrera activa cargada correctamente.");
            } else {
                System.out.println("No hay carrera activa en esta partida.");
            }
        } catch (SQLException e) {
            System.out.println("Error al cargar los datos de la partida: " + e.getMessage());
        }
    }


    private void goToRaceViewWithLoadedData(ActionEvent event) {
        FXMLLoader raceLoader = new FXMLLoader(getClass().getResource("/org/horseracegame/RaceView.fxml"));

        BorderPane raceRoot = null;
        try {
            raceRoot = raceLoader.load();
        } catch (IOException e) {
            System.out.println("Error: "+e.getMessage());
        }

        RaceController raceController = raceLoader.getController();
        raceController.initView(playerManager, gameHorsesRace);

        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();

        Scene raceScene = new Scene(raceRoot);
        raceScene.getStylesheets().add(Objects.requireNonNull(getClass().getResource("/raceView-style.css")).toExternalForm());

        stage.setScene(raceScene);
        stage.show();
    }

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
}
