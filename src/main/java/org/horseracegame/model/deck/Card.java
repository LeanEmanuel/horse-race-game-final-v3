package org.horseracegame.model.deck;

import java.util.Objects;

/**
 * Class abstract that represent a card in a card game.
 * <p> This class run like a base of the subclass NumberedCard y FacedCard, that extend his funcionality to represent
 * numeric cards and cards with figures.</p>
 */
public abstract class Card {
    protected CardSuit suit;
    protected float value; // El valor de la carta, se asignará al llamar al constructor en la subclase
    protected String imagePath;

    /**
     * Getter to get atribute value of the object Card
     * @return  A float with card value
     */
    public float getValue() {
        return value;
    }

    public CardSuit getSuit() {
        return suit;
    }

    /**
     * Return formatted String that show the card number/figure of the card, his suit and his value.
     * <p>Designed to be used by the subclasss to overwritte himself.</p>
     * @param numberOrFace String: the card number or card figure
     * @return String with the card number/figure of the card, his suit and his value.
     */
    protected String toString(String numberOrFace) {
       return String.format("%7s of %6s, value %.1f",numberOrFace,suit, value);
    }

    /**
     * Method to get the suit of the card and card Number or figure/face
     * @return String with the number or face/figure and suit
     */
    public abstract String getCardCode();


    public static Card fromCardCode(String cardCode){
        String[] parts = cardCode.split("_");
        if(parts.length != 2){
            throw new IllegalArgumentException("Invalid card code: " + cardCode);

        }
        String value = parts[0];
        String suitString  = parts[1];

        if (value.matches("\\d+")){
            int number = Integer.parseInt(value);
            CardSuit suit = CardSuit.valueOf(suitString);
            return new NumeredCard(number, suit);
        }

        CardFace face = CardFace.valueOf(value);
        CardSuit suit = CardSuit.valueOf(suitString);
        return new FacedCard(face, suit);
    }


    public static Card fromSuitOnly(String suitString) {
        if (suitString == null || suitString.isEmpty()) {
            throw new IllegalArgumentException("Invalid card suit: " + suitString);
        }

        CardSuit suit = CardSuit.valueOf(suitString);
        return new FacedCard(CardFace.KNIGHT, suit);
    }


    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Card card = (Card) obj;
        return Objects.equals(getCardCode(), card.getCardCode()) &&
                suit == card.suit;
    }

    @Override
    public int hashCode() {
        return Objects.hash(getCardCode(), suit);
    }




    /**
     * Returns a String with a Card description.
     * Examples: 4 of CUPS - KNIGHT of GOLD - 2 of SWORDS
     * @return String: Description format: "*face/number* of *suit*"
     */
    public abstract String getDescription();


    /**
     * Retrieves the file path of the image associated with this object.
     *
     * @return the file path of the image as a {@code String}.
     */
    public String getImagePath() {
        return imagePath;
    }

}
