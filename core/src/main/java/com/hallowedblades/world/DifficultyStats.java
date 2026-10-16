package com.hallowedblades.world;
import com.hallowedblades.entities.Stats;
import com.hallowedblades.entities.StatsDecorator;
import com.hallowedblades.settings.Settings;

public class DifficultyStats extends StatsDecorator {
    private float multiplier;
    private Settings settings;

    public DifficultyStats(Stats wrapped, float multiplier) {
        this(wrapped, multiplier, new Settings());
    }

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