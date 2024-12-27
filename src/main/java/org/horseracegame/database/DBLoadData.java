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

public class DBLoadData {

    private final DBConnection dbConnection = DBConnection.getInstance();



    public PlayerManager loadPlayers(int gameId) throws SQLException {
        PlayerManager playerManager = new PlayerManager();
        Connection connection = dbConnection.openConnection();

        String query = "SELECT player_position, player_name, bankroll, is_human, active, amount_bet, card_code_bet " +
                        "FROM player WHERE game_id = ?";

        try(PreparedStatement ps = connection.prepareStatement(query)){
            ps.setInt(1, gameId);
            ResultSet result = ps.executeQuery();

            while(result.next()){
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
}
