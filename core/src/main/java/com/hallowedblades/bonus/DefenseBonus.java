package com.hallowedblades.bonus;

import com.hallowedblades.entities.Stats;
import com.hallowedblades.entities.StatsDecorator;

/** Stat bonus: +15 % defense. */
public class DefenseBonus extends StatBonus {

    /** Creates the defense bonus. */
    public DefenseBonus() {
    }

    @Override
    public String getName() {
        return "Armure";
    }

    @Override
    public String getDescription() {
        return "+15 % de defense";
    }

    @Override
    protected Stats wrap(Stats stats) {
        return new StatsDecorator(stats) {
            @Override
            public float getDefense() {
                return wrapped.getDefense() * (1f + PERCENT);
            }
        };
    }
}
