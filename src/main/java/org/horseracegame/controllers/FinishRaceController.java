package org.horseracegame.controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.horseracegame.database.DBSaveData;
import org.horseracegame.model.PlayerManager;
import org.horseracegame.model.deck.Card;
import org.horseracegame.model.player.Player;
import org.horseracegame.utils.StringManagement;

import java.io.IOException;
import java.util.*;

/**
 * Controller class for the "Finish Race" screen in the Horse Race Game.
 * It manages the display of race results, player earnings, and updates the game state.
 */
public class FinishRaceController {


    private PlayerManager playerManager;
    private Card winnerCard;
    private HashMap<String, Integer> playerEarnings;
    private ArrayList<String> lostPlayers;
    private DBSaveData dbSaveData = DBSaveData.getInstance();

    @FXML
    private Label title;
    @FXML
    private ImageView winnerCardImage;
    @FXML
    private Button okButton;
    @FXML
    private VBox earningsAndRankingVBox, centralVBox;

    /**
     * Initializes the view by setting the player manager and the winner card.
     * This method also calls initData() to initialize the data and initUI() to display the UI elements.
     *
     * @param playerManager The player manager which holds the game state and player information.
     * @param winnerCard The card that represents the winning horse in the race.
     */
    public void initView(PlayerManager playerManager, Card winnerCard, HashMap<String, Integer> playerEarnings) {
        initData(playerManager, winnerCard, playerEarnings);
        initUI();
    }

    /**
     * Initializes the data for the race results, including setting up the player manager
     * and calculating the player earnings based on the winning card.
     *
     * @param playerManager The player manager which holds the game state and player information.
     * @param winnerCard The card that represents the winning horse in the race.
     */
    private void initData(PlayerManager playerManager, Card winnerCard, HashMap<String, Integer> playerEarnings) {
        this.playerManager = playerManager;
        this.winnerCard = winnerCard;
        this.playerEarnings = playerEarnings;
        this.lostPlayers = this.playerManager.removeLosers();
        dbSaveData.updatePlayer(playerManager);
    }

    /**
     * Initializes the user interface by displaying the race results, player rankings,
     * and game consequences.
     */
    private void initUI() {
        displayTitle();
        displayWinningCard();
        if (playerEarnings.isEmpty()) displayNoWinningBets();
        else displayEarnings();
        displayRanking();
        displayRaceConsecuences();
    }

    /**
     * Displays the title of the finish race screen, showing the winner of the race.
     * The title is set to "The [WinnerCardDescription] won the race!".
     */
    private void displayTitle() {
        title.setText("The "+ winnerCard.getDescription().toLowerCase() +" won the race!");
    }

    /**
     * Displays the image of the winning card in the race.
     * The image path of the winner card is used to load the image.
     */
    private void displayWinningCard() {
        winnerCardImage.setImage(new Image(Objects.requireNonNull(getClass().getResource(winnerCard.getImagePath())).toExternalForm()));
    }

    /**
     * Displays a message that no player won the race, and the pot will carry over to the next round.
     * The message includes the current value of the pot.
     */
    private void displayNoWinningBets() {
        int pot = playerManager.getPot();
        String message = String.format(
                "Nobody guessed the winning Horse, that means that the pot of %d chips stays for the next round!!",
                pot
        );
        Label noEarningsTitle = new Label(message);
        noEarningsTitle.getStyleClass().add("noEarningsTitle");
        earningsAndRankingVBox.getChildren().add(noEarningsTitle);
    }

    /**
     * Displays the earnings of the players who won the race. Each player's name and their corresponding winnings
     * are shown in a list.
     */
    private void displayEarnings() {
        Label title = new Label("Player Earnings:");
        title.getStyleClass().add("earningsTitle");
        earningsAndRankingVBox.getChildren().add(title);

        playerEarnings.forEach(this::setPlayerEarningHBox);

    }

    /**
     * Adds a new horizontal box (HBox) containing the player's name and their earnings to the earnings display.
     *
     * @param playerName The name of the player.
     * @param earnings The earnings the player received based on the bet result.
     */
    private void setPlayerEarningHBox(String playerName, Integer earnings) {
        HBox hBox = new HBox();
        hBox.getStyleClass().add("playerEarningHBox");

        String displayName = (playerName != null) ? playerName : "Unknown Player";
        Label name = new Label(displayName);
        name.getStyleClass().add("playerEarningName");

        String earningsDisplay = (earnings != null) ? earnings.toString() : "0";
        Label earning = new Label(earningsDisplay);
        earning.getStyleClass().add("playerEarningEarning");

        hBox.getChildren().addAll(name,earning);
        earningsAndRankingVBox.getChildren().add(hBox);
    }

    /**
     * Displays the ranking of all players based on their bankroll.
     * The players are sorted in descending order and displayed with their rank.
     */
    private void displayRanking() {
        ArrayList<Player> players = playerManager.getPlayers();
        Collections.sort(players);

        // Prepare and append the Ranking title
        Label rankingTitleLabel = new Label("PLAYER RANKING");
        rankingTitleLabel.getStyleClass().add("rankingTitle");
        earningsAndRankingVBox.getChildren().add(rankingTitleLabel);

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
            earningsAndRankingVBox.getChildren().add(row);
        }
    }

    /**
     * Displays the consequences of the current round, including the names of guessing players,
     * removed players, and whether the game continues.
     */
    private void displayRaceConsecuences() {
        displayGuessingPlayers();
        displayRemovedPlayers();
        displayIfGameContinues();
    }

    /**
     * Displays the names of players who correctly guessed the winning horse.
     */
    private void displayGuessingPlayers() {
        if (playerEarnings.isEmpty()) return;

        StringBuilder message = new StringBuilder("Congratulations to the winning bidders: ");
        Set<String> playerNamesSet = playerEarnings.keySet();
        for (String name : playerNamesSet) {
            message.append(name).append(", ");
        }

        if (!message.isEmpty()) {
            message.delete(message.length() - 2, message.length());
            message.append(".");
        }

        Label label = new Label(message.toString());
        label.getStyleClass().add("guessingPlayersMessage");
        centralVBox.getChildren().add(label);
    }

    /**
     * Displays the names of players who doesn't have enough chips and are removed from the game.
     */
    private void displayRemovedPlayers() {
        if (lostPlayers.isEmpty()) return;

        StringBuilder message = new StringBuilder("The following players doesn't have enough chips and will abandon the game: ");
        for (String name : lostPlayers) {
            message.append(name).append(", ");
        }

        if (!message.isEmpty()) {
            message.delete(message.length() - 2, message.length());
            message.append(".");
        }

        Label label = new Label(message.toString());
        label.getStyleClass().add("removedPlayersMessage");
        centralVBox.getChildren().add(label);
    }

    /**
     * Displays a message indicating whether the game continues or is over.
     * If the game is over, it also displays the result.
     */
    private void displayIfGameContinues() {

        // Determine the game state and prepare the main message
        boolean gameOver = playerManager.isGameOver();
        String mainMessage = gameOver
                ? "The game is over! Let's check the results:"
                : "There are still contenders, and the game goes on!";
        Label isGameOverLabel = new Label(mainMessage);
        isGameOverLabel.getStyleClass().add("isGameOverMessage");
        centralVBox.getChildren().add(isGameOverLabel);


        // If the game is over, display the result message
        if (gameOver) {
            // Completly deletes the game if it has been ended
            dbSaveData.deleteEndedGame();
            
            String resultMessage = prepareGameOverResultMessage();
            Label gameOverResultLabel = new Label(resultMessage);
            gameOverResultLabel.getStyleClass().add("gameOverResultMessage");
            centralVBox.getChildren().add(gameOverResultLabel);
        }
    }

    /**
     * Prepares the result message for the game over scenario.
     *
     * @return The result message based on whether a human player won.
     */
    private String prepareGameOverResultMessage() {
        Player humanWinner = playerManager.getHumanWinner();
        if (humanWinner == null) {
            return "All human players have lost. Better luck next time!";
        }
        return "Congratulations to " + humanWinner.getUserName() + "! You have won the game!";
    }

    /**
     * Handles the transition to the Welcome View of the application.
     * If the game is over, it resets the player manager to a new instance.
     * Loads the WelcomeView.fxml file, initializes its controller, and sets the scene to the current stage.
     *
     * @param event The ActionEvent that triggered this method, typically a button click.
     */
    public void returnToWelcomeView(ActionEvent event) {
        // Reset the player manager if the game is over
        if (playerManager.isGameOver()) playerManager = new PlayerManager();

        FXMLLoader welcomeViewLoader = new FXMLLoader(getClass().getResource("/org/horseracegame/WelcomeView.fxml"));
        BorderPane welcomeViewRoot = null;
        try {
            welcomeViewRoot = welcomeViewLoader.load();
        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
        }
        WelcomeController welcomeController = welcomeViewLoader.getController();
        welcomeController.initView(playerManager);
        Stage stage = (Stage) ((javafx.scene.Node) event.getSource()).getScene().getWindow();
        Scene welcomeViewScene = new Scene(welcomeViewRoot);
        welcomeViewScene.getStylesheets().add(Objects.requireNonNull(getClass().getResource("/welcomeView-style.css")).toExternalForm());
        stage.setScene(welcomeViewScene);
        stage.show();
    }
}
