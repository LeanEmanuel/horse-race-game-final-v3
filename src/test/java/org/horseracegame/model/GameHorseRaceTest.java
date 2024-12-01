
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
        game.prepareDeck(); // Inicializa el mazo
        game.getReady();
    }


    @Test
    void testDeckRecreatesAutomaticallyWhenEmpty() throws GameExceptions.DeckEmptyException {
        //Obtener tamaño inicial del mazo
        int initialDeckSize = game.getCardsDeck().getInitialDeckSize();

        int knightRemoved=4;
        int kingsRemoved=4;
        int expectededDeckSize = initialDeckSize-kingsRemoved-kingsRemoved;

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

