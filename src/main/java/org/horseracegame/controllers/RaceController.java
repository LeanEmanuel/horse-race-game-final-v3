package org.horseracegame.controllers;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;
import javafx.util.Duration;
import org.horseracegame.exceptions.GameExceptions;
import org.horseracegame.model.Board;
import org.horseracegame.model.GameHorsesRace;
import org.horseracegame.model.PlayerManager;
import org.horseracegame.model.deck.Card;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;


public class RaceController {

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
        timeline = new Timeline(new KeyFrame(Duration.seconds(2), event -> playTurn()));
        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();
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

            //Refresh the board
            initializeBoardView();

            //Check for a winner
            Card winner = gameHorsesRace.getWinner();
            if (winner != null) {
                timeline.stop();
                showWinner(winner);
            }
        } catch (GameExceptions.DeckEmptyException e) {
            System.err.println("Error: " + e.getMessage()); //TODO manejar excepcion
            timeline.stop();
        }
    }


    private void playAnimation(boolean isForward) {
        // Ruta base para las imágenes
        String basePath = isForward ? "/images/arrows/forward_frame_" : "/images/arrows/backward_frame_";
        int totalFrames = 8; //Número de frames

        // Lista de imágenes
        List<Image> frames = new ArrayList<>();
        for (int i = 1; i <= totalFrames; i++) {
            String imagePath = basePath + i + ".png";
            frames.add(new Image(getClass().getResource(imagePath).toExternalForm()));
        }

        // Selección del ImageView
        ImageView targetImageView = isForward ? animationForward : animationBackward;

        // Timeline para cambiar las imágenes
        Timeline animationTimeline = new Timeline();
        for (int i = 0; i < frames.size(); i++) {
            int frameIndex = i;
            animationTimeline.getKeyFrames().add(new KeyFrame(
                    Duration.millis(100 * i), // Cambiar cada 100 ms
                    event -> targetImageView.setImage(frames.get(frameIndex))
            ));
        }

        // Configurar el ciclo de la animación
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
}
