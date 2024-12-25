package org.horseracegame.database;

import org.horseracegame.model.GameDefaults;
import org.horseracegame.model.GameSessionManager;
import org.horseracegame.model.PlayerManager;
import org.horseracegame.model.player.Human;
import org.horseracegame.model.player.Player;

import java.sql.*;

//TODO Métodos para guardar la información
public class DBSaveData {

    private static DBSaveData instance;
    private final DBConnection dbInstance = DBConnection.getInstance();

    private DBSaveData() {
    }

    public static synchronized DBSaveData getInstance() {
        if (instance == null) {
            instance = new DBSaveData();
        }
        return instance;
    }

    public void saveNewGame() {
        int gameId;

        try (Connection connection = dbInstance.openConnection();
             PreparedStatement insertGame = connection.prepareStatement(
                     "INSERT INTO game (is_race_active, pot) VALUES (?,?)",
                     Statement.RETURN_GENERATED_KEYS)) {

            insertGame.setBoolean(1, GameDefaults.DEFAULT_IS_RACE_ACTIVE);
            insertGame.setInt(2, GameDefaults.DEFAULT_POT);
            insertGame.executeUpdate();


            try (ResultSet generatedKeys = insertGame.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    gameId = generatedKeys.getInt(1);

                    GameSessionManager.getInstance().setCurrentGameId(gameId);
                }
            }

        } catch (SQLException e) {
            handleSQLException(e);
        }
    }

    public void saveGameBetsAndPot(PlayerManager playerManager) {
        try (Connection connection = dbInstance.openConnection();
             PreparedStatement insertPlayer = connection.prepareStatement(
                     "INSERT INTO player (game_id, player_position, player_name, is_human, bankroll, card_code_bet, amount_bet, active) VALUES (?, ?, ?, ?, ?, ?, ?, ?) " +
                             "ON DUPLICATE KEY UPDATE bankroll = VALUES(bankroll), card_code_bet = VALUES(card_code_bet), amount_bet = VALUES(amount_bet)")) {

            for (int i = 0; i < playerManager.getPlayers().size(); i++) {
                Player player = playerManager.getIndexPlayer(i);

                insertPlayer.setInt(1, GameSessionManager.getInstance().getCurrentGameId());
                insertPlayer.setInt(2, i +1);
                insertPlayer.setString(3, player.getUserName());
                insertPlayer.setBoolean(4, player.isHuman());
                insertPlayer.setInt(5, player.getBankroll());
                insertPlayer.setString(6, player.getBet().getHorseBet().getSuit().name());
                insertPlayer.setInt(7, player.getBet().getBetAmount());
                insertPlayer.setBoolean(8, player.getActive());

                insertPlayer.addBatch();
            }
            insertPlayer.executeBatch();
        } catch (SQLException e) {
            handleSQLException(e);
        }
    }

    public void updateGameActive(Boolean isActive, int pot) {
        try (Connection connection = dbInstance.openConnection();
            PreparedStatement updateGameState = connection.prepareStatement(
                    "UPDATE game SET is_race_active = ?, pot = ? WHERE game_id = ?")) {

            updateGameState.setBoolean(1, isActive);
            updateGameState.setInt(2, pot);
            updateGameState.setInt(3, GameSessionManager.getInstance().getCurrentGameId());

            updateGameState.executeUpdate();

        } catch (SQLException e) {
            handleSQLException(e);
        }
    }

    // TODO Dar una vuelta al código, se necesita guardar la info básica de los players en cuanto se crean.

    private void handleSQLException(SQLException e) {
        System.out.println("Database error: " + e.getMessage());
        e.printStackTrace();
    }
}
