module org.horseraceGame {
    requires javafx.controls;
    requires javafx.fxml;


    opens org.horseraceGame to javafx.fxml;
    exports org.horseraceGame;
}