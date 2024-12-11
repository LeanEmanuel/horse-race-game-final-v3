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
import org.horseracegame.utils.Colors;
import org.horseracegame.utils.Pause;
import org.horseracegame.view.ConsoleView;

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

    public void initView(PlayerManager playerManager, Card winnerCard) {
        initData(playerManager, winnerCard);
        initUI();
    }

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

    private void displayTitle() {
        title.setText("The "+ winnerCard.getDescription().toLowerCase() +" won the race!");
    }

    private void displayWinningCard() {
        winnerCardImage.setImage(new Image(Objects.requireNonNull(getClass().getResource(winnerCard.getImagePath())).toExternalForm()));
    }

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

    private void displayEarnings() {
        Label title = new Label("Player Earnings:");
        title.getStyleClass().add("earningsTitle");
        earningsAndRankingVBox.getChildren().add(title);

        playerEarnings.forEach(this::setPlayerEarningHBox);

    }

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


    public void displayNoWinningBets(int pot) {
        System.out.println(Colors.colorize("Nobody guessed the winning Horse, that means that the pot of " + pot + " chips stays for the next round!!", Colors.BLUE));
        Pause.untilEnter();
    }
    public void displayEarnings(HashMap<String, Integer> playerEarnings) {
        System.out.println(Colors.colorize("Winners:", Colors.BLUE));
        playerEarnings.forEach((playerName, earnings) ->
                System.out.println(
                        (Colors.colorize("🐴 "+playerName,Colors.ORANGE)+
                                Colors.colorize(" won "+ earnings + " \uD83C\uDF6A chips.", Colors.BLUE))));
    }

    private void handleWinnerHorseRepercussions(Card winner) {
        ConsoleView consoleView = new ConsoleView();
        consoleView.displayRaceWinner(winner); // Display the winning horse to the players.
        HashMap<String, Integer> playerEarnings = playerManager.distributeBetsAfterRace(winner);

        // Distribute bets based on the winner, also display if there are no winning bets.
        if (playerEarnings.isEmpty()) consoleView.displayNoWinningBets(playerManager.getPot());
        consoleView.displayEarnings(playerEarnings);
        // removes players with not enough bankroll to keep playing and display remaining players.
        if (playerManager.removeLosers()) consoleView.displaySomePlayersLostMessage();
        if (playerManager.isGameOver()) concludeGame();
        consoleView.displayPlayersRanking(playerManager.getPlayers());
    }

    private void concludeGame() {
    }

}
