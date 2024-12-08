package org.horseracegame.controllers;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;
import javafx.util.Duration;
import org.horseracegame.exceptions.GameExceptions;
import org.horseracegame.model.Board;
import org.horseracegame.model.GameHorsesRace;
import org.horseracegame.model.PlayerManager;
import org.horseracegame.model.deck.Card;
import org.horseracegame.model.deck.CardSuit;

import java.io.IOException;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;


public class RaceController {

    @FXML
    private Label announcerCommentsLabel;
    @FXML
    private Label turnLabel;
    @FXML
    private Button playPauseButton;
    @FXML
    private Button skipButton;
    @FXML
    private ImageView animationForward;
    @FXML
    private ImageView animationBackward;
    @FXML
    private ImageView currentCardImage;

    @FXML
    private GridPane gridPane;
    @FXML
    private Pane pane_0_0;
    @FXML
    private Pane pane_0_1;
    @FXML
    private Pane pane_0_2;
    @FXML
    private Pane pane_0_3;
    @FXML
    private Pane pane_0_4;
    @FXML
    private Pane pane_0_5;
    @FXML
    private Pane pane_0_6;
    @FXML
    private Pane pane_0_7;
    @FXML
    private Pane pane_0_8;

    @FXML
    private Pane pane_1_0;
    @FXML
    private Pane pane_1_1;
    @FXML
    private Pane pane_1_2;
    @FXML
    private Pane pane_1_3;
    @FXML
    private Pane pane_1_4;
    @FXML
    private Pane pane_1_5;
    @FXML
    private Pane pane_1_6;
    @FXML
    private Pane pane_1_7;
    @FXML
    private Pane pane_1_8;

    @FXML
    private Pane pane_2_0;
    @FXML
    private Pane pane_2_1;
    @FXML
    private Pane pane_2_2;
    @FXML
    private Pane pane_2_3;
    @FXML
    private Pane pane_2_4;
    @FXML
    private Pane pane_2_5;
    @FXML
    private Pane pane_2_6;
    @FXML
    private Pane pane_2_7;
    @FXML
    private Pane pane_2_8;

    @FXML
    private Pane pane_3_0;
    @FXML
    private Pane pane_3_1;
    @FXML
    private Pane pane_3_2;
    @FXML
    private Pane pane_3_3;
    @FXML
    private Pane pane_3_4;
    @FXML
    private Pane pane_3_5;
    @FXML
    private Pane pane_3_6;
    @FXML
    private Pane pane_3_7;
    @FXML
    private Pane pane_3_8;

    private Timeline timeline;
    private PlayerManager playerManager;
    private GameHorsesRace gameHorsesRace;
    private Board board;
    private boolean movesForward;
    private boolean isPlaying = true; //Estado del botón Play/Pause


    /**
     * Sets the player model data for use in the view.
     *
     * @param playerManager The PlayerManager instance containing the model data.
     */
    public void initView(PlayerManager playerManager) {
        this.playerManager = playerManager;

        gameHorsesRace = new GameHorsesRace();
        gameHorsesRace.prepareDeck();
        gameHorsesRace.getReady();

        board = gameHorsesRace.getBoard();
        initializeBoardView();
        enableControlButtons();
        playRace();
    }


    /**
     * Initializes the board view by placing horse cards in their starting positions.
     * This method iterates over the 2D board array and assigns images of the cards
     * to the corresponding panes in the GridPane.
     */
    private void initializeBoardView() {
        Card[][] boardArray = board.getBoard();

        for (int row = 0; row < boardArray.length; row++) {
            for (int col = 0; col < boardArray[row].length; col++) {

                Pane pane = getPaneById(row, col);

                if (pane != null) {
                    pane.getChildren().clear();
                    Card card = boardArray[row][col];
                    if (card != null) {
                        ImageView cardImage = new ImageView(getClass().getResource(card.getImagePath()).toExternalForm());
                        cardImage.setFitHeight(90.0);
                        cardImage.setFitWidth(56.0);

                        // Vincula la posición X y Y para centrar la imagen
                        cardImage.layoutXProperty().bind(pane.widthProperty().subtract(cardImage.fitWidthProperty()).divide(2));
                        cardImage.layoutYProperty().bind(pane.heightProperty().subtract(cardImage.fitHeightProperty()).divide(2));
                        pane.getChildren().add(cardImage);
                    }
                }
            }
        }
    }


    /**
     * Starts the horse race by initializing a timeline that calls the {@code playTurn()} method
     * every 2 seconds, simulating the progression of the game.
     */
    public void playRace() {
        timeline = new Timeline(new KeyFrame(Duration.seconds(1), event -> playTurn()));
        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();
        playPauseButton.setText("Pause");
        isPlaying = true;
    }


    /**
     * Simulates a single turn of the horse race. This method updates the game state by:
     * <ul>
     *     <li>Executing the turn logic from the game controller.</li>
     *     <li>Updating the currently displayed card on the view.</li>
     *     <li>Refreshing the board to reflect the updated positions of the horses.</li>
     *     <li>Checking for a winner and stopping the race if one is found.</li>
     * </ul>
     * <p>
     * If the deck is empty, it stops the timeline and logs an error message.
     */
    private void playTurn() {
        try {
            //Turn logic
            movesForward = gameHorsesRace.takeTurn();
            Card drawnCard = gameHorsesRace.getLastDrawnCard();
            playAnimation(movesForward);

            //Update displayed card
            currentCardImage.setImage(new Image(getClass().getResource(drawnCard.getImagePath()).toExternalForm()));

            //Actualizar info de turno
            turnLabel.setText("Turn: " + gameHorsesRace.getCurrentTurn());

            // Generate and update announcer comments
            boolean isInFirstPosition = isHorseInFirstPosition(drawnCard, board);
            String announcerComment = narrateTurnResult(movesForward, isInFirstPosition).toString();
            announcerCommentsLabel.setText(announcerComment);

            //Refresh the board
            initializeBoardView();

            //Check for a winner
            Card winner = gameHorsesRace.getWinner();
            if (winner != null) {
                timeline.stop();
                disableControlButtons();
                showWinner(winner);
                goToFinishRace(winner);
            }
        } catch (GameExceptions.DeckEmptyException e) {
            System.err.println("Error: " + e.getMessage()); //TODO manejar excepcion
            timeline.stop();
        }
    }


    private void disableControlButtons() {
        skipButton.setDisable(true);
        playPauseButton.setDisable(true);
    }

    private void enableControlButtons() {
        skipButton.setDisable(false);
        playPauseButton.setDisable(false);
    }


    /**
     * Plays an animation for a directional arrow (forward or backward).
     * <p>
     * The animation consists of sequentially displaying a series of images (frames) to simulate motion.
     * The animation direction is determined by the {@code isForward} parameter.
     * If the animation is backward, the order of frames is reversed.
     * </p>
     *
     * @param isForward {@code true} for forward animation, {@code false} for backward animation.
     */
    private void playAnimation(boolean isForward) {
        //Define the base path for the animation frames based on the direction
        String basePath = isForward ? "/images/arrows/forward_frame_" : "/images/arrows/backward_frame_";
        int totalFrames = 8; //Número de frames

        //Load the images into a list
        List<Image> frames = new ArrayList<>();
        for (int i = 1; i <= totalFrames; i++) {
            String imagePath = basePath + i + ".png";
            frames.add(new Image(getClass().getResource(imagePath).toExternalForm()));
        }

        //If the animation is backward, reverse the order of the frames
        if (!isForward) {
            Collections.reverse(frames);
        }

        //Select the appropriate ImageView for the animation
        ImageView targetImageView = isForward ? animationForward : animationBackward;

        // Create a Timeline to manage the animation sequence
        Timeline animationTimeline = new Timeline();
        for (int i = 0; i < frames.size(); i++) {
            int frameIndex = i;
            animationTimeline.getKeyFrames().add(new KeyFrame(
                    Duration.millis(100 * i), //Cambiar delay animación de las flechas
                    event -> targetImageView.setImage(frames.get(frameIndex))
            ));
        }

        //Configure the animation settings
        animationTimeline.setCycleCount(1); // Ejecutar una vez
        animationTimeline.setOnFinished(event -> targetImageView.setImage(null)); // Limpiar al finalizar
        animationTimeline.play();
    }


    /**
     * Displays the winner of the horse race.
     *
     * @param winnerCard the {@code Card} representing the winning horse.
     */
    private void showWinner(Card winnerCard) {
        System.out.println("The winning horse is: " + winnerCard.getSuit() + "!");
    }

    @FXML
    private void onSkipButtonPressed() {
        if (timeline != null && timeline.getStatus() == Timeline.Status.RUNNING) {
            timeline.pause(); //Pausar la animación automática
        }
        playPauseButton.setText("Play");
        playTurn();
    }

    @FXML
    private void onPlayPauseButtonPressed() {
        if (isPlaying) {
            timeline.pause(); // Pausa el Timeline
            playPauseButton.setText("Play"); // Cambia el texto del botón
        } else {
            timeline.play(); // Reanuda el Timeline
            playPauseButton.setText("Pause"); // Cambia el texto del botón
        }
        isPlaying = !isPlaying; // Cambia el estado
    }

    /**
     * Retrieves the Pane object corresponding to a specific row and column
     * in the GridPane using its fx:id.
     *
     * <p>This method constructs the fx:id based on the row and column indices,
     * and uses reflection to access the corresponding field in the controller.
     *
     * @param row The row index of the Pane.
     * @param col The column index of the Pane.
     * @return The Pane object if found, or null if no Pane matches the given indices.
     */
    private Pane getPaneById(int row, int col) {
        try {
            String paneId = "pane_" + row + "_" + col;
            Field field = this.getClass().getDeclaredField(paneId);
            field.setAccessible(true);
            return (Pane) field.get(this);
        } catch (Exception e) {
            System.err.println("Error al obtener el Pane con id: pane_" + row + "_" + col); //TODO manejar la exepcion
            return null;
        }
    }


    private boolean isHorseInFirstPosition(Card drawnCard, Board board) {
        CardSuit suit = drawnCard.getSuit();
        Card[][] boardArray = board.getBoard();

        // checks if there is a card with the same suit in the first column
        for (Card[] cards : boardArray) {
            if (cards[0] != null && cards[0].getSuit() == suit) {
                return true;  // the horse of the same suit as the last drawn card is in the first position
            }
        }
        return false;  // the horse is not in the first position
    }


    private StringBuilder narrateTurnResult(boolean movesForward, boolean isInFirstPosition) {
        StringBuilder narration = new StringBuilder();

        if (movesForward) {
            narration.append(forwardNormal());
        } else {
            if (isInFirstPosition) {
                narration.append(backwardsFromFirstPosition());
            } else {
                narration.append(backwardsNormal());
            }
        }
        return narration;
    }


    private StringBuilder forwardNormal() {
        String[] phrases = {
                "The horse moves steadily forward.",
                "With determination, the horse advances.",
                "The horse continues its journey, moving forward.",
                "A smooth stride forward for the horse.",
                "The horse picks up speed as it moves ahead."
        };
        Random random = new Random();
        int index = random.nextInt(phrases.length);
        return new StringBuilder(phrases[index]);
    }

    private StringBuilder backwardsFromFirstPosition() {
        String[] phrases = {
                "The horse is at the starting line and cannot move backward.",
                "The horse tries to move backward but remains at the first position.",
                "The horse cannot retreat from the first position; it stays put.",
                "The horse attempts to go backward, but it's already at the beginning of the track.",
                "The horse realizes it can't move backward from the first position."
        };
        Random random = new Random();
        int index = random.nextInt(phrases.length);
        return new StringBuilder(phrases[index]);
    }


    private StringBuilder backwardsNormal() {
        String[] phrases = {
                "The horse gallops backward, making strategic moves.",
                "The horse takes a step back, reassessing its position.",
                "With a swift retreat, the horse moves back on the track.",
                "The horse gracefully backs away, looking for a better angle.",
                "In a tactical maneuver, the horse retreats to gain an advantage."
        };
        Random random = new Random();
        int index = random.nextInt(phrases.length);
        return new StringBuilder(phrases[index]);
    }


    public void goToFinishRace(Card winnerCard) {
        // Load Player Creation view
        FXMLLoader finishRaceLoader = new FXMLLoader(getClass().getResource("/org/horseracegame/FinishRaceView.fxml"));

        BorderPane finishRaceRoot;
        try {
            finishRaceRoot = finishRaceLoader.load();
        } catch (IOException e) {
            throw new RuntimeException(e); //TODO decidir que hacer con esto
        }
        // set the controller
        FinishRaceController finishRaceController = finishRaceLoader.getController();
        // pass the data the controller will use
        finishRaceController.initView(playerManager, winnerCard);
        // get the current stage
        Stage stage = (Stage) turnLabel.getScene().getWindow();
        // Create the Player Creation scene and adds CSS
        Scene finishRaceScene = new Scene(finishRaceRoot);
        finishRaceScene.getStylesheets().add(getClass().getResource("/raceView-style.css").toExternalForm());
        // put the Player Creation scene in the stage
        stage.setScene(finishRaceScene);
        stage.show();
    }
}
