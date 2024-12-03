package org.horseracegame.controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.CheckBox;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.horseracegame.model.PlayerManager;

import java.io.IOException;

public class PlayerCreationController {

    private PlayerManager playerManager;

    @FXML private GridPane gridPane;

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

    public void handleRadiobuttonSelection(ActionEvent event) {
        RadioButton radioButton = (RadioButton) event.getSource();
        HBox hBox = (HBox) radioButton.getParent().getParent();
        TextField textField = (TextField) hBox.getChildren().get(1);

        boolean disableTextField = radioButton.getText().equals("Bot");
        textField.setDisable(disableTextField);

    }

    public void backToTitle(ActionEvent actionEvent) {
        getPlayers();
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

    private void getPlayers() {
        for (Node node : gridPane.getChildren()) {
            // Verificamos si el nodo es un HBox
            if (node instanceof HBox) {
                HBox hBox = (HBox) node;

                // Verificamos los 3 hijos dentro del HBox
                CheckBox checkBox = (CheckBox) hBox.getChildren().get(0); // Primer hijo: CheckBox
                TextField textField = (TextField) hBox.getChildren().get(1); // Segundo hijo: TextField
                VBox vBox = (VBox) hBox.getChildren().get(2); // Tercer hijo: VBox

                // Accedemos a los RadioButtons dentro del VBox
                RadioButton humanRadioButton = (RadioButton) vBox.getChildren().get(0); // Primer RadioButton: "Human"
                RadioButton botRadioButton = (RadioButton) vBox.getChildren().get(1); // Segundo RadioButton: "Bot"

                // Imprimimos información sobre los controles
                System.out.println("Checkbox: " + checkBox.getText() + " is " + checkBox.isSelected());
                System.out.println("Nickname: " + textField.getText());
                System.out.println("Human: " + humanRadioButton.isSelected());
                System.out.println("Bot: " + botRadioButton.isSelected());
                System.out.println("-----");
            }
        }
    }
}
