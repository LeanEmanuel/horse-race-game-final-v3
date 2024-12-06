package org.horseracegame.controllers;

import org.horseracegame.model.PlayerManager;

public class RaceController {

    PlayerManager playerManager;

    /**
     * Sets the player model data for use in the view.
     * @param playerManager The PlayerManager instance containing the model data.
     */
    public void initView(PlayerManager playerManager) {
        this.playerManager = playerManager;
    }

}
