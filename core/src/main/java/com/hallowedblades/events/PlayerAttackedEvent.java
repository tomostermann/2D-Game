package com.hallowedblades.events;

import com.badlogic.gdx.math.Vector2;
import com.hallowedblades.entities.player.Player;

/**
 * Published every time the player starts an attack or a skill. The Wolf listens to it to jump.
 *
 * @param player         the attacking player
 * @param attackPosition where the attack happens, copied
 */
public record PlayerAttackedEvent(Player player, Vector2 attackPosition) implements GameEvent {

    /**
     * Creates the event and copies the position so it cannot change afterwards.
     *
     * @param player         the attacking player
     * @param attackPosition where the attack happens
     */
    public PlayerAttackedEvent {
        attackPosition = new Vector2(attackPosition);
    }
}
