package com.hallowedblades.entities.enemies;

import com.hallowedblades.entities.GameCharacter;
import com.hallowedblades.entities.Stats;
import com.hallowedblades.entities.Team;
import com.hallowedblades.entities.player.Player;

/**
 * Base class of monsters and bosses.
 */
public abstract class Enemy extends GameCharacter {

    /**
     * Creates an enemy.
     *
     * @param x      x coordinate of the center
     * @param y      y coordinate of the center
     * @param width  hitbox width
     * @param height hitbox height
     * @param stats  base stats
     */
    protected Enemy(float x, float y, float width, float height, Stats stats) {
        super(x, y, width, height, stats, Team.ENEMY);
    }

    /** @return the player of the world, or null if the enemy is not in a world */
    protected Player getTarget() {
        return world == null ? null : world.getPlayer();
    }
}
