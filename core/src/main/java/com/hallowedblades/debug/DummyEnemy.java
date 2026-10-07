package com.hallowedblades.debug;

import com.hallowedblades.entities.BaseStats;
import com.hallowedblades.entities.Stats;
import com.hallowedblades.entities.enemies.Enemy;

/**
 * Enemy that does nothing: a training target to test attacks, skills and bonuses before the
 * real monsters exist.
 */
public class DummyEnemy extends Enemy {

    /** Stats used when none are given. */
    public static final Stats DEFAULT_STATS = new BaseStats(50f, 5f, 0f, 0f, 1f, 1f);

    /**
     * Creates a dummy enemy with {@link #DEFAULT_STATS}.
     *
     * @param x x coordinate of the center
     * @param y y coordinate of the center
     */
    public DummyEnemy(float x, float y) {
        this(x, y, DEFAULT_STATS);
    }

    /**
     * Creates a dummy enemy.
     *
     * @param x     x coordinate of the center
     * @param y     y coordinate of the center
     * @param stats stats to use
     */
    public DummyEnemy(float x, float y, Stats stats) {
        super(x, y, 16f, 16f, stats);
    }

    /**
     * Does nothing.
     *
     * @param delta time since the last frame, in seconds
     */
    @Override
    protected void updateBehavior(float delta) {
        // Dummy.
    }
}
