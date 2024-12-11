package org.horseracegame.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import org.horseracegame.model.PlayerManager;
import org.horseracegame.model.deck.Card;

import java.util.HashMap;
import java.util.Objects;


public class FinishRaceController {


    private PlayerManager playerManager;
    private Card winnerCard;
    private HashMap<String, Integer> playerEarnings;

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
    public void initView(PlayerManager playerManager, Card winnerCard) {
        initData(playerManager, winnerCard);
        initUI();
    }

    /**
     * Initializes the data for the race results, including setting up the player manager
     * and calculating the player earnings based on the winning card.
     *
     * @param playerManager The player manager which holds the game state and player information.
     * @param winnerCard The card that represents the winning horse in the race.
     */
    private void initData(PlayerManager playerManager, Card winnerCard) {
        this.playerManager = playerManager;
        this.winnerCard = winnerCard;
        this.playerEarnings = this.playerManager.distributeBetsAfterRace(this.winnerCard);
    }


    private void initUI() {
        displayTitle();
        displayWinningCard();
        if (playerEarnings.isEmpty()) displayNoWinningBets();
        else displayEarnings();
        /*displayRanking();
        displayConsecuences();*/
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

}
