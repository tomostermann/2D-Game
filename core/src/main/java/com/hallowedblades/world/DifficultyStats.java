package com.hallowedblades.world;
import com.hallowedblades.entities.Stats;
import com.hallowedblades.entities.StatsDecorator;

public class DifficultyStats extends StatsDecorator {
    private float multiplier;

    public DifficultyStats(Stats wrapped, float multiplier) {
        super(wrapped);
        this.multiplier = multiplier;
    }

    @Override
    public float getMaxHealth() {
        return wrapped.getMaxHealth() * multiplier;
    }

    @Override
    public float getDamage() {
        return wrapped.getDamage() * multiplier;
    }
}