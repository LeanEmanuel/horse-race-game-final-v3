package org.horseracegame.database;


import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * This class manages a database connection using the Singleton pattern.
 * It ensures that only one connection is open at a time and reuses the
 * connection when needed.
 */
public class DBConnection {

    private Connection connection;
    private static DBConnection instance;

    /**
     * Private constructor to prevent external instantiation.
     * The connection will be created only when needed.
     */
    private DBConnection() {
    }

    /**
     * Opens a new connection to the database if one is not already open.
     * If the connection is already open, it will return the existing connection.
     */
    public void openConnection() {
        if (connection == null) {
            try {
                connection = DriverManager.getConnection(DBInfo.URL_WITHOUT_DB, DBInfo.USER, DBInfo.PASSWORD);

                createDatabaseIfNotExists();
            } catch (SQLException e) {
                System.out.println("Error opening connection: " + e.getMessage());
            }
        }
    }

    /**
     * Returns the singleton instance of the DBConnection class.
     * If the instance does not exist, it creates a new one.
     *
     * @return the singleton instance of DBConnection.
     */
    public static DBConnection getInstance() {
        if (instance == null) {
            instance = new DBConnection();
        }
        return instance;
    }

    /**
     * Closes the current database connection if it is open.
     * After closing the connection, the connection object is set to null.
     */
    public void closeConnection() {
        if (connection != null) {
            try {
                connection.close();
                connection = null;
            } catch (SQLException e) {
                System.out.println("Error closing connection: " + e.getMessage());
            }
        }
    }

    private void createDatabaseIfNotExists() {
        try (Statement statement = connection.createStatement()) {
            // Crear la base de datos si no existe
            String createDatabaseQuery = "CREATE DATABASE IF NOT EXISTS " + DBInfo.dbName + ";";
            statement.executeUpdate(createDatabaseQuery);

            // Usar la base de datos
            statement.executeUpdate("USE " + DBInfo.dbName + ";");

            // Crear la tabla Game
            String createGameTable = """
                CREATE TABLE IF NOT EXISTS Game (
                   game_id INT AUTO_INCREMENT PRIMARY KEY,
                   current_turn INT NOT NULL,
                   is_race_active BOOLEAN NOT NULL,
                   pot INT NOT NULL
                );
            """;
            statement.executeUpdate(createGameTable);

            // Crear la tabla GameBoard
            String createGameBoardTable = """
                CREATE TABLE IF NOT EXISTS GameBoard (
                   game_id INT,
                   horse_index INT NOT NULL,
                   position INT NOT NULL,
                   PRIMARY KEY (game_id, horse_index),
                   FOREIGN KEY (game_id) REFERENCES Game(game_id) ON DELETE CASCADE ON UPDATE CASCADE
                );
            """;
            statement.executeUpdate(createGameBoardTable);

            // Crear la tabla DrawnCards
            String createDrawnCardsTable = """
                CREATE TABLE IF NOT EXISTS DrawnCards (
                    game_id INT,
                    card_code VARCHAR(20) NOT NULL,
                    PRIMARY KEY (game_id, card_code),
                    FOREIGN KEY (game_id) REFERENCES Game(game_id) ON DELETE CASCADE ON UPDATE CASCADE
                );
            """;
            statement.executeUpdate(createDrawnCardsTable);

            // Crear la tabla Player
            String createPlayerTable = """
                CREATE TABLE IF NOT EXISTS Player (
                    player_position INT NOT NULL,
                    game_id INT,
                    player_name VARCHAR(15) NOT NULL,
                    is_human BOOLEAN NOT NULL,
                    bankroll INT NOT NULL,
                    card_code_bet VARCHAR(20),
                    amount_bet INT,
                    PRIMARY KEY (player_position, game_id),
                    FOREIGN KEY (game_id) REFERENCES Game(game_id) ON DELETE CASCADE ON UPDATE CASCADE
                );
            """;
            statement.executeUpdate(createPlayerTable);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
