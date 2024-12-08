package org.horseracegame.controllers;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.horseracegame.model.PlayerManager;
import org.horseracegame.model.player.Player;
import org.horseracegame.utils.StringManagement;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;

public class WelcomeController {
    PlayerManager playerManager;
    boolean isGameActive;

    @FXML
    private Button newGameButton;
    @FXML
    private Button nextRaceButton;
    @FXML
    private VBox dynamicContentVBox;

    /**
     * WelcomeController constructor to avoid having a null PlayerManager in the attributes.
     */
    public WelcomeController() {
        this.playerManager = new PlayerManager();
        this.isGameActive = false;
    }


    /**
     * Sets up the view by preparing data and updating the UI based on this data.
     * @param playerManager the PlayerManager that holds game and player information
     */
    public void initView(PlayerManager playerManager) {
        initData(playerManager);
        initUI();
    }

    /**
     * Prepares the data needed for the controller.
     * It saves the PlayerManager and checks if the game is active or over.
     * @param playerManager the PlayerManager that holds game and player information
     */
    private void initData (PlayerManager playerManager) {
        this.playerManager = playerManager;
        this.isGameActive = !playerManager.isGameOver();
    }

    /**
     * Updates the UI based on the game state.
     * Enables or disables buttons depending on if the game is active or not.
     */
    private void initUI () {
        nextRaceButton.setDisable(!isGameActive);
        newGameButton.setDisable(isGameActive);

        if (isGameActive) {
            displayRanking();
        }
    }

    private void displayRanking() {
        ArrayList<Player> players = playerManager.getPlayers();
        Collections.sort(players);

        // Prepare and append the Ranking title
        Label rankingTitleLabel = new Label("This is the current ranking of the game state. " +
                "To start a new horse race, click on the 'Next Race' button.");
        rankingTitleLabel.getStyleClass().add("rankingTitle");
        dynamicContentVBox.getChildren().add(rankingTitleLabel);

        for (int i=0; i<players.size(); i++) {
            // Prepare the player of current iteration and prepare the row and its style class
            Player player = players.get(i);
            HBox row = new HBox();
            row.getStyleClass().add("rankingRow");

            // Prepare the info that will be displayed in the row in labels
            Label position = new Label(String.valueOf(i+1));
            Label nickname = new Label(StringManagement.capitalizeFirstLetter(player.getUserName()));
            Label bankroll = new Label(String.valueOf(player.getBankroll()));

            // Declare style classes for the labels
            position.getStyleClass().add("rankingPosition");
            nickname.getStyleClass().add("rankingNickname");
            bankroll.getStyleClass().add("rankingBankroll");

            // append the info into the row and then the row into the dynamicContentVBox
            row.getChildren().addAll(position, nickname, bankroll);
            dynamicContentVBox.getChildren().add(row);
        }
    }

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
        // set the controller
        PlayerCreationController playerCreationController = playerCreationLoader.getController();
        // pass the data the controller will use
        playerCreationController.initView(playerManager);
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
        bettingController.initView(playerManager);
        Stage stage = (Stage) ((javafx.scene.Node) event.getSource()).getScene().getWindow();
        Scene bettingViewScene = new Scene(bettingViewRoot);
        bettingViewScene.getStylesheets().add(getClass().getResource("/bettingView-style.css").toExternalForm());
        stage.setScene(bettingViewScene);
        stage.show();
    }
}
