package org.horseracegame.model;


import org.horseracegame.model.deck.Card;
import org.horseracegame.model.deck.CardSuit;
import org.horseracegame.model.deck.CardsDeck;
import org.horseracegame.model.deck.FacedCard;

import java.util.ArrayList;
import java.util.Iterator;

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
    private ArrayList<Card> cardsKnight;
    final int RACE_LENGTH = 9;


    /**
     * Prepares the game to start a new round.
     * This method initializes the card deck, modifies the deck according to the rules,
     * sets up the board for the game, and starts the first turn at 1.
     */
    public void getReady() {
        board = new Board(cardsKnight, RACE_LENGTH);
        currentTurn = 1;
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
    public boolean takeTurn() {
        if (cardsDeck.isDeckEmpty()) {
            prepareDeck();
        }
        lastDrawnCard = drawCard();
        boolean directionMove = moveHorse(lastDrawnCard);
        currentTurn++;
        return directionMove;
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
    private Card drawCard() {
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
     * This method performs the following actions:
     * Moves all knight cards (KNIGHT) to a separate list for use in the game.
     * Removes all king cards (KING) from the deck, as they are not needed in this game.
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

    //Método para ordenar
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
        return (currentTurn % 5 == 0);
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


    /**
     * Gets the card that has been draw in the current turn.
     *
     * @return The drawn card.
     */
    public Card getLastDrawnCard() {
        return lastDrawnCard;
    }
}





