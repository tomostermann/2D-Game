package com.hallowedblades.bonus;

import com.hallowedblades.entities.Stats;
import com.hallowedblades.entities.StatsDecorator;
import com.hallowedblades.entities.player.Player;

/** Stat bonus: +15 % maximum health. The added health is also given to the player. */
public class HealthBonus extends StatBonus {

    /** Creates the health bonus. */
    public HealthBonus() {
    }

    @Override
    public String getName() {
        return "Vitalite";
    }

    @Override
    public String getDescription() {
        return "+15 % de PV max";
    }

    @Override
    public void apply(Player player) {
        float before = player.getMaxHealth();
        super.apply(player);
        player.heal(player.getMaxHealth() - before);
    }

    @Override
    protected Stats wrap(Stats stats) {
        return new StatsDecorator(stats) {
            @Override
            public float getMaxHealth() {
                return wrapped.getMaxHealth() * (1f + PERCENT);
            }
        };
    }
}
