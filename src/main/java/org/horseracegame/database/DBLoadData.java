package org.horseracegame.database;

import org.horseracegame.model.GameHorsesRace;
import org.horseracegame.model.PlayerManager;
import org.horseracegame.model.deck.Card;
import org.horseracegame.model.deck.CardFace;
import org.horseracegame.model.deck.CardSuit;
import org.horseracegame.model.deck.FacedCard;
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
                    Card betCard = Card.fromSuitOnly(cardCodeBet);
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

    public GameHorsesRace loadGameState(int gameId) {
        Connection connection = dbConnection.openConnection();
        GameHorsesRace gameHorsesRace = new GameHorsesRace();

        String query = "SELECT current_turn, is_race_active FROM game WHERE game_id = ?";
        try (PreparedStatement ps = connection.prepareStatement(query)) {
            ps.setInt(1, gameId);
            ResultSet result = ps.executeQuery();

            if (result.next()) {
                gameHorsesRace.setCurrentTurn(result.getInt("current_turn"));
                gameHorsesRace.setActive(result.getBoolean("is_race_active"));
            } else {
                throw new SQLException("No se encontró el estado del juego para el game_id: " + gameId);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return gameHorsesRace;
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


    public ArrayList<Card> loadHorses() {
        ArrayList<Card> horses = new ArrayList<>();
        horses.add(new FacedCard(CardFace.KNIGHT, CardSuit.SWORDS));
        horses.add(new FacedCard(CardFace.KNIGHT, CardSuit.CUPS));
        horses.add(new FacedCard(CardFace.KNIGHT, CardSuit.CLUBS));
        horses.add(new FacedCard(CardFace.KNIGHT, CardSuit.GOLD));
        return horses;
    }

    public int loadCurrentTurn(int gameId) throws SQLException {
        String query = "SELECT current_turn FROM game WHERE game_id = ?";
        try (PreparedStatement ps = dbConnection.openConnection().prepareStatement(query)) {
            ps.setInt(1, gameId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt("current_turn"); // Devuelve el turno actual
            }
        }
        throw new SQLException("No se encontró el turno actual para game_id: " + gameId);
    }

    public ArrayList<Card> loadDrawnCards(int gameId) throws SQLException {
        Connection connection = dbConnection.openConnection();
        ArrayList<Card> drawnCards = new ArrayList<>();

        String query = "SELECT card_code FROM drawncards WHERE game_id = ?";
        try (PreparedStatement ps = connection.prepareStatement(query)) {
            ps.setInt(1, gameId);
            ResultSet result = ps.executeQuery();

            while (result.next()) {
                String cardCode = result.getString("card_code");
                drawnCards.add(Card.fromCardCode(cardCode));
            }
        }

        return drawnCards;
    }


    public Card loadLastDrawnCard(int gameId) throws SQLException {
        String query = "SELECT last_drawn_card FROM game WHERE game_id = ?";
        try (PreparedStatement ps = dbConnection.openConnection().prepareStatement(query)) {
            ps.setInt(1, gameId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                String cardCode = rs.getString("last_drawn_card");
                if (cardCode != null && !cardCode.isEmpty()) {
                    return Card.fromCardCode(cardCode);
                }
            }
        }
        throw new SQLException("No se encontró la última carta sacada para game_id: " + gameId);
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
