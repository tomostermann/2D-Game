package com.hallowedblades.debug;

import com.hallowedblades.entities.BaseStats;
import com.hallowedblades.entities.Stats;
import com.hallowedblades.entities.player.Player;
import com.hallowedblades.entities.player.PlayerClass;

/**
 * Player that does nothing on its own. Lets the enemies be written and tested before the real
 * {@code Warrior} and {@code Assassin} exist: move it by changing {@code getPosition()}.
 */
public class DummyPlayer extends Player {

    /** Stats used when none are given. */
    public static final Stats DEFAULT_STATS = new BaseStats(100f, 10f, 0f, 120f, 1f, 1f);

    /**
     * Creates a dummy player with {@link #DEFAULT_STATS}.
     *
     * @param x x coordinate of the center
     * @param y y coordinate of the center
     */
    public DummyPlayer(float x, float y) {
        this(x, y, DEFAULT_STATS);
    }

    /**
     * Creates a dummy player.
     *
     * @param x     x coordinate of the center
     * @param y     y coordinate of the center
     * @param stats stats to use
     */
    public DummyPlayer(float x, float y, Stats stats) {
        super(x, y, 16f, 16f, stats, PlayerClass.WARRIOR);
    }

    /** Does nothing. */
    @Override
    public void attack() {
        // Dummy.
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
