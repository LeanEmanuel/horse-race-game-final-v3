package org.horseracegame.model;

public class GameSessionManager {
    private static GameSessionManager instance;
    private int currentGameId;

    private GameSessionManager() {}

    public static GameSessionManager getInstance() {
        if (instance == null) {
            instance = new GameSessionManager();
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
