package org.horseracegame.database;

import org.horseracegame.model.PlayerManager;
import org.horseracegame.model.deck.Card;
import org.horseracegame.model.player.Bet;
import org.horseracegame.model.player.Bot;
import org.horseracegame.model.player.Human;
import org.horseracegame.model.player.Player;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class DBLoadData {

    private final DBConnection dbConnection = DBConnection.getInstance();


    public PlayerManager loadPlayers(int gameId) throws SQLException {
        PlayerManager playerManager = new PlayerManager();
        Connection connection = dbConnection.openConnection();

        String query = "SELECT player_position, player_name, bankroll, is_human, active, amount_bet, card_code_bet " +
                "FROM player WHERE game_id = ?";

        try (PreparedStatement ps = connection.prepareStatement(query)) {
            ps.setInt(1, gameId);
            ResultSet result = ps.executeQuery();

            while (result.next()) {
                String playerName = result.getString("player_name");
                int position = result.getInt("player_position");
                int bankroll = result.getInt("bankroll");
                boolean isHuman = result.getBoolean("is_human");
                boolean active = result.getBoolean("active");
                int amountBet = result.getInt("amount_bet");
                String cardCodeBet = result.getString("card_code_bet");

                Player player = isHuman
                        ? new Human(playerName, bankroll)
                        : new Bot(playerName, bankroll);

                if (amountBet > 0 && cardCodeBet != null) {
                    Card betCard = Card.fromCardCode(cardCodeBet);
                    player.setBet(new Bet(amountBet, betCard), amountBet);
                }
                playerManager.addPlayer(player);
            }
        }
        return playerManager;
    }


    public int loadPot(int gameId) throws SQLException {
        Connection connection = dbConnection.openConnection();

        String query = "SELECT pot FROM game WHERE game_id = ?";
        try (PreparedStatement ps = connection.prepareStatement(query)) {
            ps.setInt(1, gameId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return rs.getInt("pot");
            }
        }
        throw new SQLException("No se pudo recuperar el pot de la partida.");
    }


    public List<int[]> loadGameBoard(int gameId) throws SQLException {
        Connection connection = dbConnection.openConnection();
        List<int[]> boardState = new ArrayList<>();

        String query = "SELECT horse_index, position FROM gameboard WHERE game_id = ?";
        try (PreparedStatement ps = connection.prepareStatement(query)) {
            ps.setInt(1, gameId);
            ResultSet result = ps.executeQuery();

            while (result.next()) {
                int horseIndex = result.getInt("horse_index");
                int position = result.getInt("position");
                boardState.add(new int[]{horseIndex, position});
            }
        }
        return boardState;
    }



    public List<String> getAvailableGames() {
        Connection connection = dbConnection.openConnection();
        List<String> games = new ArrayList<>();

        String query = "SELECT game_id FROM Game";
        try (PreparedStatement ps = connection.prepareStatement(query)) {
            ResultSet result = ps.executeQuery();

            while (result.next()) {
                int gameId = result.getInt("game_id");
                games.add("Game " + gameId);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return games;
    }
}
