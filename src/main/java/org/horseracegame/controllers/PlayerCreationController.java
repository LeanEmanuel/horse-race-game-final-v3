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
import org.horseracegame.model.PlayerManager;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;

public class PlayerCreationController {

    private final String PLAYER_DISABLED = "player is disabled";
    private final String PLAYER_IS_BOT = "player is a bot";
    private final String NAME_REGEXP = "[0-9A-Za-z._]{4,15}";
    private PlayerManager playerManager;

    @FXML private Button confirmChoices;
    @FXML private Button startGameButton;
    @FXML private GridPane gridPane;
    @FXML private Label errorMessage;

    /**
     * Special method called by JavaFX automatically when the linked FXML is loaded.
     */
    public void initialize() {
        if (gridPane != null) {
            System.out.println("GridPane is initialized!");
        } else {
            System.out.println("GridPane is not initialized!");
        }
    }

    /**
     * Method to pass down model info before going to the view.
     * @param playerManager PlayerManager: The players model info
     */
    public void initData(PlayerManager playerManager) {
        this.playerManager = playerManager;
    }

    /**
     * Updates the UI based on the checkbox selection, enabling or disabling associated UI elements.
     * Expects the HBox to contain:
     * - A CheckBox as the first child.
     * - A TextField as the second child.
     * - A VBox as the third child, containing:
     *   - A "Human" RadioButton as the first child.
     *   - A "Bot" RadioButton as the second child.
     *
     * @param event the ActionEvent triggered by the CheckBox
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
     * Handles the selection of a RadioButton and updates the associated TextField's state.
     * Disables the TextField if the "Bot" RadioButton is selected, otherwise enables it.
     * @param event the ActionEvent triggered by the CheckBox
     */
    public void handleRadiobuttonSelection(ActionEvent event) {
        RadioButton radioButton = (RadioButton) event.getSource();
        HBox hBox = (HBox) radioButton.getParent().getParent();
        TextField textField = (TextField) hBox.getChildren().get(1);

        boolean disableTextField = radioButton.getText().equals("Bot");
        textField.setDisable(disableTextField);

    }

    public void confirmChoices(ActionEvent event) {
        int bots = 0;
        ArrayList<String> names = getPlayersConfiguration();

        if (names.isEmpty()) {
            startGameButton.setDisable(true);
            return;
        }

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
        startGameButton.setDisable(false);
    }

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
        welcomeViewScene.getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());
        stage.setScene(welcomeViewScene);
        stage.show();
    }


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

    private void markWrongNameInUI(HBox hBox) {
        errorMessage.getStyleClass().clear();
        hBox.getChildren().get(1).getStyleClass().add("wrongTextFieldInput");
    }

    private void removeAllWarnings() {
        errorMessage.getStyleClass().add("hidden");

        for (Node node : gridPane.getChildren()) {
            if (node instanceof HBox) {
                HBox hBox = (HBox) node;
                hBox.getChildren().get(1).getStyleClass().remove("wrongTextFieldInput");
            }
        }
    }

    private boolean checkNameIsOk(String name) {
        return (
                name.matches(NAME_REGEXP) ||
                name.equals(PLAYER_IS_BOT) ||
                name.equals(PLAYER_DISABLED)
            );
    }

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
