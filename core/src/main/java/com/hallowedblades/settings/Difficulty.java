package com.hallowedblades.settings;

/**
 * Difficulty level, applied to enemy health and damage.
 */
public enum Difficulty {
    /** Weaker enemies. */
    EASY(0.75f),
    /** Values of the GDD. */
    NORMAL(1f),
    /** Stronger enemies. */
    HARD(1.25f);

    private final float enemyMultiplier;

    Difficulty(float enemyMultiplier) {
        this.enemyMultiplier = enemyMultiplier;
    }

    /**
     * Returns the multiplier applied to enemy health and damage.
     *
     * @return the multiplier applied to enemy health and damage
     */
    public float getEnemyMultiplier() {
        return enemyMultiplier;
    }
}
