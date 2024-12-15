package org.horseracegame.utils;
import org.horseracegame.model.deck.Card;

import javax.json.*;
import javax.json.Json;
import javax.json.JsonArray;
import javax.json.JsonArrayBuilder;
import javax.json.JsonWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Set;

import org.horseracegame.model.deck.Card;

import java.util.HashSet;

public class JsonUtils {

    public static void saveCardsJson(ArrayList<Card> cards, String filePath) throws IOException {
        JsonArrayBuilder arrayBuilder = Json.createArrayBuilder();

        for (Card card : cards) {
            arrayBuilder.add(Json.createObjectBuilder()
                    .add("suit", card.getSuit().toString().trim())
                    .add("type", card.getClass().getSimpleName().trim())
                    .add("value", card.toString().trim())
                    .build());
        }

        JsonArray jsonArray = arrayBuilder.build();

        try (JsonWriter writer = Json.createWriter(new FileWriter(filePath))) {
            writer.writeArray(jsonArray);
        }
    }
}
