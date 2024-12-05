package org.horseracegame.test;

import org.horseracegame.model.deck.Card;
import org.horseracegame.model.deck.CardsDeck;
import org.horseracegame.exceptions.GameExceptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.*;

public class GetCardFromDeckTest {

    CardsDeck cardsDeck;

    @BeforeEach
    void setUp() {
        cardsDeck = new CardsDeck();
    }


    /**
     * Test: Verify that getCardFromDeck() throws a DeckEmptyException
     * when the deck is empty.
     * <p>
     * Steps:
     * 1. Clear the deck to simulate an empty deck.
     * 2. Attempt to draw a card from the deck.
     * 3. Verify that the correct exception is thrown.
     * 4. Ensure the exception message matches the expected text.
     */
    @Test
    void testGetCardFromDeck_ThrowsExceptionWhenDeckIsEmpty() {

        //Vaciar el mazo
        cardsDeck.clear();

        //Verificar que se lanza la excepción al intentar sacar una carta
        Exception exception = assertThrows(GameExceptions.DeckEmptyException.class, () -> {
            cardsDeck.getCardFromDeck();
        });

        //Verificar el mensaje de la excepción
        assertEquals("The card deck is empty!", exception.getMessage());
    }


    /**
     * Test: Verify that getCardFromDeck() returns a valid card when
     * the deck contains cards.
     * <p>
     * Steps:
     * 1. Create a copy of the initial deck for reference.
     * 2. Draw a card from the deck.
     * 3. Verify that the returned card is not null.
     * 4. Confirm that the returned card was originally part of the deck.
     */
    @Test
    void testGetCardFromDeck_ReturnsValidCard() throws GameExceptions.DeckEmptyException {

        HashSet<Card> initialDeck = new HashSet<>(cardsDeck.getCards());

        //Sacar una carta del mazo
        Card card = cardsDeck.getCardFromDeck();

        //Verificar que la carta no es nula
        assertNotNull(card);

        //Verificar que la carta pertenece al mazo inicial
        assertTrue(initialDeck.contains(card));
    }


    /**
     * Test: Verify that the card drawn by getCardFromDeck() is removed
     * from the deck.
     * <p>
     * Steps:
     * 1. Draw a card from the deck.
     * 2. Check that the drawn card is no longer present in the deck.
     */
    @Test
    void testGetCardFromDeck_RemovesCardFromDeck() throws GameExceptions.DeckEmptyException {

        Card card = cardsDeck.getCardFromDeck();

        //Verificar que la carta ya no está en el mazo
        assertFalse(cardsDeck.getCards().contains(card), "The drawn card should have been removed from the deck");
    }

    /**
     * Test: Verify that no duplicate cards are drawn from the deck.
     * <p>
     * Steps:
     * 1. Use a HashSet to track all drawn cards.
     * 2. Continuously draw cards until the deck is empty.
     * 3. Verify that each drawn card is unique and has not been drawn before.
     * 4. Confirm that the total number of drawn cards matches the initial deck size.
     */
    @Test
    void testGetCardFromDeck_NoDuplicates() throws GameExceptions.DeckEmptyException {

        //Usar un conjunto para rastrear las cartas extraídas
        HashSet<Card> drawnCards = new HashSet<>();

        //Extraer todas las cartas del mazo
        while (!cardsDeck.isDeckEmpty()) {
            Card card = cardsDeck.getCardFromDeck();

            //Verificar que la carta no ha sido extraída antes
            assertFalse(drawnCards.contains(card), "Duplicate card detected: " + card);

            //Agregar la carta al conjunto de cartas extraídas
            drawnCards.add(card);
        }

        //Verificar que el número de cartas extraídas coincide con el tamaño inicial del mazo
        assertEquals(cardsDeck.getInitialDeckSize(), drawnCards.size(), "The number of drawn cards should match the deck size");
    }
}
