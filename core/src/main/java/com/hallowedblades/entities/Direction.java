package com.hallowedblades.entities;

import com.badlogic.gdx.math.Vector2;

/**
 * The four directions a sprite can face. Used by the display to pick the right animation from
 * the facing vector of a character.
 */
public enum Direction {
    /** Towards the bottom of the screen. */
    DOWN,
    /** Towards the top of the screen. */
    UP,
    /** Towards the left. */
    LEFT,
    /** Towards the right. */
    RIGHT;

    /**
     * Returns the direction closest to a vector. When the vector is exactly diagonal, the
     * horizontal direction wins.
     *
     * @param vector any vector, a zero vector gives {@link #DOWN}
     * @return the closest direction
     */
    public static Direction fromVector(Vector2 vector) {
        if (vector.isZero()) {
            return DOWN;
        }
        if (Math.abs(vector.x) >= Math.abs(vector.y)) {
            return vector.x > 0 ? RIGHT : LEFT;
        }
        return vector.y > 0 ? UP : DOWN;
    }

    /**
     * Returns the name used in the atlas regions: "down", "up", "left" or "right".
     *
     * @return the name used in the atlas regions: "down", "up", "left" or "right"
     */
    public String atlasName() {
        return name().toLowerCase();
    }
}
