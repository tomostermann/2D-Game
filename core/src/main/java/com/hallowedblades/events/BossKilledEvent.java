package com.hallowedblades.events;

/**
 * Published when a boss dies. Leads to the next stage, or to the victory after the last one.
 *
 * @param stageNumber number of the stage the boss belonged to, starting at 1
 * @param finalBoss   true if it was the last boss of the game
 */
public record BossKilledEvent(int stageNumber, boolean finalBoss) implements GameEvent {
}
