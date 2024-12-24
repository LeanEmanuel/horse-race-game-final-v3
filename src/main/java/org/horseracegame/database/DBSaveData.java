package org.horseracegame.database;

import org.horseracegame.model.PlayerManager;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;

public class DBSaveData {

    private final DBConnection dbInstance = DBConnection.getInstance();

    //TODO Métodos para guardar la información

    private void handleSQLException(SQLException e) {
        System.out.println("Database error: " + e.getMessage());
        e.printStackTrace();
    }

    /*private void saveNewGame(PlayerManager playerManager) {
        int gameId = -1;

        try (Connection connection = dbInstance.openConnection();
            PreparedStatement insertGame = connection.prepareStatement(
                    "INSERT INTO game (current_turn, is_race_active, pot) VALUES (?,?,?)",
                    Statement.RETURN_GENERATED_KEYS)) {

            insertGame.setInt(1)
        } catch () {

        }
    }*/

    /*private void saveGameBetsAndPot(PlayerManager playerManager) {
        try (Connection connection = dbInstance.openConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "INSERT INTO player (player_position, game_id, bankroll) VALUES (?, ?, ?) " +
                             "ON DUPLICATE KEY UPDATE player_name = VALUES(player_name), bankroll = VALUES(bankroll)")) {

        } catch () {

        }
    }*/
}
