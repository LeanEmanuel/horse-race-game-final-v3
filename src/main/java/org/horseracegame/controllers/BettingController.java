package org.horseracegame.controllers;

import org.horseracegame.model.PlayerManager;

public class BettingController {
    PlayerManager playerManager;

    public void initData(PlayerManager playerManager) {
        this.playerManager = playerManager;
    }
}
