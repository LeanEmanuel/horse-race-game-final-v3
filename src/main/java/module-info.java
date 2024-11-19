module org.horseracegame {
    requires javafx.controls;
    requires javafx.fxml;


    opens org.horseracegame to javafx.fxml;
    exports org.horseracegame;
    exports org.horseracegame.controllers;
}