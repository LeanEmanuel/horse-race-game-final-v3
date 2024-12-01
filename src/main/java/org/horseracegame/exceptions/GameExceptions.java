package org.horseracegame.exceptions;

public class GameExceptions {

    //Expecion para mazo vacío
    public static class DeckEmptyException extends Exception {
        public DeckEmptyException(String message) {
            super(message);
        }
    }
}
