package org.horseracegame.database;

import org.horseracegame.model.Board;
import org.horseracegame.model.deck.Card;
import org.horseracegame.model.deck.CardFace;
import org.horseracegame.model.player.Human;
import org.horseracegame.model.sessionmanager.GameDefaults;
import org.horseracegame.model.GameHorsesRace;
import org.horseracegame.model.sessionmanager.CurrentGame;
import org.horseracegame.model.PlayerManager;
import org.horseracegame.model.player.Player;

import java.sql.*;
import java.util.ArrayList;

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

    public void saveGameAndPlayers(PlayerManager playerManager) {
        Connection connection = null;
        try {
            connection = dbInstance.openConnection();
            connection.setAutoCommit(false);

            int gameId;

            try (PreparedStatement insertGame = connection.prepareStatement(
                    "INSERT INTO game (is_race_active, current_turn, pot) VALUES (?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS)) {

                insertGame.setBoolean(1, GameDefaults.DEFAULT_IS_RACE_ACTIVE);
                insertGame.setInt(2, GameDefaults.DEFAULT_CURRENT_TURN);
                insertGame.setInt(3, GameDefaults.DEFAULT_POT);

                insertGame.executeUpdate();

                try (ResultSet generatedKeys = insertGame.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        gameId = generatedKeys.getInt(1);
                        CurrentGame.getInstance().setCurrentGameId(gameId);
                    } else {
                        throw new SQLException("Failed to retrieve game ID.");
                    }
                }
            }

            try (PreparedStatement insertPlayer = connection.prepareStatement(
                    "INSERT INTO player (game_id, player_position, player_name, amount_bet, card_code_bet, bankroll, is_human) VALUES (?, ?, ?, ?, ?, ?, ?)")) {

                for (int i = 0; i < playerManager.getPlayers().size(); i++) {
                    Player player = playerManager.getIndexPlayer(i);

                    insertPlayer.setInt(1, gameId);
                    insertPlayer.setInt(2, i);
                    insertPlayer.setString(3, player.getUserName());
                    insertPlayer.setInt(4, GameDefaults.DEFAULT_BET_AMOUNT);
                    insertPlayer.setString(5, GameDefaults.DEFAULT_CARD_CODE);
                    insertPlayer.setInt(6, player.getBankroll());
                    insertPlayer.setBoolean(7, player.isHuman());

                    insertPlayer.addBatch();
                }
                insertPlayer.executeBatch();
            }

            connection.commit();
        } catch (SQLException e) {
            try {
                if (!connection.getAutoCommit()) {
                    connection.rollback();
                }
            } catch (SQLException rollbackException) {
                handleSQLException(rollbackException);
            }
            handleSQLException(e);
        } finally {
            if (connection != null) {
                dbInstance.closeConnection();
            }
        }
    }

    public void saveGameStateAndBets(Boolean isActive, PlayerManager playerManager) {
        Connection connection = null;
        try {
            connection = dbInstance.openConnection();
            connection.setAutoCommit(false);

            try (PreparedStatement updateGameState = connection.prepareStatement(
                    "UPDATE game SET is_race_active = ?, pot = ? WHERE game_id = ?")) {

                updateGameState.setBoolean(1, isActive);
                updateGameState.setInt(2, playerManager.getPot());

                updateGameState.setInt(3, CurrentGame.getInstance().getCurrentGameId());

                updateGameState.executeUpdate();
            }

            try (PreparedStatement updatePlayer = connection.prepareStatement(
                    "UPDATE player SET amount_bet = ?, card_code_bet = ?, bankroll = ? WHERE game_id = ? AND player_position = ?")) {

                for (int i = 0; i < playerManager.getPlayers().size(); i++) {
                    Player player = playerManager.getIndexPlayer(i);

                    updatePlayer.setInt(1, player.getBet().getBetAmount());
                    updatePlayer.setString(2, player.getBet().getHorseBet().getSuit().name());
                    updatePlayer.setInt(3, player.getBankroll());

                    updatePlayer.setInt(4, CurrentGame.getInstance().getCurrentGameId());
                    updatePlayer.setInt(5, i);

                    updatePlayer.addBatch();
                }
                updatePlayer.executeBatch();
            }

            connection.commit();
        } catch (SQLException e) {
            try {
                if (!connection.getAutoCommit()) {
                    connection.rollback();
                }
            } catch (SQLException rollbackException) {
                handleSQLException(rollbackException);
            }
            handleSQLException(e);
        } finally {
            if (connection != null) {
                dbInstance.closeConnection();
            }
        }
    }

    public void saveCardAndBoardState(GameHorsesRace gameHorsesRace) {
        Connection connection = null;
        try {
            connection = dbInstance.openConnection();
            connection.setAutoCommit(false);

            // Save current turn
            try (PreparedStatement updateTurn = connection.prepareStatement(
                    "UPDATE game SET current_turn = ? WHERE game_id = ?")) {

                updateTurn.setInt(1, gameHorsesRace.getCurrentTurn());

                updateTurn.setInt(2, CurrentGame.getInstance().getCurrentGameId());

                updateTurn.executeUpdate();
            }

            // Save last drawn card
            try (PreparedStatement addCard = connection.prepareStatement(
                    "INSERT INTO drawncards (game_id, card_code) VALUES (?, ?)")) {

                addCard.setInt(1, CurrentGame.getInstance().getCurrentGameId());
                addCard.setString(2, gameHorsesRace.getLastDrawnCard().getCardCode());

                addCard.executeUpdate();
            }

            // Save board state
            try (PreparedStatement boardState = connection.prepareStatement(
                    "INSERT INTO gameboard (game_id, horse_index, position) VALUES (?, ?, ?) " +
                            "ON DUPLICATE KEY UPDATE position = VALUES(position)")) {

                boardState.setInt(1, CurrentGame.getInstance().getCurrentGameId());

                for (int i = 0; i < gameHorsesRace.getHorses().size(); i++) {
                    boardState.setInt(2, i);
                    boardState.setInt(3, gameHorsesRace.getBoard().getHorsePosition(i));

                    boardState.addBatch();
                }
                boardState.executeBatch();
            }

            connection.commit();
        } catch (SQLException e) {
            try {
                if (!connection.getAutoCommit()) {
                    connection.rollback();
                }
            } catch (SQLException rollbackException) {
                handleSQLException(rollbackException);
            }
            handleSQLException(e);
        } finally {
            if (connection != null) {
                dbInstance.closeConnection();
            }
        }
    }

    public void eliminatePlayers(PlayerManager playerManager) {
        Connection connection = null;
        try {
            connection = dbInstance.openConnection();
            connection.setAutoCommit(false);

            try (PreparedStatement eliminatePlayer = connection.prepareStatement(
                    "DELETE FROM player WHERE game_id = ? AND player_position = ?")) {

                for (int i = 0; i < playerManager.getPlayers().size(); i++) {
                    if (playerManager.getIndexPlayerBankroll(i) < playerManager.getMIN_BET()) {

                        eliminatePlayer.setInt(1, CurrentGame.getInstance().getCurrentGameId());
                        eliminatePlayer.setInt(2, i);

                        eliminatePlayer.addBatch();
                    }
                }
                eliminatePlayer.executeBatch();
            }

            connection.commit();
        } catch (SQLException e) {
            try {
                if (!connection.getAutoCommit()) {
                    connection.rollback();
                }
            } catch (SQLException rollbackException) {
                handleSQLException(rollbackException);
            }
            handleSQLException(e);
        } finally {
            if (connection != null) {
                dbInstance.closeConnection();
            }
        }
    }

    public void updatePlayer(PlayerManager playerManager) {
        Connection connection = null;
        try {
            connection = dbInstance.openConnection();
            connection.setAutoCommit(false);

            try (PreparedStatement updatePlayer = connection.prepareStatement(
                    "INSERT INTO player (game_id, player_position, player_name, amount_bet, card_code_bet, bankroll, is_human) " +
                            "VALUES (?, ?, ?, ?, ?, ?, ?)" +
                            "ON DUPLICATE KEY UPDATE " +
                            "amount_bet = VALUES(amount_bet), " +
                            "card_code_bet = VALUES(card_code_bet), " +
                            "bankroll = VALUES(bankroll);")) {

                for (Player player : playerManager.getPlayers()) {
                    if (player == null) {
                        continue;
                    }
                    String cardSuit = (player.getBet() != null && player.getBet().getHorseBet() != null)
                            ? player.getBet().getHorseBet().getSuit().name()
                            : null;

                    updatePlayer.setInt(1, CurrentGame.getInstance().getCurrentGameId());
                    updatePlayer.setInt(2, playerManager.getPlayers().indexOf(player));
                    updatePlayer.setString(3, player.getUserName());
                    updatePlayer.setInt(4, player.getBet() != null ? player.getBet().getBetAmount() : 0);
                    updatePlayer.setString(5, cardSuit);
                    updatePlayer.setInt(6, player.getBankroll());
                    updatePlayer.setBoolean(7, player instanceof Human);

                    updatePlayer.addBatch();
                }
                updatePlayer.executeBatch();
            }

            connection.commit();
        } catch (SQLException e) {
            try {
                if (!connection.getAutoCommit()) {
                    connection.rollback();
                }
            } catch (SQLException rollbackException) {
                handleSQLException(rollbackException);
            }
            handleSQLException(e);
        } finally {
            if (connection != null) {
                dbInstance.closeConnection();
            }
        }
    }

    public void updateBoard(GameHorsesRace gameHorsesRace) {
        Connection connection = null;
        try {
            connection = dbInstance.openConnection();
            connection.setAutoCommit(false);

            try (PreparedStatement resetBoard = connection.prepareStatement(
                    "UPDATE gameboard SET position = ? WHERE game_id = ?")) {
                for (int i = 0; i < gameHorsesRace.getHorses().size(); i++) {
                    resetBoard.setInt(1, GameDefaults.DEFAULT_HORSE_POSITION);

                    resetBoard.setInt(2, CurrentGame.getInstance().getCurrentGameId());

                    resetBoard.addBatch();
                }
                resetBoard.executeBatch();
            }

            connection.commit();
        } catch (SQLException e) {
            try {
                if (!connection.getAutoCommit()) {
                    connection.rollback();
                }
            } catch (SQLException rollbackException) {
                handleSQLException(rollbackException);
            }
            handleSQLException(e);
        } finally {
            if (connection != null) {
                dbInstance.closeConnection();
            }
        }
    }

    public void resetDrawnDeck() {
        Connection connection = null;
        try {
            connection = dbInstance.openConnection();
            connection.setAutoCommit(false);

            try (PreparedStatement deleteDeck = connection.prepareStatement(
                    "DELETE FROM drawncards WHERE game_id = ?")) {

                deleteDeck.setInt(1, CurrentGame.getInstance().getCurrentGameId());

                deleteDeck.executeUpdate();
            }

            connection.commit();
        } catch (SQLException e) {
            try {
                if (!connection.getAutoCommit()) {
                    connection.rollback();
                }
            } catch (SQLException rollbackException) {
                handleSQLException(rollbackException);
            }
            handleSQLException(e);
        } finally {
            if (connection != null) {
                dbInstance.closeConnection();
            }
        }
    }

    public void updateGameInactiveState(int pot) {
        Connection connection = null;
        try {
            connection = dbInstance.openConnection();
            connection.setAutoCommit(false);

            try (PreparedStatement updateGameState = connection.prepareStatement(
                    "UPDATE game SET is_race_active = false, current_turn = ?, pot = ? WHERE game_id = ?")) {

                updateGameState.setInt(1, GameDefaults.DEFAULT_CURRENT_TURN);
                updateGameState.setInt(2, pot);
                updateGameState.setInt(3, CurrentGame.getInstance().getCurrentGameId());

                updateGameState.executeUpdate();
            }

            connection.commit();
        } catch (SQLException e) {
            try {
                if (!connection.getAutoCommit()) {
                    connection.rollback();
                }
            } catch (SQLException rollbackException) {
                handleSQLException(rollbackException);
            }
            handleSQLException(e);
        } finally {
            if (connection != null) {
                dbInstance.closeConnection();
            }
        }
    }

    public void deleteEndedGame() {
        Connection connection = null;
        try {
            connection = dbInstance.openConnection();
            connection.setAutoCommit(false);

            try (PreparedStatement deleteGame = connection.prepareStatement(
                    "DELETE FROM game WHERE game_id = ?")) {

                deleteGame.setInt(1, CurrentGame.getInstance().getCurrentGameId());

                deleteGame.executeUpdate();
            }

            connection.commit();
        } catch (SQLException e) {
            try {
                if (!connection.getAutoCommit()) {
                    connection.rollback();
                }
            } catch (SQLException rollbackException) {
                handleSQLException(rollbackException);
            }
            handleSQLException(e);
        } finally {
            dbInstance.closeConnection();
        }
    }

    private void handleSQLException(SQLException e) {
        System.out.println("Database error: " + e.getMessage());
        e.printStackTrace();
    }


    public void saveLastDrawnCard(int gameId, Card lastDrawnCard) {
        Connection connection = null;
        try {
            connection = dbInstance.openConnection();
            connection.setAutoCommit(false);

            try (PreparedStatement updateLastDrawnCard = connection.prepareStatement(
                    "UPDATE game SET last_drawn_card = ? WHERE game_id = ?")) {

                updateLastDrawnCard.setString(1, lastDrawnCard.getCardCode());
                updateLastDrawnCard.setInt(2, CurrentGame.getInstance().getCurrentGameId());

                updateLastDrawnCard.executeUpdate();
            }

            connection.commit();
        } catch (SQLException e) {
            try {
                if (!connection.getAutoCommit()) {
                    connection.rollback();
                }
            } catch (SQLException rollbackException) {
                handleSQLException(rollbackException);
            }
            handleSQLException(e);
        } finally {
            if (connection != null) {
                dbInstance.closeConnection();
            }
        }
    }
}
