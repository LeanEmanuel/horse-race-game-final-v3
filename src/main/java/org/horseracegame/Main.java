package org.horseracegame;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import org.horseracegame.controllers.WelcomeController;
import org.horseracegame.model.PlayerManager;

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
}