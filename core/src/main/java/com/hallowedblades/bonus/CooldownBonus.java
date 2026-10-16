package com.hallowedblades.bonus;

import com.hallowedblades.entities.Stats;
import com.hallowedblades.entities.StatsDecorator;

/** Stat bonus: skills recharge 15 % faster (cooldowns multiplied by 0.85). */
public class CooldownBonus extends StatBonus {

    /** Creates the cooldown bonus. */
    public CooldownBonus() {
    }

    @Override
    public String getName() {
        return "Celerite";
    }

    @Override
    public String getDescription() {
        return "Competences rechargees 15 % plus vite";
    }

    @Override
    protected Stats wrap(Stats stats) {
        return new StatsDecorator(stats) {
            @Override
            public float getCooldownMultiplier() {
                return wrapped.getCooldownMultiplier() * (1f - PERCENT);
            }
        };
    }
}
