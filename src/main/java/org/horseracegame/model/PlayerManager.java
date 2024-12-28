package org.horseracegame.model;


import org.horseracegame.database.DBSaveData;
import org.horseracegame.model.deck.Card;
import org.horseracegame.model.player.Bet;
import org.horseracegame.model.player.Bot;
import org.horseracegame.model.player.Human;
import org.horseracegame.model.player.Player;
import org.horseracegame.utils.StringManagement;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;

/**
 * Manages the players involved in the game, including Humans and Bots, their bankrolls, bets,
 * and other game rules. The class includes methods to configure players, track bets,
 * and determine winners.
 * <p>
 * Contains constants for game configuration, such as initial bankrolls, minimum/maximum
 * bets, and player limits.
 * </p>
 */
public class PlayerManager {
    private final int INITIAL_BANKROLL = 30; // The initial bankroll when creating a player
    private final int MIN_BET = 5; // Minimum bet a player can place
    private final int MAX_BET = 20; // Maximum bet a player can place
    private final int MIN_HUMANS = 1;
    private final int MIN_BOTS = 0;
    private final int MIN_PLAYERS = 2;
    private final int MAX_PLAYERS = 6;
    private ArrayList<Player> players = new ArrayList<>(); // The active players for the game
    private int pot = 0; // The sum of all the players' bets in a given moment
    private HashMap<String, Integer> playerEarnings;
    private DBSaveData dbSaveData = DBSaveData.getInstance();

    /**
     * Gets the number of active players in the players list.
     *
     * @return int the total number of players in the list
     */
    public int getNumPlayers() {
        return players.size();
    }

    /**
     * Checks if the player at the specified index is a human player.
     *
     * @param i the index of the player in the players list
     * @return boolean true if the player at the given index is a Human, false otherwise
     */
    public boolean indexPlayerIsHuman(int i) {
        return players.get(i) instanceof Human;
    }

    /**
     * Retrieves the bankroll of the player at the specified index.
     *
     * @param i the index of the player in the players list
     * @return int the bankroll amount of the player at the given index
     */
    public int getIndexPlayerBankroll(int i) {
        return players.get(i).getBankroll();
    }

    /**
     * Get access to 'MIN_BET'.
     *
     * @return int minimum bet in the game
     */
    public int getMIN_BET() {
        return MIN_BET;
    }

    /**
     * Get access to 'MAX_BET'.
     *
     * @return int maximum bet in the game
     */
    public int getMAX_BET() {
        return MAX_BET;
    }

    /**
     * Get access to 'MIN_HUMANS'.
     *
     * @return int minimum of humans to set players
     */
    public int getMIN_HUMANS() {
        return MIN_HUMANS;
    }

    /**
     * Get access to 'MIN_BOTS'.
     *
     * @return int minimum of bots to set players
     */
    public int getMIN_BOTS() {
        return MIN_BOTS;
    }

    /**
     * Get access to 'MIN_PLAYERS'.
     *
     * @return int minimum players the game needs
     */
    public int getMIN_PLAYERS() {
        return MIN_PLAYERS;
    }

    /**
     * Get access to 'MAX_PLAYERS'.
     *
     * @return int maximum players the game can handle
     */
    public int getMAX_PLAYERS() {
        return MAX_PLAYERS;
    }

    /**
     * Get access to 'pot'.
     *
     * @return int total of the game pot
     */
    public int getPot() {
        return pot;
    }


    /**
     * Sets the pot value for the game.
     * This method updates the total pot with the specified amount.
     *
     * @param pot The new pot value to be set.
     */
    public void setPot(int pot) {
        this.pot = pot;
    }


    /**
     * Creates a new arraylist of players.
     *
     * @return arraylist List of players created
     */
    public ArrayList<Player> getPlayers() {
        return new ArrayList<>(players);
    }


    /**
     * Retrieves the player at the specified index.
     *
     * @param i the index of the player in the players list
     * @return Player the player linked to the specified index
     */
    public Player getIndexPlayer(int i) {
        return players.get(i);
    }

    /**
     * Sets up the players for the game by creating human and bot players
     *
     * @param humanNames   A String array with the names of the human players
     * @param numberOfBots The amount of bots to be created
     */
    public void setupPlayers(String[] humanNames, int numberOfBots) {
        int numberOfHumans = humanNames.length;
        int totalPlayers = numberOfHumans + numberOfBots;
        int bots = 1;

        // Basic check of the amount of players
        if (numberOfHumans < 1 || totalPlayers > MAX_PLAYERS) {
            /*
            // Throw an exception once we studied exceptions
            throw new IllegalArgumentException("Invalid number of players: must have at least 1 human and not exceed max players.");
             */
            return; // Exit if the amount of players/humans is invalid
        }

        // Create players
        for (int i = 0; i < totalPlayers; i++) {
            if (i < numberOfHumans) { // if there are still Human Players to create:
                String humanName = humanNames[i];
                players.add(new Human(StringManagement.capitalizeFirstLetter(humanName), INITIAL_BANKROLL));
            } else { // Otherwise create a Bot
                players.add(new Bot("Bot " + bots, INITIAL_BANKROLL));
                bots++;
            }
        }
    }


    /**
     * Adds a player to the game.
     * <p>
     * This method adds a new player to the game if the maximum player limit
     * has not been reached. Throws an exception if the limit is exceeded.
     * </p>
     *
     * @param player The player to be added.
     * @throws IllegalStateException if the maximum player limit is reached.
     */
    public void addPlayer(Player player) {
        if (players.size() < MAX_PLAYERS) {
            players.add(player);
        } else {
            throw new IllegalStateException("Cannot add more players. Maximum player limit reached.");
        }
    }


    /**
     * Checks if the game is over based on the number and type of players remaining.
     *
     * @return true if the game is over, false otherwise.
     */
    public boolean isGameOver() {
        int humans = 0;
        int totalPlayers = players.size();

        for (Player player : players) {
            if (player instanceof Human) humans++;
            if (humans > 1) return false; // More than one human, game continues
        }

        // If total players is 1, or no humans remain, the game is over
        return totalPlayers <= 1 || humans == 0;
    }

    /**
     * If there ir any winner, it redistribute the earnings depending on each player's bet. It also updates the pot.
     *
     * @param winner The winner card of the game.
     * @return HashMap Empty if the pot has been distributed or the current HashMap with the playerNames and his earnings.
     */
    public HashMap<String, Integer> distributeBetsAfterRace(Card winner) {
        int totalWinningBetsAmount = getWinningBetsAmount(winner); // Calculates the total bets amount
        HashMap<String, Integer> playerEarnings = new HashMap<>(); // Creates a Hash to stores the userName and the earnings
        int totalEarnings = 0;

        if (totalWinningBetsAmount == 0) return playerEarnings;

        // Calculates each earning depending on each bet
        for (Player player : players) {
            Card playerCard = player.getBet().getHorseBet();
            if (winner.getSuit().equals(playerCard.getSuit())) {
                int playerBet = player.getBet().getBetAmount();
                int winnings = (playerBet * pot) / totalWinningBetsAmount;
                player.addToBankroll(winnings);
                totalEarnings += winnings; // Accumulates the winnings

                playerEarnings.put(player.getUserName(), winnings); // Stores the amount winnings for each player by its userName
            }
        }
        pot -= totalEarnings; // Adjust the pot
        if (pot < 0) pot = 0; // Taking care of possible errors/truncated values

        return playerEarnings;
    }

    /**
     * @param winner Winner card of the game.
     * @return int The amount of bets (each 'Player') which has won the game.
     */
    public int getWinningBetsAmount(Card winner) {
        int totalBetsAmount = 0;

        // Calculates how many bets won
        for (Player player : players) {
            Card playerCard = player.getBet().getHorseBet();
            if (winner.getSuit().equals(playerCard.getSuit())) {
                totalBetsAmount += player.getBet().getBetAmount();
            }
        }
        return totalBetsAmount;
    }

    /**
     * Removes players whose bankroll is below the minimum bet (MIN_BET).
     * This method uses an Iterator to efficiently remove elements while iterating.
     *
     * @return List<String> A list of names of the players removed.
     */
    public ArrayList<String> removeLosers() {
        ArrayList<String> removedPlayersNames = new ArrayList<>();
        Iterator<Player> iterator = players.iterator();

        // Iterate through the players and remove those who are losers
        while (iterator.hasNext()) {
            Player player = iterator.next();
            if (player.getBankroll() < MIN_BET) {
                removedPlayersNames.add(player.getUserName());
                iterator.remove();
            }
        }

        return removedPlayersNames; // Return the list of removed player names
    }

    /**
     * It sets the bet for the 'Human' player.
     *
     * @param i         Index of the 'Human' player in the list.
     * @param betAmount Bet amount established by the 'Human' player.
     * @param betCard   Card indicated by the 'Human' player (bet).
     */
    public void indexHumanPlayerMakeBet(int i, int betAmount, Card betCard) {
        Player player = players.get(i);
        player.setBet(new Bet(betAmount, betCard), betAmount); // Sets the bet for the 'Human' player
        pot += betAmount; // Increase the pot value
    }

    /**
     * It randomly sets the bet for the 'Bot' players.
     *
     * @param i          Index of the 'Bot' player in the list.
     * @param betOptions List of cards option to bet for.
     */
    public void indexBotPlayerMakeBet(int i, ArrayList<Card> betOptions) {
        Player player = players.get(i);
        ((Bot) player).makeBet(betOptions, this.MAX_BET, this.MIN_BET); // Randomly calculates the bets and options
        int betAmount = player.getBet().getBetAmount();
        pot += betAmount; // Increase the pot value
    }

    /**
     * @return bool If the only last element is 'Human' or not.
     */
    public Human getHumanWinner() {
        if (players.isEmpty()) return null;
        Player player = players.getFirst();
        if (player instanceof Human) return (Human) player;
        return null;
    }

    @Override
    public String toString() {
        return "PlayerManager{" +
                "\nINITIAL_BANKROLL=" + INITIAL_BANKROLL +
                ",\n MIN_BET=" + MIN_BET +
                ",\n MAX_BET=" + MAX_BET +
                ",\n MIN_HUMANS=" + MIN_HUMANS +
                ",\n MIN_BOTS=" + MIN_BOTS +
                ",\n MIN_PLAYERS=" + MIN_PLAYERS +
                ",\n MAX_PLAYERS=" + MAX_PLAYERS +
                ",\n pot=" + pot +
                ",\n players=" + players +
                '}';
    }
}
