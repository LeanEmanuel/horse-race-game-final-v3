package org.horseracegame.controllers;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.SplitPane;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

import java.io.IOException;

public class WelcomeController {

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
        // get Player Creation scene controller
        PlayerCreationController playerCreationController = playerCreationLoader.getController();
        // get the current stage
        Stage stage = (Stage) ((javafx.scene.Node) actionEvent.getSource()).getScene().getWindow();
        // Create the Player Creation scene
        Scene playerCreationScene = new Scene(playerCreationRoot);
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
