package org.horseracegame.model.deck;


import org.horseracegame.exceptions.GameExceptions;

import java.util.HashSet;
import java.util.Iterator;

/**
 * Represents a deck of cards for the game.
 * This class is responsible for creating a deck of cards,
 * managing the cards, and providing methods to draw and remove cards.
 */
public class CardsDeck {
    private HashSet<Card> cardsDeck = new HashSet<>(); // The Deck himself
    private int initialDeckSize;
    private int[] num = {1, 2, 3, 4, 5, 6, 7, 8, 9}; // The numbers who use to create Deck
    private CardSuit[] cardSuits = {CardSuit.GOLD, CardSuit.CLUBS, CardSuit.CUPS, CardSuit.SWORDS}; // The suits to create Deck
    private CardFace[] cardFaces = {CardFace.JACK, CardFace.KNIGHT, CardFace.KING}; // Figures/face to create Deck


    /**
     * Constructor to create the cards deck every time you want to play
     * Create Cards from two vectors (number and suit) and add them to the deck ArrayList
     */
    public CardsDeck() {
        //  Object to safe a Card temporarily to use after
        Card card;
        for (int i = 0; i < num.length; i++) {
            for (int j = 0; j < cardSuits.length; j++) {
                card = new NumeredCard(num[i], cardSuits[j]);
                cardsDeck.add(card);
            }
        }
        for (CardFace face : cardFaces) {
            for (int j = 0; j < cardSuits.length; j++) {
                card = new FacedCard(face, cardSuits[j]);
                cardsDeck.add(card);
            }
        }

        this.initialDeckSize = cardsDeck.size();
    }


    /**
     * Provides an iterator for the deck of cards.
     * <p>
     * This method returns an {@link Iterator} to traverse the collection of cards
     * in the deck (cardsDeck). The iteration order corresponds to the current
     * arrangement of the cards in the deck.
     *
     * @return an {@link Iterator} to iterate over the cards in the deck.
     */
    public Iterator<Card> iterator() {
        return cardsDeck.iterator();
    }


    /**
     * Returns the size of the card deck.
     *
     * @return The size of the cards deck.
     */
    public int getDeckSize() {
        return cardsDeck.size();
    }


    /**
     * Checks if the deck is empty by comparing the number of drawn cards
     * with the total number of cards in the deck.
     *
     * @return true if all cards have been drawn and the deck is empty;
     * false otherwise.
     */
    public boolean isDeckEmpty() {
        return cardsDeck.isEmpty();
    }


    /**
     * Removes the specified card from the deck.
     *
     * @param card The card to be removed.
     */
    public void removeCard(Card card) {
        cardsDeck.remove(card);
    }


    /**
     * Returns a random card from the card deck and removes it.
     * <p>
     * This method selects a card randomly from the deck, removes it, and returns it.
     * If the deck is empty, it throws a {@link GameExceptions.DeckEmptyException}.
     *
     * @return A randomly selected card from the deck.
     * @throws GameExceptions.DeckEmptyException if the deck is empty and no card can be drawn.
     */
    public Card getCardFromDeck() throws GameExceptions.DeckEmptyException {

        //Excepción personalizada
        if (cardsDeck.isEmpty()) {
            throw new GameExceptions.DeckEmptyException("The card deck is empty!");
        }
        // Selecciona una carta aleatoria y la elimina del mazo
        Card drawnCard = cardsDeck.stream()
                .skip((int) (Math.random() * cardsDeck.size()))
                .findFirst()
                .orElse(null);
        cardsDeck.remove(drawnCard);
        return drawnCard;
    }

    //Méto-do que devuelve true si esta la carta en el Set
    public boolean contains(Card card) {
        return cardsDeck.contains(card);
    }

    public void clear() {
        cardsDeck.clear();
    }

    //Retorna una copia del conjunto de cartas
    public HashSet<Card> getCards() {
        return new HashSet<>(cardsDeck);
    }

    //Retorna tamaña inicial de deck para los test
    public int getInitialDeckSize() {
        return initialDeckSize;
    }

}
