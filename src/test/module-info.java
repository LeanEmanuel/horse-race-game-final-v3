module org.horseracegame.test {
    requires org.junit.jupiter.api;
    requires org.junit.jupiter.engine;
    requires org.junit.platform.commons;
    requires org.horseracegame;

    opens org.horseracegame.test to org.junit.platform.commons;
}

