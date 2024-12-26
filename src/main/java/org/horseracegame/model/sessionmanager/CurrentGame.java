package org.horseracegame.model.sessionmanager;

public class CurrentGame {
    private static CurrentGame instance;
    private int currentGameId;

    private CurrentGame() {}

    public static CurrentGame getInstance() {
        if (instance == null) {
            instance = new CurrentGame();
        }
        return instance;
    }

    public int getCurrentGameId() {
        return currentGameId;
    }

    public void setCurrentGameId(int gameId) {
        this.currentGameId = gameId;
    }
}
