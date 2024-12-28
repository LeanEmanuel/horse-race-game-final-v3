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


    /**
     * Loads the players for a specific game from the database.
     * <p>
     * This method retrieves all players associated with the specified game ID,
     * including their position, name, bankroll, status (human or bot), activity status,
     * and betting details. It initializes each player with the retrieved data and
     * adds them to a {@code PlayerManager}.
     * </p>
     *
     * @param gameId The ID of the game whose players need to be loaded.
     * @return A {@code PlayerManager} containing all the players for the specified game.
     * @throws SQLException If an error occurs while querying the database.
     */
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

                // Set the player's activity status
                player.setActive(active);

                // Set the player's bet if applicable
                if (amountBet > 0 && cardCodeBet != null) {
                    Card betCard = Card.fromSuitOnly(cardCodeBet);
                    player.setBet(new Bet(amountBet, betCard));
                }

                // Añadir jugador en la posición específica de la lista
                while (playerManager.getPlayers().size() <= position) {
                    playerManager.getPlayers().add(null);
                }
                playerManager.getPlayers().set(position, player);
            }
        }
        return playerManager;
    }


    /**
     * Loads the pot value for a specific game from the database.
     * <p>
     * This method retrieves the pot amount associated with the specified game ID
     * from the database. If the pot cannot be retrieved, a {@code SQLException} is thrown.
     * </p>
     *
     * @param gameId The ID of the game whose pot value needs to be loaded.
     * @return The pot value for the specified game.
     * @throws SQLException If the pot cannot be retrieved or the game ID does not exist.
     */
    public int loadPot(int gameId) throws SQLException {
        Connection connection = dbConnection.openConnection();

        String query = "SELECT pot FROM game WHERE game_id = ?";
        try (PreparedStatement ps = connection.prepareStatement(query)) {
            ps.setInt(1, gameId);
            ResultSet result = ps.executeQuery();

            if (result.next()) {
                return result.getInt("pot");
            }
        }
        throw new SQLException("Failed to retrieve the pot for the game.");
    }


    /**
     * Loads the state of a specific game from the database.
     * <p>
     * This method retrieves the current turn and active state of the game
     * associated with the specified game ID. It initializes and returns a
     * {@code GameHorsesRace} instance with the retrieved data. If the game
     * state cannot be found, a {@code SQLException} is thrown.
     * </p>
     *
     * @param gameId The ID of the game whose state needs to be loaded.
     * @return A {@code GameHorsesRace} instance representing the game's state.
     * @throws RuntimeException If a database error occurs or the game state cannot be found.
     */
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


    /**
     * Loads the state of the game board for a specific game from the database.
     * <p>
     * This method retrieves the positions of all horses on the board associated
     * with the specified game ID. It returns a list of integer arrays, where each
     * array contains the horse's index and its current position.
     * </p>
     *
     * @param gameId The ID of the game whose board state needs to be loaded.
     * @return A list of integer arrays, where each array contains the horse index
     * and its position on the board.
     * @throws SQLException If an error occurs while querying the database.
     */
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


    /**
     * Loads the predefined list of horse cards for the game.
     * <p>
     * This method creates and returns an {@code ArrayList} containing four {@code FacedCard}
     * instances, each representing a knight card with a specific suit:
     * SWORDS, CUPS, CLUBS, and GOLD.
     * </p>
     *
     * @return An {@code ArrayList} of {@code Card} objects representing the horses.
     */
    public ArrayList<Card> loadHorses() {
        ArrayList<Card> horses = new ArrayList<>();
        horses.add(new FacedCard(CardFace.KNIGHT, CardSuit.SWORDS));
        horses.add(new FacedCard(CardFace.KNIGHT, CardSuit.CUPS));
        horses.add(new FacedCard(CardFace.KNIGHT, CardSuit.CLUBS));
        horses.add(new FacedCard(CardFace.KNIGHT, CardSuit.GOLD));
        return horses;
    }


    /**
     * Loads the current turn of a specific game from the database.
     * <p>
     * This method retrieves the current turn value associated with the specified
     * game ID. If the game ID is not found in the database, a {@code SQLException} is thrown.
     * </p>
     *
     * @param gameId The ID of the game whose current turn needs to be loaded.
     * @return The current turn of the specified game.
     * @throws SQLException If the current turn cannot be retrieved or the game ID does not exist.
     */
    public int loadCurrentTurn(int gameId) throws SQLException {
        String query = "SELECT current_turn FROM game WHERE game_id = ?";
        try (PreparedStatement ps = dbConnection.openConnection().prepareStatement(query)) {
            ps.setInt(1, gameId);
            ResultSet result = ps.executeQuery();
            if (result.next()) {
                return result.getInt("current_turn");
            }
        }
        throw new SQLException("No se encontró el turno actual para game_id: " + gameId);
    }


    /**
     * Loads the list of drawn cards for a specific game from the database.
     * <p>
     * This method retrieves all the cards that have already been drawn in the game
     * associated with the specified game ID. Each card is reconstructed using its
     * card code from the database.
     * </p>
     *
     * @param gameId The ID of the game whose drawn cards need to be loaded.
     * @return An {@code ArrayList} of {@code Card} objects representing the drawn cards.
     * @throws SQLException If an error occurs while querying the database.
     */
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


    /**
     * Loads the last drawn card for a specific game from the database.
     * <p>
     * This method retrieves the card code of the last drawn card for the game
     * associated with the specified game ID. If the card code is found, it is
     * used to reconstruct the {@code Card} object. If no card is found or the
     * card code is invalid, a {@code SQLException} is thrown.
     * </p>
     *
     * @param gameId The ID of the game whose last drawn card needs to be loaded.
     * @return A {@code Card} object representing the last drawn card.
     * @throws SQLException If the last drawn card cannot be retrieved or the game ID does not exist.
     */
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
        throw new SQLException("Last drawn card not found for game_id: " + gameId);
    }


    /**
     * Retrieves the list of available games from the database.
     * <p>
     * This method queries the database for all available game IDs and constructs
     * a list of game identifiers in the format {@code "Game <gameId>"}. If an error
     * occurs during the query, a {@code RuntimeException} is thrown.
     * </p>
     *
     * @return A {@code List} of {@code String} objects, each representing an available game.
     * @throws RuntimeException If a database error occurs while retrieving the game IDs.
     */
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
