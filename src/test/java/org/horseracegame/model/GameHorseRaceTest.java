
package org.horseracegame.model;

import org.horseracegame.exceptions.GameExceptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class GameHorseRaceTest {
    private GameHorsesRace game;

    @BeforeEach
    void setUp() {
        game = new GameHorsesRace();
        game.prepareInitialDeck(); // Inicializa el mazo
        game.getReady();
    }


    /**
     * Test to verify that the deck is recreated automatically when empty.
     * <p>
     * This test performs the following actions:
     * 1. Retrieves the initial deck size and calculates the expected size after applying game rules
     *    (removal of 4 knights and 4 kings).
     * 2. Empties the deck by calling `takeTurn()` repeatedly until the deck is empty.
     * 3. Ensures the deck is empty after all cards have been drawn.
     * 4. Calls `takeTurn()` again to trigger the recreation of the deck.
     * 5. Verifies that the recreated deck size matches the expected size minus 1,
     *    as `takeTurn()` immediately draws a card after recreation.
     * 6. Confirms that a new card can be drawn after the deck is recreated, allowing the game to continue.
     * <p>
     * Assertions:
     * - The deck should be empty after all cards are drawn.
     * - The recreated deck should have the correct size based on the game rules.
     * - A new card should be drawn successfully after the deck is recreated.
     *
     * @throws GameExceptions.DeckEmptyException if the deck is empty and no cards are available to draw.
     */
    @Test
    void testDeckRecreatesAutomaticallyWhenEmpty() throws GameExceptions.DeckEmptyException {
        //Obtener tamaño inicial del mazo
        int initialDeckSize = game.getCardsDeck().getInitialDeckSize();

        int knightRemoved = 4;
        int kingsRemoved = 4;
        int expectededDeckSize = initialDeckSize - knightRemoved - kingsRemoved;

        //Vaciar el mazo
        while (!game.getCardsDeck().isDeckEmpty()) {
            game.takeTurn();
        }

        //Verificar que el mazo está vacío
        assertTrue(game.getCardsDeck().isDeckEmpty(), "The deck should be empty after all cards are drawn");

        //Llamar a takeTurn para recrear el mazo
        game.takeTurn();

        //Verificar que el mazo tiene el tamaño inicial después de recrearse -1 porque el mét-odo takeTurn() extrae una carta
        //despues de recrear el mazo
        assertEquals(expectededDeckSize - 1, game.getCardsDeck().getDeckSize(),
                "The deck size should reset to its initial size after recreation");

        //Verificar que se puede continuar el juego
        assertNotNull(game.getLastDrawnCard(), "A new card should be drawn after the deck is recreated");
    }
}

