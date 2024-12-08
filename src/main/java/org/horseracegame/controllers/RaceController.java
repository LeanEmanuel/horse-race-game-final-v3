package org.horseracegame.controllers;

import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;
import org.horseracegame.model.Board;
import org.horseracegame.model.GameHorsesRace;
import org.horseracegame.model.PlayerManager;
import org.horseracegame.model.deck.Card;

import java.lang.reflect.Field;
import java.util.HashSet;

public class RaceController {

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


    private PlayerManager playerManager;
    private GameHorsesRace gameHorsesRace;
    private Board board;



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
        //TODO
        System.out.println("GridPane: " + gridPane);
        initializeBoardView();

    }


    /**
     * Initializes the board view by placing horse cards in their starting positions.
     * This method iterates over the 2D board array and assigns images of the cards
     * to the corresponding panes in the GridPane.
     */
    private void initializeBoardView() {
        // Ejemplo: Configurar las cartas iniciales en los Pane
        Card[][] boardArray = board.getBoard();

        for (int row = 0; row < boardArray.length; row++) {
            for (int col = 0; col < boardArray[row].length; col++) {
                // Obtén el Pane usando su fx:id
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
            System.err.println("Error al obtener el Pane con id: pane_" + row + "_" + col);
            return null;
        }
    }
}
