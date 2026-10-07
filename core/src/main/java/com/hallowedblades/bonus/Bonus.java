package com.hallowedblades.bonus;

import com.hallowedblades.entities.Damageable;
import com.hallowedblades.entities.player.Player;

/**
 * Run bonus chosen after a camp.
 *
 * <p>{@link #apply(Player)} is called once when the bonus is taken: a stat bonus wraps the
 * player's stats in a {@link com.hallowedblades.entities.StatsDecorator}, the instant heal heals.
 * Special bonuses override the hooks below, which the player calls during the fight. Every hook
 * does nothing by default, so a bonus only overrides what it needs.</p>
 */
public interface Bonus {

    /** @return the name shown on the bonus screen */
    String getName();

    /** @return the description shown on the bonus screen */
    String getDescription();

    /** @return the category of the bonus */
    BonusRarity getRarity();

    /**
     * Immediate effect, applied once when the bonus is taken.
     *
     * @param player player receiving the bonus
     */
    void apply(Player player);

    /**
     * Changes the damage of every hit of the player. Used by Execution.
     *
     * @param player player attacking
     * @param target target of the hit
     * @param damage current damage
     * @return modified damage
     */
    default float modifyOutgoingDamage(Player player, Damageable target, float damage) {
        return damage;
    }

    /**
     * Called after each hit of the player that removed health. Used by Life steal.
     *
     * @param player player attacking
     * @param target target of the hit
     * @param dealt  health removed from the target
     */
    default void onDamageDealt(Player player, Damageable target, float dealt) {
        // Nothing by default.
    }

    /**
     * Called when the player's health reaches 0. Used by Second chance.
     *
     * @param player player about to die
     * @return true if the bonus restored health and cancels the death
     */
    default boolean onLethalDamage(Player player) {
        return false;
    }
}
