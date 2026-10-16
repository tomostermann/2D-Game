package com.hallowedblades.entities;

/**
 * Side of a character. Attacks and projectiles only hit the opposite team.
 */
public enum Team {
    /** The player. */
    PLAYER,
    /** Monsters and bosses. */
    ENEMY;

    /**
     * Returns the team this one fights against.
     *
     * @return the team this one fights against
     */
    public Team opposite() {
        return this == PLAYER ? ENEMY : PLAYER;
    }
}
