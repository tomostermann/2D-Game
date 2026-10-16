package com.hallowedblades.world;
import com.hallowedblades.entities.Stats;
import com.hallowedblades.entities.StatsDecorator;
import com.hallowedblades.settings.Settings;

/**
 * Decorator that makes the enemies stronger: health and damage multiplied by the stage and the
 * difficulty chosen in the options.
 */
public class DifficultyStats extends StatsDecorator {
    private float multiplier;
    private Settings settings;

    /**
     * Creates the decorator with the default settings.
     *
     * @param wrapped    stats to change
     * @param multiplier multiplier of the stage
     */
    public DifficultyStats(Stats wrapped, float multiplier) {
        this(wrapped, multiplier, new Settings());
    }

    /**
     * Creates the decorator.
     *
     * @param wrapped    stats to change
     * @param multiplier multiplier of the stage
     * @param settings   settings that give the difficulty
     */
    public DifficultyStats(Stats wrapped, float multiplier, Settings settings) {
        super(wrapped);
        this.multiplier = multiplier;
        this.settings = settings;
    }

    private float getTotalMultiplier() {
        return multiplier * settings.getDifficulty().getEnemyMultiplier();
    }

    @Override
    public float getMaxHealth() {
        return wrapped.getMaxHealth() * getTotalMultiplier();
    }

    @Override
    public float getDamage() {
        return wrapped.getDamage() * getTotalMultiplier();
    }
}