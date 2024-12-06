package org.horseracegame.controllers;

import javafx.fxml.FXML;
import javafx.scene.layout.GridPane;
import org.horseracegame.model.Board;
import org.horseracegame.model.GameHorsesRace;
import org.horseracegame.model.PlayerManager;

import java.util.HashSet;

public class RaceController {

    private PlayerManager playerManager;
    private GameHorsesRace gameHorsesRace;
    private Board board;

    @FXML
    private GridPane gridPane;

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

    }

}
