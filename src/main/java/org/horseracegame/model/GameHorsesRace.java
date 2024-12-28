package org.horseracegame.model;


import org.horseracegame.database.DBSaveData;
import org.horseracegame.exceptions.GameExceptions;
import org.horseracegame.model.deck.Card;
import org.horseracegame.model.deck.CardSuit;
import org.horseracegame.model.deck.CardsDeck;
import org.horseracegame.model.deck.FacedCard;
import org.horseracegame.model.sessionmanager.CurrentGame;
import org.horseracegame.utils.JsonUtils;
import org.horseracegame.utils.ConsoleView;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;

import static org.horseracegame.model.deck.CardFace.KING;
import static org.horseracegame.model.deck.CardFace.KNIGHT;


/**
 * /**
 * * This class manages the horses race game.
 * * It controls the board, the cards, and the current turn of the game.
 * * It also handles the card deck and the knights' cards.
 */

public class GameHorsesRace {
    private Board board;
    private Card lastDrawnCard;
    private CardsDeck cardsDeck;
    private int currentTurn;
    private Boolean isActive;
    private ArrayList<Card> cardsKnight;
    final int RACE_LENGTH = 9;
    private ArrayList<Card> drawnCards = new ArrayList<>();
    ConsoleView consoleView;
    private DBSaveData dbSaveData = DBSaveData.getInstance();


    /**
     * Restores the game state from the provided data.
     * <p>
     * This method initializes the board, deck, and other components
     * of the game based on the state retrieved from the database.
     * It restores the positions of the horses, removes already drawn
     * cards from the deck, and sets up the board accordingly.
     * </p>
     *
     * @param boardState A list of arrays representing the horse positions on the board.
     *                   Each array contains the horse index and its position.
     * @param drawnCards A list of cards that have already been drawn in the game.
     * @param horses     A list of cards representing the horses participating in the game.
     */
    public void restoreState(List<int[]> boardState, ArrayList<Card> drawnCards, ArrayList<Card> horses) {

        //Crear el tablero con los caballos iniciales
        this.board = new Board(horses, RACE_LENGTH, false);

        //Inicializar el mazo y quitar las cartas extraídas
        this.cardsDeck = new CardsDeck();
        modifyDeck();

        for (Card card : drawnCards) {
            if (this.cardsDeck.contains(card)) {
                this.cardsDeck.removeCard(card);
                System.out.println("Removed card: " + card.getCardCode());
            } else {
                System.out.println("Card not found in deck: " + card.getCardCode());
            }
        }
        //Restaurar las cartas extraídas
        this.drawnCards = new ArrayList<>(drawnCards);

        //Colocar los caballos en las posiciones guardadas
        for (int[] state : boardState) {
            int horseIndex = state[0];
            int position = state[1];
            board.getBoard()[horseIndex][position] = horses.get(horseIndex);
        }
    }


    /**
     * Prepares the game to start a new round.
     * This method initializes the card deck, modifies the deck according to the rules,
     * sets up the board for the game, and starts the first turn at 1.
     */
    public void getReady() {
        board = new Board(cardsKnight, RACE_LENGTH, true);
        currentTurn = 0;
        isActive = true;
    }

    public Boolean getActive() {
        return isActive;
    }

    public void setActive(Boolean active) {
        isActive = active;
    }

    /**
     * This method initializes the card deck, modifies the deck according to the rules.
     */
    public void prepareInitialDeck() {
        cardsDeck = new CardsDeck();
        modifyDeck();
        //Reinicia el archivo json si se prepara un nuevo mazo
        drawnCards.clear();
        try {
            JsonUtils.saveCardsJson(drawnCards, "src/main/resources/json/drawnCards.json");
        } catch (IOException e) {
            consoleView.displayError(e.getMessage());
        }
    }


    /**
     * This method initializes the card deck, modifies the deck according to the rules.
     */
    public void prepareDeck() {
        cardsDeck = new CardsDeck();
        modifyDeck();
    }

    /**
     * This method draws a card from the deck, moves the horse corresponding to the suit of the drawn card,
     * and increments the turn counter.
     */
    public boolean takeTurn() throws GameExceptions.DeckEmptyException {

        try {
            lastDrawnCard = drawCard();

            //Guarda en la BBDD la ultima carta
            dbSaveData.saveLastDrawnCard(CurrentGame.getInstance().getCurrentGameId(), lastDrawnCard);


            //Guardar en JSON
            drawnCards.add(lastDrawnCard);

            try {
                JsonUtils.saveCardsJson(drawnCards, "src/main/resources/json/drawnCards.json");
            } catch (IOException e) {
                consoleView.displayError(e.getMessage());
            }
            boolean directionMove = moveHorse(lastDrawnCard);
            currentTurn++;
            return directionMove;
        } catch (GameExceptions.DeckEmptyException e) {
            // TODO Se eliminan las cartas de la bbdd para resetear y preparar la baraja
            dbSaveData.resetDrawnDeck();

            prepareDeck();
            currentTurn++;

            throw e;
        }

    }


    /**
     * Gets the state of the game and determines if there is a winner.
     * If there is a winner, it returns the winning card.
     *
     * @return The winning card if it exists, null if there is no winner.
     */
    public Card getWinner() {
        return board.checkWinner();
    }


    /**
     * Draws a card from the deck.
     * The drawn card is returned for use in the game.
     *
     * @return Card The card drawn from the deck.
     */
    private Card drawCard() throws GameExceptions.DeckEmptyException {
        return cardsDeck.getCardFromDeck();
    }


    /**
     * Moves the corresponding horse based on the drawn card.
     * This method determines which horse to move based on the suit of the drawn card.
     * Depending on whether the turn involves advancing or retreating, it calls the appropriate method.
     *
     * @param drawnCard The card that has been drawn.
     */
    private boolean moveHorse(Card drawnCard) {
        CardSuit suit = drawnCard.getSuit();
        int horseIndex = -1;
        switch (suit) {
            case SWORDS: {
                horseIndex = 0;
                break;
            }
            case CUPS: {
                horseIndex = 1;
                break;
            }
            case CLUBS: {
                horseIndex = 2;
                break;
            }
            case GOLD: {
                horseIndex = 3;
                break;
            }
        }
        if (isRetreating()) {
            board.retreatHorse(horseIndex);
            return false;
        }

        board.advanceHorse(horseIndex);
        return true;
    }


    /**
     * Modifies the deck according to the rules of the "GameHorsesRace".
     * <p>
     * This method performs the following actions:
     * Moves all knight cards (KNIGHT) to a separate list (cardsKnight) for use in the game.
     * Removes all king cards (KING) from the deck, as they are not required in this game.</p>
     * <p>
     * After extracting the knight cards, they are sorted in ascending order of suit priority
     * using the getSuitPriority(CardSuit) method.</p>
     * <p>
     * The modifications are applied directly to the cardsDeck and cardsKnight collections.</p>
     */
    private void modifyDeck() {
        cardsKnight = new ArrayList<>();

        Iterator<Card> iterator = cardsDeck.iterator();
        while (iterator.hasNext()) {
            Card card = iterator.next();

            if (card instanceof FacedCard && ((FacedCard) card).getFace() == KNIGHT) {
                cardsKnight.add(card);
                iterator.remove();
            } else if (card instanceof FacedCard && ((FacedCard) card).getFace() == KING) {
                iterator.remove();
            }
        }

        cardsKnight.sort((card1, card2) -> {
            CardSuit suit1 = card1.getSuit();
            CardSuit suit2 = card2.getSuit();

            return getSuitPriority(suit1) - getSuitPriority(suit2);
        });
    }

    /**
     * Retrieves the priority of a card suit in a predefined order.
     * <p>
     * This method assigns a priority value based on the card suit.
     * The values are defined as follows:
     * SWORDS -> 1
     * CUPS -> 2
     * CLUBS -> 3
     * GOLD -> 4
     *
     * @param suit the card suit ({@link CardSuit}) for which the priority is to be determined.
     * @return an integer representing the priority of the suit, where 1 is the highest priority and 4 is the lowest.
     * </p>
     */
    private int getSuitPriority(CardSuit suit) {
        return switch (suit) {
            case SWORDS -> 1;
            case CUPS -> 2;
            case CLUBS -> 3;
            case GOLD -> 4;
        };
    }


    /**
     * Determines if it is the turn in which retreating should occur.
     *
     * @return boolean True if it is the fifth turn, false otherwise.
     */
    private boolean isRetreating() {
        return (currentTurn != 0 && currentTurn % 5 == 0);
    }


    /**
     * Gets a copy of the list of knight cards.
     *
     * @return A list of knight cards.
     */
    public ArrayList<Card> getHorses() {
        return new ArrayList<>(cardsKnight);
    }


    /**
     * Get the game board.
     *
     * @return The current board.
     */
    public Board getBoard() {
        return board;
    }

    /**
     * Get the current turn number og the game.
     * <p>
     * This method returns the current turn count, allowing other components
     * to track the progression of turns within the game.
     *
     * @return A int current turn number.
     */
    public int getCurrentTurn() {
        return currentTurn;
    }

    public void setCurrentTurn(int currentTurn) {
        this.currentTurn = currentTurn;
    }


    /**
     * Gets the card that has been draw in the current turn.
     *
     * @return The drawn card.
     */
    public Card getLastDrawnCard() {
        return lastDrawnCard;
    }

    public void setLastDrawnCard(Card lastDrawnCard) {
        this.lastDrawnCard = lastDrawnCard;
    }

    public CardsDeck getCardsDeck() {
        return cardsDeck;
    }
}





