package org.horseracegame.database;


import org.horseracegame.controllers.BettingController;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.sql.*;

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
    public Connection openConnection() {
        if (connection == null) {
            try {
                System.out.println("Connection has been opened.");
                // Tries to connect the database
                connection = DriverManager.getConnection(DBInfo.URL, DBInfo.USER, DBInfo.PASSWORD);

            } catch (SQLException e) {
                // Corroborates that database doesn't exists checking the error
                if (e.getMessage().contains("Unknown database")) {
                    System.out.println("Database doesnt exists on this device.");
                    // Creates the database
                    createDatabase();
                } else {
                    System.out.println("Error opening connection: " + e.getMessage());
                }
            }
        }
        return connection;
    }

    /**
     * Attempts to create the database if it doesn't exist by executing an SQL file.
     * Establishes a connection to a general URL, executes the SQL script,
     * and connects to the newly created database.
     */
    private void createDatabase() {
        // Creates a temporal connection with a general URL
        try (Connection tempConnection = DriverManager.getConnection(DBInfo.URL_WITHOUT_DATABASE, DBInfo.USER, DBInfo.PASSWORD);
            Statement statement = tempConnection.createStatement()) {

            // Reads the file to set the query to create the database
            executeSqlFile(tempConnection);

            // Connects to the specific database URL
            connection = DriverManager.getConnection(DBInfo.URL, DBInfo.USER, DBInfo.PASSWORD);

            System.out.println("Database has been created.");
        } catch (SQLException e) {
            System.out.println("Error creating database: " + e.getMessage());
        }
    }

    /**
     * Executes an SQL script from a file to initialize the database structure.
     * Reads the file line by line and executes SQL statements ending with a semicolon.
     *
     * @param connection The connection used to execute the SQL script.
     */
    private void executeSqlFile(Connection connection) {
        // SQL file route
        String sqlFilePath = "src/main/resources/sql/the_java_scrolls_horse_race_game.sql";

        // Reads the SQL file block by block (CREATE DATABASE; / USE DATABASE; / CREATE TABLES;)
        try (BufferedReader br = new BufferedReader(new FileReader(sqlFilePath));
            Statement statement = connection.createStatement()) {

            // Prepares the string builder
            StringBuilder sqlBuilder = new StringBuilder();
            String line;

            System.out.println("Reading SQL file..");

            // While SQL files contains lines..
            while ((line = br.readLine()) != null) {
                sqlBuilder.append(line); // Add line to the string builder
                // If the line ends with ";"..
                if (line.trim().endsWith(";")) {
                    // Executes the whole string builder (block of SQL code)
                    statement.execute(sqlBuilder.toString());
                    sqlBuilder.setLength(0);
                }
            }
            System.out.println("Database structure has been set.");
        } catch (IOException | SQLException e) {
            System.out.println("Error reading the SQL file: " + e.getMessage());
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
                System.out.println("Connection has been closed.");
            } catch (SQLException e) {
                System.out.println("Error closing connection: " + e.getMessage());
            }
        }
    }
}
