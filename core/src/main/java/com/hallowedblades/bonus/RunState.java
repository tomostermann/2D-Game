package com.hallowedblades.bonus;

import com.hallowedblades.engine.GameConfig;
import com.hallowedblades.entities.player.Player;
import com.hallowedblades.entities.player.PlayerClass;

import java.util.List;

/**
 * Everything that lasts for one run: chosen class, current stage and player (who carries the
 * bonuses). A game over throws this object away and a new run starts with a new one.
 */
public class RunState {

    private final PlayerClass playerClass;
    private int stageNumber = 1;
    private Player player;

    /**
     * Starts a run at stage 1.
     *
     * @param playerClass class chosen for this run
     */
    public RunState(PlayerClass playerClass) {
        this.playerClass = playerClass;
    }

    /**
     * Returns the class chosen for this run.
     *
     * @return the class chosen for this run
     */
    public PlayerClass getPlayerClass() {
        return playerClass;
    }

    /**
     * Returns the current stage, starting at 1.
     *
     * @return the current stage, starting at 1
     */
    public int getStageNumber() {
        return stageNumber;
    }

    /**
     * Returns true if the current stage is the last one.
     *
     * @return true if the current stage is the last one
     */
    public boolean isFinalStage() {
        return stageNumber >= GameConfig.TOTAL_STAGES;
    }

    /** Moves to the next stage. The player and its bonuses are kept. */
    public void nextStage() {
        stageNumber++;
    }

    /**
     * Returns the player of this run, null until it is created.
     *
     * @return the player of this run, null until it is created
     */
    public Player getPlayer() {
        return player;
    }

    /**
     * Sets the player of this run.
     *
     * @param player the player
     */
    public void setPlayer(Player player) {
        this.player = player;
    }

    /**
     * Gives the chosen bonus to the player of the run. Permanent bonuses stay on the player, so
     * they are kept from one stage to the next.
     *
     * @param bonus bonus chosen on the bonus screen
     */
    public void applyBonus(Bonus bonus) {
        player.addBonus(bonus);
    }

    /**
     * Returns the bonuses active for this run, in the order they were taken.
     *
     * @return the bonuses active for this run, in the order they were taken
     */
    public List<Bonus> getActiveBonuses() {
        return player == null ? List.of() : player.getBonuses();
    }
}
