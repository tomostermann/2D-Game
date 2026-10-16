package com.hallowedblades.events;

/**
 * Published when every monster of a camp is dead. Opens the bonus choice.
 *
 * @param campsCleared number of camps cleared in the current stage, this one included
 * @param totalCamps   number of camps in the current stage
 */
public record CampClearedEvent(int campsCleared, int totalCamps) implements GameEvent {

    /**
     * Returns true if this was the last camp, which opens the boss gate.
     *
     * @return true if this was the last camp, which opens the boss gate
     */
    public boolean allCampsCleared() {
        return campsCleared >= totalCamps;
    }
}
