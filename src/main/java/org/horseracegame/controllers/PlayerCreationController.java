package org.horseracegame.controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

import java.io.IOException;

public class PlayerCreationController {

    public void backToTitle(ActionEvent actionEvent) {
        FXMLLoader welcomeViewLoader = new FXMLLoader(getClass().getResource("/org/horseracegame/WelcomeView.fxml"));
        BorderPane welcomeViewRoot;
        try {
            welcomeViewRoot = welcomeViewLoader.load();
        } catch (IOException e) {
            throw new RuntimeException(e); //TODO decidir que hacer con esto
        }
        WelcomeController welcomeController = welcomeViewLoader.getController();
        Stage stage = (Stage) ((javafx.scene.Node) actionEvent.getSource()).getScene().getWindow();
        Scene welcomeViewScene = new Scene(welcomeViewRoot);
        stage.setScene(welcomeViewScene);
        stage.show();
    }
}
