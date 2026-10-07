package com.hallowedblades.events;

import com.hallowedblades.entities.player.Player;

/**
 * Published when the player's health reaches 0 and no bonus saved them. Leads to the game over.
 *
 * @param player the dead player
 */
public record PlayerDiedEvent(Player player) implements GameEvent {
}
