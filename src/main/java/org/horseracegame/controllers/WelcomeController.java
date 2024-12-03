package org.horseracegame.controllers;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import org.horseracegame.model.PlayerManager;

import java.io.IOException;

public class WelcomeController {
    PlayerManager playerManager;
    @FXML
    private Button newGameButton;
    @FXML
    private Button nextRaceButton;

    /**
     * WelcomeController constructor to avoid having a null PlayerManager in the attributes.
     */
    public WelcomeController() {
        this.playerManager = new PlayerManager();
    }
    public WelcomeController(PlayerManager playerManager) {
        this.playerManager = playerManager;
    }

    @FXML
    public void initialize() {
        boolean disabled = playerManager.getPlayers().size() < 2;
        nextRaceButton.setDisable(disabled);
        newGameButton.setDisable(!disabled);
    }

    public void exitApp() {
        Platform.exit();
    }

    public void goToPlayerCreation(ActionEvent actionEvent) {
        // Load Player Creation view
        FXMLLoader playerCreationLoader = new FXMLLoader(getClass().getResource("/org/horseracegame/PlayerCreationView.fxml"));

        BorderPane playerCreationRoot;
        try {
            playerCreationRoot = playerCreationLoader.load();
        } catch (IOException e) {
            throw new RuntimeException(e); //TODO decidir que hacer con esto
        }
        // set yhe controller
        PlayerCreationController playerCreationController = playerCreationLoader.getController();
        // pass the data the controller will use
        playerCreationController.initData(playerManager);
        // get the current stage
        Stage stage = (Stage) ((javafx.scene.Node) actionEvent.getSource()).getScene().getWindow();
        // Create the Player Creation scene and adds CSS
        Scene playerCreationScene = new Scene(playerCreationRoot);
        playerCreationScene.getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());
        // put the Player Creation scene in the stage
        stage.setScene(playerCreationScene);
        stage.show();
    }

    public void goToBettingView(ActionEvent actionEvent) {
        FXMLLoader bettingViewLoader = new FXMLLoader(getClass().getResource("/org/horseracegame/BettingView.fxml"));
        BorderPane bettingViewRoot;
        try {
            bettingViewRoot = bettingViewLoader.load();
        } catch (IOException e) {
            throw new RuntimeException(e); //TODO decidir que hacer con esto
        }
        BettingController bettingController = bettingViewLoader.getController();
        Stage stage = (Stage) ((javafx.scene.Node) actionEvent.getSource()).getScene().getWindow();
        Scene bettingViewScene = new Scene(bettingViewRoot);
        stage.setScene(bettingViewScene);
        stage.show();
    }
}
