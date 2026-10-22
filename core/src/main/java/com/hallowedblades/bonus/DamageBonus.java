package com.hallowedblades.bonus;

import com.hallowedblades.entities.Stats;
import com.hallowedblades.entities.StatsDecorator;

/** Stat bonus: +15 % damage. */
public class DamageBonus extends StatBonus {

    /** Creates the damage bonus. */
    public DamageBonus() {
    }

    @Override
    public String getName() {
        return "Force";
    }

    @Override
    public String getDescription() {
        return "+15 % de degats";
    }

    @Override
    protected Stats wrap(Stats stats) {
        return new StatsDecorator(stats) {
            @Override
            public float getDamage() {
                return wrapped.getDamage() * (1f + PERCENT);
            }
        };
    }
}
