module org.horseracegame {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.json;

    opens org.horseracegame to javafx.fxml;
    exports org.horseracegame;
    exports org.horseracegame.controllers;
    exports org.horseracegame.exceptions;
    exports org.horseracegame.model.deck;
}