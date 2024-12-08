package org.horseracegame.controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import org.horseracegame.model.PlayerManager;

import java.io.IOException;

public class BettingController {
    PlayerManager playerManager;

    @FXML
    private Button startRaceButton;

    public void initData(PlayerManager playerManager) {
        this.playerManager = playerManager;
    }







    public void goToRace(ActionEvent event) {
        // Load Player Creation view
        FXMLLoader raceLoader = new FXMLLoader(getClass().getResource("/org/horseracegame/RaceView.fxml"));

        BorderPane raceRoot;
        try {
            raceRoot = raceLoader.load();
        } catch (IOException e) {
            throw new RuntimeException(e); //TODO decidir que hacer con esto
        }
        // set the controller
        RaceController raceController = raceLoader.getController();
        // pass the data the controller will use
        raceController.initView(playerManager);
        // get the current stage
        Stage stage = (Stage) ((javafx.scene.Node) event.getSource()).getScene().getWindow();
        // Create the Player Creation scene and adds CSS
        Scene raceScene = new Scene(raceRoot);
        raceScene.getStylesheets().add(getClass().getResource("/raceView-style.css").toExternalForm());
        // put the Player Creation scene in the stage
        stage.setScene(raceScene);
        stage.show();
    }


    public Button getStartRaceButton() {
        return startRaceButton;
    }

    public void setStartRaceButton(Button startRaceButton) {
        this.startRaceButton = startRaceButton;
    }
}
