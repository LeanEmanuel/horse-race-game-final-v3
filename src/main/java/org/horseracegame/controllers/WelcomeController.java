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
    boolean isGameActive;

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


    /**
     * Method to pass down model info before going to the view.
     * @param playerManager PlayerManager: The players model info
     */
    public void initData(PlayerManager playerManager) {
        this.playerManager = playerManager;
        boolean disabled = playerManager.getPlayers().size() < 2;
        nextRaceButton.setDisable(disabled);
        newGameButton.setDisable(!disabled);
    }

    /**
     * Exits the application, closing all windows.
     * This method relies on the Platform.exit().
     */
    public void exitApp() {
        Platform.exit();
    }

    /**
     * Transitions to the Player Creation view, passing the PlayerManager instance to the new controller.
     *
     * <p>Steps performed by this method:
     * <ul>
     *     <li>Loads the FXML file for the Player Creation view.</li>
     *     <li>Sets up the controller and initializes it with the necessary data from PlayerManager.</li>
     *     <li>Creates a new Scene for the Player Creation view and applies the stylesheet.</li>
     *     <li>Updates the current Stage with the new Scene to display the Player Creation view.</li>
     * </ul>
     *
     * @param event The ActionEvent triggered by the UI element that calls this method.
     * @throws RuntimeException If the FXML file for the Player Creation view cannot be loaded.
     */
    public void goToPlayerCreation(ActionEvent event) {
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
        Stage stage = (Stage) ((javafx.scene.Node) event.getSource()).getScene().getWindow();
        // Create the Player Creation scene and adds CSS
        Scene playerCreationScene = new Scene(playerCreationRoot);
        playerCreationScene.getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());
        // put the Player Creation scene in the stage
        stage.setScene(playerCreationScene);
        stage.show();
    }

    /**
     * Transitions to the Betting View, passing the PlayerManager instance to the new controller.
     * @param event The ActionEvent triggered by the UI element that calls this method.
     * @throws RuntimeException If the FXML file for the Betting View cannot be loaded.
     */
    public void goToBettingView(ActionEvent event) {
        FXMLLoader bettingViewLoader = new FXMLLoader(getClass().getResource("/org/horseracegame/BettingView.fxml"));
        BorderPane bettingViewRoot;
        try {
            bettingViewRoot = bettingViewLoader.load();
        } catch (IOException e) {
            throw new RuntimeException(e); //TODO decidir que hacer con esto
        }
        BettingController bettingController = bettingViewLoader.getController();
        bettingController.initData(playerManager);
        Stage stage = (Stage) ((javafx.scene.Node) event.getSource()).getScene().getWindow();
        Scene bettingViewScene = new Scene(bettingViewRoot);
        stage.setScene(bettingViewScene);
        stage.show();
    }
}
