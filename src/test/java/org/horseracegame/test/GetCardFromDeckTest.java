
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


}
