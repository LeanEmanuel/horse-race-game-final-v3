package org.horseracegame.controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.horseracegame.database.DBSaveData;
import org.horseracegame.model.PlayerManager;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Objects;

public class PlayerCreationController {

    private final String PLAYER_DISABLED = "player is disabled";
    private final String PLAYER_IS_BOT = "player is a bot";
    private final String NAME_REGEXP = "[0-9A-Za-z._]{4,15}";
    private PlayerManager playerManager;
    private DBSaveData dbSaveData = DBSaveData.getInstance();
    @FXML private GridPane gridPane;
    @FXML private Label errorMessage;

    /**
     * Sets the player model data for use in the view.
     * @param playerManager The PlayerManager instance containing the model data.
     */
    public void initView(PlayerManager playerManager) {
        this.playerManager = playerManager;
    }

    /**
     * Handles changes to the CheckBox, enabling or disabling associated UI elements.
     * @param event The ActionEvent triggered by the CheckBox.
     */
    public void handleCheckboxChange(ActionEvent event) {
        CheckBox checkBox = (CheckBox) event.getSource();
        HBox hBox = (HBox) checkBox.getParent();

        TextField textField = (TextField) hBox.getChildren().get(1);
        VBox vBox = (VBox) hBox.getChildren().get(2);
        RadioButton humanRadioButton = (RadioButton) vBox.getChildren().get(0);
        RadioButton botRadioButton = (RadioButton) vBox.getChildren().get(1);

        if (checkBox.isSelected()) {
            humanRadioButton.setDisable(false);
            botRadioButton.setDisable(false);
            if (humanRadioButton.isSelected()) textField.setDisable(false);
        } else {
            textField.setDisable(true);
            humanRadioButton.setDisable(true);
            botRadioButton.setDisable(true);
            if (humanRadioButton.isSelected()) textField.setDisable(true);
        }
    }

    /**
     * Handles RadioButton selection, enabling or disabling the TextField based on selection.
     * @param event The ActionEvent triggered by the RadioButton.
     */
    public void handleRadiobuttonSelection(ActionEvent event) {
        RadioButton radioButton = (RadioButton) event.getSource();
        HBox hBox = (HBox) radioButton.getParent().getParent();
        TextField textField = (TextField) hBox.getChildren().get(1);

        boolean disableTextField = radioButton.getText().equals("Bot");
        textField.setDisable(disableTextField);

    }

    /**
     * Validates player configuration, separates bots from human players,
     * and transitions to the next view if validation succeeds.
     * @param event The ActionEvent triggered by the confirmation button.
     */
    public void confirmChoices(ActionEvent event) {
        int bots = 0;
        ArrayList<String> names = getPlayersConfiguration();

        if (names.isEmpty()) return;

        Iterator<String> iterator = names.iterator();
        while (iterator.hasNext()) {
            String name = iterator.next();
            if (name.equals(PLAYER_IS_BOT)){
                bots++;
                iterator.remove();
            } else if (name.equals(PLAYER_DISABLED)) iterator.remove();
        }

        String[] humanNames = names.toArray(new String[0]);
        playerManager.setupPlayers(humanNames,bots);

        // TODO Guardar info básica de la partida y de sus jugadores
        dbSaveData.saveGameAndPlayers(playerManager);

        backToTitleWithNewData(event);
    }

    /**
     * Transitions to the title screen, passing the updated PlayerManager instance to the new controller.
     * @param event The ActionEvent triggered by the back button.
     */
    private void backToTitleWithNewData(ActionEvent event) {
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

    /**
     * Retrieves the configuration of players from the UI, including humans and bots.
     * If any name is invalid, it marks the error in the UI and returns an empty list.
     * @return An ArrayList of valid player names, or an empty list if any name is invalid.
     * @throws RuntimeException If the FXML file for the Welcome View cannot be loaded.
     */
    private ArrayList<String> getPlayersConfiguration() {
        removeAllWarnings();
        ArrayList<String> names = new ArrayList<>();
        boolean areAllNamesOk = true;
        for (Node node : gridPane.getChildren()) {

            if (node instanceof HBox) {
                HBox hBox = (HBox) node; // Verify if it is a Hbox node
                String name = getPlayer(hBox);
                if (!checkNameIsOk(name)){
                    areAllNamesOk = false;
                    markWrongNameInUI(hBox);
                }
                if (areAllNamesOk) names.add(name); // Get and store the result
            }
        }
        return (areAllNamesOk) ? names : new ArrayList<>();
    }

    /**
     * Marks the given HBox as containing an invalid name, highlighting the TextField in the UI.
     * @param hBox The HBox containing the invalid name.
     */
    private void markWrongNameInUI(HBox hBox) {
        errorMessage.getStyleClass().clear();
        hBox.getChildren().get(1).getStyleClass().add("wrongTextFieldInput");
    }

    /**
     * Removes all validation warnings from the UI, resetting any error highlights.
     */
    private void removeAllWarnings() {
        errorMessage.getStyleClass().add("hidden");

        for (Node node : gridPane.getChildren()) {
            if (node instanceof HBox) {
                HBox hBox = (HBox) node;
                hBox.getChildren().get(1).getStyleClass().remove("wrongTextFieldInput");
            }
        }
    }

    /**
     * Checks if a given name matches the allowed criteria, including valid formats, bots, and disabled players.
     * @param name The name to validate.
     * @return True if the name is valid; false otherwise.
     */
    private boolean checkNameIsOk(String name) {
        return (
                name.matches(NAME_REGEXP) ||
                name.equals(PLAYER_IS_BOT) ||
                name.equals(PLAYER_DISABLED)
            );
    }

    /**
     * Extracts the player configuration (enabled, bot, or name) from an HBox.
     * @param hBox The HBox containing the player's UI controls.
     * @return A string representing the player's configuration: PLAYER_DISABLED, PLAYER_IS_BOT, or the entered name.
     */
    private String getPlayer(HBox hBox) {

        // Access the three children inside the HBox
        CheckBox checkBox = (CheckBox) hBox.getChildren().get(0); // First child: CheckBox
        TextField textField = (TextField) hBox.getChildren().get(1); // Second child: TextField
        VBox vBox = (VBox) hBox.getChildren().get(2); // Third child: VBox
        RadioButton botRadioButton = (RadioButton) vBox.getChildren().get(1); // Second RadioButton: "Bot"

        if (!checkBox.isSelected()) return PLAYER_DISABLED;
        if (botRadioButton.isSelected()) return PLAYER_IS_BOT;
        return textField.getText();
    }
}
