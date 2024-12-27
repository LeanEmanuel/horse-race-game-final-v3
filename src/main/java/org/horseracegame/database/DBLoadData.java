package org.horseracegame.database;

import org.horseracegame.model.PlayerManager;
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

        String query = "SELECT player_name, bankroll, is_human, amount_bet, card_code_bet " +
                        "FROM player WHERE game_id = ?";

        try(PreparedStatement ps = connection.prepareStatement(query)){
            ps.setInt(1, gameId);
            ResultSet result = ps.executeQuery();

            while(result.next()){
                String playerName = result.getString("player_name");
                int bankroll = result.getInt("bankroll");
                boolean isHuman = result.getBoolean("is_human");
                int amountBet = result.getInt("amount_bet");
                String cardCodeBet = result.getString("card_code_bet");

                Player player = isHuman
                        ? new Human(playerName, bankroll)
                        : new Bot(playerName, bankroll);

/*                if (amountBet > 0 && cardCodeBet != null) {
                    Card betCard = new Card(cardCodeBet); // Debes ajustar esta lógica según tu implementación de Card
                    player.setBet(new Bet(amountBet, betCard), amountBet);
                }*/
            }
        }

        return playerManager;
    }
}
