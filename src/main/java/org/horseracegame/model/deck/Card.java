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
     *
     * @return A float with card value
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
     *
     * @param numberOrFace String: the card number or card figure
     * @return String with the card number/figure of the card, his suit and his value.
     */
    protected String toString(String numberOrFace) {
        return String.format("%7s of %6s, value %.1f", numberOrFace, suit, value);
    }

    /**
     * Method to get the suit of the card and card Number or figure/face
     *
     * @return String with the number or face/figure and suit
     */
    public abstract String getCardCode();


    /**
     * Creates a {@code Card} instance from its string representation.
     * <p>
     * This method parses the provided card code to determine whether the card is
     * a {@code NumeredCard} or a {@code FacedCard}, and constructs the corresponding
     * instance. The card code must be in the format {@code "value_suit"}, where:
     * <ul>
     *   <li>{@code value} is either a number for numbered cards or a face for face cards.</li>
     *   <li>{@code suit} represents the card's suit.</li>
     * </ul>
     * If the card code is invalid, an {@code IllegalArgumentException} is thrown.
     * </p>
     *
     * @param cardCode The string representation of the card in the format {@code "value_suit"}.
     * @return A {@code Card} instance corresponding to the given card code.
     * @throws IllegalArgumentException If the card code is invalid or improperly formatted.
     */
    public static Card fromCardCode(String cardCode) {
        String[] parts = cardCode.split("_");
        if (parts.length != 2) {
            throw new IllegalArgumentException("Invalid card code: " + cardCode);

        }

        String value = parts[0];
        String suitString = parts[1];

        if (value.matches("\\d+")) {
            int number = Integer.parseInt(value);
            CardSuit suit = CardSuit.valueOf(suitString);
            return new NumeredCard(number, suit);
        }
        CardFace face = CardFace.valueOf(value);
        CardSuit suit = CardSuit.valueOf(suitString);
        return new FacedCard(face, suit);
    }


    /**
     * Creates a {@code Card} instance using only the suit information.
     * <p>
     * This method constructs a {@code FacedCard} with the {@code KNIGHT} face
     * for the specified suit. The suit is provided as a string and must match
     * one of the valid values in {@code CardSuit}.
     * </p>
     *
     * @param suitString The string representation of the card's suit.
     * @return A {@code FacedCard} instance with the {@code KNIGHT} face and the specified suit.
     * @throws IllegalArgumentException If the suit string is {@code null}, empty, or invalid.
     */
    public static Card fromSuitOnly(String suitString) {
        if (suitString == null || suitString.isEmpty()) {
            throw new IllegalArgumentException("Invalid card suit: " + suitString);
        }
        CardSuit suit = CardSuit.valueOf(suitString);
        return new FacedCard(CardFace.KNIGHT, suit);
    }


    /**
     * Checks if this card is equal to another object.
     * <p>
     * This method compares the card's unique code and suit to determine equality.
     * Two cards are considered equal if they have the same {@code getCardCode()} value
     * and belong to the same suit.
     * </p>
     *
     * @param obj The object to compare with this card.
     * @return {@code true} if the specified object is equal to this card, {@code false} otherwise.
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Card card = (Card) obj;
        return Objects.equals(getCardCode(), card.getCardCode()) &&
                suit == card.suit;
    }


    /**
     * Generates a hash code for this card.
     * <p>
     * The hash code is computed using the card's unique code and suit. This ensures
     * consistent behavior when the card is used in hash-based collections such as
     * {@code HashSet} or {@code HashMap}.
     * </p>
     *
     * @return The hash code value for this card.
     */
    @Override
    public int hashCode() {
        return Objects.hash(getCardCode(), suit);
    }


    /**
     * Returns a String with a Card description.
     * Examples: 4 of CUPS - KNIGHT of GOLD - 2 of SWORDS
     *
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
