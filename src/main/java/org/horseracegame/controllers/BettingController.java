package org.horseracegame.controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.paint.Paint;
import javafx.stage.Stage;
import org.horseracegame.model.PlayerManager;
import javafx.scene.control.ChoiceBox;
import org.horseracegame.model.deck.CardFace;
import org.horseracegame.model.deck.CardSuit;
import org.horseracegame.model.deck.FacedCard;
import org.horseracegame.model.player.Bet;
import org.horseracegame.model.player.Bot;
import org.horseracegame.model.player.Human;
import org.horseracegame.model.player.Player;
import org.horseracegame.utils.StringManagement;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import java.io.IOException;
import java.util.Objects;

public class BettingController {

    /*
    * /////////////////////////////////////////////////////////////////
    *            COMMON VARIABLES AND LISTS INITIALIZATION
    * /////////////////////////////////////////////////////////////////
    */


    // Global variables
    private PlayerManager playerManager; // Collected data from 'WelcomeController'
    private static final String DEFAULT_CHOICE = "- CHOOSE A SUIT -"; // Global variable for betting 'Choice Box'

    // List of each different group of elements in
    // 'BettingView.fxml'
    private List<Player> players;
    private List<VBox> playerRows;
    private List<ChoiceBox<String>> choiceBoxes;
    private List<Label> labelNames;
    private List<TextField> betFields;
    private List<Label> labelMessages;


    // Elements in 'BettingView.fxml' file
    @FXML
    private Button startRaceButton, confirmBetsButton; // Button to start the race
    @FXML
    private VBox player1Row, player2Row, player3Row, player4Row, player5Row, player6Row; // VBox for each player
    @FXML
    private ChoiceBox<String> choiceBox1, choiceBox2, choiceBox3, choiceBox4, choiceBox5, choiceBox6; // ChoiceBox for each player
    @FXML
    private TextField betField1, betField2, betField3, betField4, betField5, betField6; // TextField for each player
    @FXML
    private Label player1Label, player2Label, player3Label, player4Label, player5Label, player6Label,       // Labels for player name and
            statusMessage1, statusMessage2, statusMessage3, statusMessage4, statusMessage5, statusMessage6, // messages
            potMessage, generalMessage;

    /**
     * Initializes the lists containing UI elements for each group of players.
     * <p>
     * This method sets up lists to hold references to the corresponding UI components,
     * such as rows, choice boxes, labels, text fields, and status messages for a predefined
     * number of player elements. These lists make it easier to iterate over and manage
     * the elements programmatically.
     * </p>
     */
    @FXML
    private void initialize() {
        playerRows = List.of(player1Row, player2Row, player3Row, player4Row, player5Row, player6Row);
        choiceBoxes = List.of(choiceBox1, choiceBox2, choiceBox3, choiceBox4, choiceBox5, choiceBox6);
        labelNames = List.of(player1Label, player2Label, player3Label, player4Label, player5Label, player6Label);
        betFields = List.of(betField1, betField2, betField3, betField4, betField5, betField6);
        labelMessages = List.of(statusMessage1, statusMessage2, statusMessage3, statusMessage4, statusMessage5, statusMessage6);
    }

    /*
     * /////////////////////////////////////////////////////////////////
     *                   DATA AND UI INITIALIZATION
     * /////////////////////////////////////////////////////////////////
     */

    /**
     * Initializes the view by setting up data and configuring UI components.
     *
     * <p>Prepares the view for display, ensuring that data and UI components
     * are fully initialized and ready for use.</p>
     */
    public void initView(PlayerManager playerManager) {
        initData(playerManager);
        initUI();
    }

    /**
     * Initializes player data for the view.
     *
     * <p>Ensures player data is properly loaded before displaying the view.</p>
     *
     * @param playerManager the manager responsible for handling player data.
     */
    private void initData(PlayerManager playerManager) {
        this.playerManager = playerManager;
        this.players = playerManager.getPlayers();
    }

    /**
     * Configures the UI components and sets their initial states.
     *
     * <p>Prepares the UI for interaction by initializing its elements.</p>
     */
    private void initUI() {
        configurePlayerRows();
        startRaceButton.setDisable(true);
        setAllMessagesDisabled(players);
        generalMessage.setVisible(false);
        potMessage.setVisible(false);
    }

    /*
     * /////////////////////////////////////////////////////////////////
     *                   UI ELEMENTS CONFIGURATION
     * /////////////////////////////////////////////////////////////////
     */

    /**
     * Configures player rows in the UI based on the number of players.
     * <p>
     * Makes rows visible and sets up labels, choice boxes, or bot fields depending
     * on whether the player is human or a bot. Hides and unmanages rows exceeding
     * the player count.
     * </p>
     *
     *
     * @see #configureLabels(int, List, Player)
     * @see #configureBotBet(int)
     * @see #disableBotFields(int)
     * @see #configureChoiceBox(int, List)
     */
    private void configurePlayerRows() {
        int playerCount = playerManager.getPlayers().size(); // Takes the players count

        for (int i = 0; i < playerRows.size(); i++) { // Iterates each VBox player container
            if (i < playerCount) { // If the player has been selected
                Player player = players.get(i); // Takes the player
                playerRows.get(i).setVisible(true); // Makes it visible
                playerRows.get(i).setManaged(true); // Makes it manageable

                configureLabels(i, labelNames, player); // Configure his name label
                configurePlaceHolder(i, betFields, player); // Configure his text field placeholder with the maximum bet allowed

                if (player instanceof Bot bot) { // If the player is a bot
                    configureBotBet(i); // Make his random bet
                    disableBotFields(i); // Makes his fields disabled
                } else {
                    configureChoiceBox(i, choiceBoxes); // Configure human ChoiceBox
                    configureLabels(i, labelNames, player);  // Configure human TextField
                }
            } else {
                playerRows.get(i).setVisible(false); // Makes it invisible
                playerRows.get(i).setManaged(false); // Makes it invisible
            }
        }
    }

    /**
     * Configures the choice box for a specific player.
     * <p>
     * Populates the choice box with all available card suits and sets its default value.
     * </p>
     *
     * @param i the index of the player
     * @param choiceBoxes the list of choice boxes to configure
     */
    private void configureChoiceBox(int i, List<ChoiceBox<String>> choiceBoxes) {
        List<String> cardSuits = Arrays.stream(CardSuit.values())
                .map(CardSuit::name)
                .toList();  // Creates a list of CardSuit available

        ChoiceBox<String> choiceBox = choiceBoxes.get(i); // Takes the ChoiceBox
        choiceBox.getItems().clear(); // Clears it
        choiceBox.getItems().addAll(cardSuits); // Add every Suit for each ChoiceBox
        choiceBox.setValue(DEFAULT_CHOICE); // Sets the value to DEFAULT_CHOICE
    }

    /**
     * Configures the label for a specific player.
     * <p>
     * Sets the label's text to the player's username with the first letter capitalized.
     * </p>
     *
     * @param i the index of the player
     * @param labelNames the list of labels to configure
     * @param player the player whose label is being configured
     */
    private void configureLabels(int i, List<Label> labelNames, Player player) {
        Label labelName = labelNames.get(i); // Takes the Label
        labelName.setText(StringManagement.capitalizeFirstLetter(player.getUserName())); // Sets the Text to the player name

    }

    /**
     * Configures the placeholder (prompt text) for a specified TextField in the list of bet fields.
     * The placeholder displays the maximum bet allowed, which is the minimum value between
     * the player's bankroll and the predefined maximum bet.
     * @param i the index of the TextField in the list to configure.
     * @param listBetFields the list of TextField objects representing the betting fields.
     * @param player the Player object associated with the TextField, whose bankroll is used to calculate the maximum bet.
     */
    private void configurePlaceHolder(int i, List<TextField> listBetFields, Player player) {
        TextField betField = listBetFields.get(i); // Takes the Label
        betField.setPromptText("Max "+ Math.min(playerManager.getMAX_BET(), player.getBankroll()));
    }

    /**
     * Disables all status messages for the players.
     * <p>
     * Iterates through the list of players and hides their corresponding status labels
     * by setting their visibility to {@code false}.
     * </p>
     *
     * @param players the list of players whose status messages are to be disabled
     */
    private void setAllMessagesDisabled(List<Player> players) {
        for (int i = 0; i < players.size(); i++) {
            labelMessages.get(i).setVisible(false); // Error message for each player disabled
        }
    }

    /**
     * Disables input fields for a bot player and sets their values based on the bot's bet.
     * <p>
     * Configures the choice box and bet field with the bot's selected suit and bet amount,
     * disables both fields, and applies appropriate styles.
     * </p>
     *
     * @param i the index of the bot player
     */
    private void disableBotFields(int i) {
        ChoiceBox<String> choiceBox = choiceBoxes.get(i); // Takes the ChoiceBox
        TextField betField = betFields.get(i); // Takes the TextField

        Bot bot = (Bot) players.get(i); // Stores the bot
        Bet bet = bot.getBet(); // Stores his bet

        choiceBox.setValue(bet.getHorseBet().getSuit().name()); // Sets the ChoiceBox value to selected Suit
        choiceBox.setDisable(true); // Disables it
        choiceBox.getStyleClass().add("choice-box-disabled");

        betField.setText(String.valueOf(bet.getBetAmount())); // Sets the TextField value to slected amount bet
        betField.setDisable(true); // Disables it
        betField.getStyleClass().add("text-field-disabled");
    }

    /**
     * Handles the confirmation of bets placed by players.
     * This method validates the bets and provides feedback to the user.
     */
    @FXML
    private void confirmBets() {
        generalMessage.getStyleClass().clear();
        boolean allBetsAreValid = configureHumanBetS(); // Validate the bets

        if (allBetsAreValid) {
            confirmBetMessage(generalMessage, Color.GREEN, "Bets have been set. GOOD LUCK!", "confirm-message");
            confirmBetMessage(potMessage, Color.BLACK, "POT ¡"+playerManager.getPot()+" CHIPS!","pot-message");

            // TODO Guardar información de las apuestas y el bote

            startRaceButton.setDisable(false);
            confirmBetsButton.setDisable((true));
        } else {
            confirmBetMessage(generalMessage, Color.RED, "All bets must be placed correctly.","invalid-message");
        }
    }

    /*
     * /////////////////////////////////////////////////////////////////
     *                           DATA MANAGER
     * /////////////////////////////////////////////////////////////////
     */

    /**
     * Validates and configures bets for human players.
     * <p>
     * Resets input field styles and iterates through players to validate and set bets.
     * For valid bets, creates a {@code Bet} object, updates the player, disables input fields,
     * and hides status messages. Marks bets as invalid if validation fails.
     * </p>
     *
     * @return {@code true} if all bets are valid; {@code false} otherwise
     */
    private boolean configureHumanBetS() {
        boolean allBetsValid = true;
        Player player;

        resetFieldStyles(); // Resets the field styles

        for (int i = 0; i < players.size(); i++) {
            if (playerRows.get(i).isVisible()) { // If the player block has been selected before on PlayerCreationView
                player = playerManager.getIndexPlayer(i); // Pick the player

                if (player instanceof Human) { // If the player is Human
                    ChoiceBox<String> choiceBox = choiceBoxes.get(i); // Takes his ChoiceBox element
                    TextField betField = betFields.get(i); // Takes his TextField element

                    // If the player has completed the bet before, continue
                    if (choiceBox.isDisabled() && betField.isDisabled()) {
                        continue;
                    }

                    // Takes the values of the elements
                    String selectedSuit = choiceBox.getValue(); // Card suit
                    String betAmountStr = betField.getText(); // Bet amount

                    // If there is any error, alert the user and continue
                    if (!validateBet(selectedSuit, choiceBox, betAmountStr, betField, player, i)) {
                        allBetsValid = false;
                        continue;
                    }

                    // [Creating the bet]
                    CardSuit suit = CardSuit.valueOf(selectedSuit); // Stores the Suit value
                    // Builds the bet parsing the TextField String into an int value,
                    // and creates a fictitious FacedCard in base of the Suit selected
                    Bet bet = new Bet(Integer.parseInt(betAmountStr), new FacedCard(CardFace.KNIGHT, suit));
                    playerManager.indexHumanPlayerMakeBet(i, bet.getBetAmount(), bet.getHorseBet()); // Sets the bet into the player
                    choiceBox.setDisable(true);                                                      // If the bet has no error, the inputs
                    choiceBox.getStyleClass().add("choice-box-disabled");                            // becomes disable preventing to make
                    betField.setDisable(true);                                                       // another bet on the same player if
                    betField.getStyleClass().add("text-field-disabled");                             // it requires to confirm again
                    labelMessages.get(i).setVisible(false);
                }
            }
        }
        return allBetsValid; // Returns 'true' if the bet was valid, 'false' otherwise
    }

    /**
     * Configures and sets a bet for a bot player.
     * <p>
     * Creates a list of possible betting options using all card suits with the {@code KNIGHT} face
     * and provides it to the bot along with the maximum and minimum bet limits. The bot then decides
     * its bet based on these options.
     * </p>
     *
     * @param i the bot player whose bet is to be configured
     */
    private void configureBotBet(int i) {
        List<FacedCard> betOptions = Arrays.stream(CardSuit.values())   // Create a list of KNIGHTs cards
                .map(suit -> new FacedCard(CardFace.KNIGHT, suit))      // where the bot can randomly
                .toList();                                              // select one

        // Sets the bet
        playerManager.indexBotPlayerMakeBet(i, new ArrayList<>(betOptions));
    }

    /*
     * /////////////////////////////////////////////////////////////////
     *                      ERROR CONTROL MANAGER
     * /////////////////////////////////////////////////////////////////
     */

    /**
     * Validates the selected suit and bet amount for a player.
     * <p>
     * Checks for errors in the selected suit and bet amount. If both are invalid,
     * displays an error message and marks the bet as invalid. If either one is invalid,
     * the bet is also marked as invalid.
     * </p>
     *
     * @param selectedSuit the suit selected by the player
     * @param choiceBox the choice box used for selecting the suit
     * @param betAmountStr the bet amount entered as a string
     * @param betField the text field used for entering the bet amount
     * @param player the player placing the bet
     * @param i the index of the player
     * @return {@code true} if the bet is valid; {@code false} otherwise
     */
    private boolean validateBet(String selectedSuit, ChoiceBox<String> choiceBox, String betAmountStr, TextField betField, Player player, int i) {
        boolean suitHasError = selectedSuitHasError(selectedSuit, choiceBox, i); // Checks if the Suit ChoiceBox has eny errors showing the messsage
        boolean amountHasError = betAmountHasError(betAmountStr, betField, player, i); // Checks if the bet amount in TextField has eny errors showing the messsage

        // If the error comes from the both sides alert the user and shows a message
        if (suitHasError && amountHasError) {
            manageMessage(labelMessages, i, "You must select a suit and an amount for bet");
            return false;
        } else if (suitHasError || amountHasError) {
            return false;
        }
        return true;
    }

    /**
     * Validates the selected suit for a player's bet.
     * <p>
     * Checks if the selected suit matches the default choice. If so, marks the
     * choice box as invalid, displays an error message, and returns {@code true}.
     * Otherwise, returns {@code false}.
     * </p>
     *
     * @param selectedSuit the suit selected by the player
     * @param choiceBox the choice box used for selecting the suit
     * @param i the index of the player
     * @return {@code true} if the selected suit has an error; {@code false} otherwise
     */
    private boolean selectedSuitHasError(String selectedSuit, ChoiceBox<String> choiceBox, int i) {
        if (selectedSuit.equals(DEFAULT_CHOICE)) { // If the choice is still the default
            markFieldAsInvalid(choiceBox);
            manageMessage(labelMessages, i, "You must select a suit for the bet");
            return true;
        }
        return false;
    }

    /**
     * Validates the bet amount for a player's bet.
     * <p>
     * Checks if the bet amount is missing, below the minimum allowed, or exceeds the player's bankroll.
     * If any condition is met, marks the text field as invalid, displays an appropriate error message,
     * and returns {@code true}. Otherwise, returns {@code false}.
     * </p>
     *
     * @param betAmountStr the bet amount entered as a string
     * @param betField the text field used for entering the bet amount
     * @param player the player placing the bet
     * @param i the index of the player
     * @return {@code true} if the bet amount has an error; {@code false} otherwise
     */
    private boolean betAmountHasError(String betAmountStr, TextField betField, Player player, int i) {
        int betAmount;

        if (betAmountStr == null || betAmountStr.isEmpty()) { // If the bet amount is null or empty
            markFieldAsInvalid(betField);
            manageMessage(labelMessages, i, "You must enter a bet amount");
            return true;
        } else {
            int maxBet = Math.min(playerManager.getMAX_BET(), playerManager.getIndexPlayerBankroll(i));

            // Checks if the input of the bet is a number
            try {
                betAmount = Integer.parseInt(betAmountStr);
            } catch (NumberFormatException e) {
                markFieldAsInvalid(betField);
                manageMessage(labelMessages, i, "Bet must be a number");
                return true;
            }

            // If the bet amount is less than minimum or more than the player's bankeroll
            if (betAmount < playerManager.getMIN_BET()) {
                markFieldAsInvalid(betField);
                manageMessage(labelMessages, i, playerManager.getMIN_BET() + " CHIPS minimum for a bet");
                return true;
            } else if (betAmount > maxBet) {
                markFieldAsInvalid(betField);
                manageMessage(labelMessages, i, "Maximum bet for this player: " + maxBet + " CHIPS");
                return true;
            } else if (betAmount > player.getBankroll()) {
                markFieldAsInvalid(betField);
                manageMessage(labelMessages, i, "You have insuficient chips");
                return true;
            }
        }
        return false;
    }

    /*
     * /////////////////////////////////////////////////////////////////
     *                       AUXILIAR METHODS
     * /////////////////////////////////////////////////////////////////
     */

    /**
     * Displays an error message for a specific player and marks the bet field as invalid.
     *
     * @param labelMessages the list of error message labels
     * @param i             the index of the player
     * @param message       the error message to display
     */
    private void manageMessage(List<Label> labelMessages, int i, String message) {
        labelMessages.get(i).setText(message);
        labelMessages.get(i).setVisible(true);
    }

    /**
     * Updates the text, color, and visibility of a label to display a confirmation message.
     *
     * @param label   the Label to be updated.
     * @param color   the Paint object specifying the color of the text.
     * @param message the message to be displayed in the label.
     */
    private void confirmBetMessage(Label label, Paint color, String message, String styleClass) {
        label.setTextFill(color);
        label.setText(message);
        label.setVisible(true);
        label.getStyleClass().add(styleClass);
    }

    /**
     * Marks a UI field as invalid by adding an appropriate CSS style class.
     *
     * <p>Applies a specific "invalid" style class.</p>
     *
     * @param field the UI field to mark as invalid (must be a {@code ChoiceBox} or {@code TextField})
     */
    private void markFieldAsInvalid(Node field) {
        if (field instanceof ChoiceBox) {
            field.getStyleClass().add("choice-box-invalid");
        } else if (field instanceof TextField) {
            field.getStyleClass().add("text-field-invalid");
        }
    }

    /**
     * Resets the styles of all input fields to their default state.
     * <p>
     * Removes the "invalid" style class from all choice boxes and text fields in the UI.
     * </p>
     */
    private void resetFieldStyles() {
        for (ChoiceBox<String> choiceBox : choiceBoxes) {
            choiceBox.getStyleClass().remove("choice-box-invalid");
        }
        for (TextField betField : betFields) {
            betField.getStyleClass().remove("text-field-invalid");
        }
    }

    /*
     * /////////////////////////////////////////////////////////////////
     *                      VIEW ACTIONS METHODS
     * /////////////////////////////////////////////////////////////////
     */

    /**
     * Transitions to the Race View, passing the PlayerManager instance to the new controller.
     * @param event The ActionEvent triggered by the UI element that calls this method.
     */
    public void goToRace(ActionEvent event) {
        // Load Player Creation view
        FXMLLoader raceLoader = new FXMLLoader(getClass().getResource("/org/horseracegame/RaceView.fxml"));

        BorderPane raceRoot = null;
        try {
            raceRoot = raceLoader.load();
        } catch (IOException e) {
            System.out.println("Error: "+e.getMessage());
        }
        // set the controller
        RaceController raceController = raceLoader.getController();
        // pass the data the controller will use
        raceController.initView(playerManager);
        // get the current stage
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        // Create the Player Creation scene and adds CSS
        Scene raceScene = new Scene(raceRoot);
        raceScene.getStylesheets().add(Objects.requireNonNull(getClass().getResource("/raceView-style.css")).toExternalForm());
        // put the Player Creation scene in the stage
        stage.setScene(raceScene);
        stage.show();
    }
}