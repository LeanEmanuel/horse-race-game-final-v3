package org.horseracegame.utils;

public class StringManagement {

    /**
     * Converts the given string to a format where the first letter is uppercase
     * and the rest of the letters are lowercase.
     *
     * <p>For example:
     * <ul>
     *   <li>Input: "hello WORLD" → Output: "Hello world"</li>
     *   <li>Input: " JAVA" → Output: "Java"</li>
     *   <li>Input: " " → Output: " " (unchanged)</li>
     *   <li>Input: null → Output: null</li>
     * </ul>
     * </p>
     *
     * @param text the string to be formatted; may be null or empty
     * @return the formatted string with the first letter in uppercase and the rest in lowercase,
     *         or the original string if it is null or empty
     */
    public static String capitalizeFirstLetter(String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }
        return text.substring(0, 1).toUpperCase() + text.substring(1).toLowerCase();
    }
}
