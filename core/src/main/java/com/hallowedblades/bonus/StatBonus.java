package com.hallowedblades.bonus;

import com.hallowedblades.entities.Stats;
import com.hallowedblades.entities.player.Player;

/**
 * Base of the stat bonuses (+15 % damage, defense, health or skill speed).
 *
 * <p>Taking one wraps the player's current stats in a new
 * {@link com.hallowedblades.entities.StatsDecorator} (Decorator pattern), so the bonuses stack
 * without ever changing the base stats. Each subclass only says which stat it changes in
 * {@link #wrap(Stats)}.</p>
 */
public abstract class StatBonus implements Bonus {

    /** +15 % for every stat bonus. */
    public static final float PERCENT = 0.15f;

    /** Creates a stat bonus, called by the subclasses. */
    protected StatBonus() {
    }

    @Override
    public BonusRarity getRarity() {
        return BonusRarity.STAT;
    }

    @Override
    public void apply(Player player) {
        player.setStats(wrap(player.getStats()));
    }

    /**
     * Wraps the stats in the decorator of this bonus.
     *
     * @param stats current stats of the player
     * @return the same stats with this bonus on top
     */
    protected abstract Stats wrap(Stats stats);
}
