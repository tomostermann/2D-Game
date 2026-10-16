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

    /**
     * Returns the name shown on the bonus screen.
     *
     * @return the name shown on the bonus screen
     */
    String getName();

    /**
     * Returns the description shown on the bonus screen.
     *
     * @return the description shown on the bonus screen
     */
    String getDescription();

    /**
     * Returns the category of the bonus.
     *
     * @return the category of the bonus
     */
    BonusRarity getRarity();

    /**
     * Immediate effect, applied once when the bonus is taken.
     *
     * @param player player receiving the bonus
     */
    void apply(Player player);

    /**
     * Tells if the bonus is used once when it is chosen.
     *
     * @return true for a bonus used right away and not kept in the active bonuses (the heal)
     */
    default boolean isInstant() {
        return false;
    }

    /**
     * Tells the factory whether this bonus can be proposed now. By default a stat bonus can always
     * be offered and a special bonus only if the player does not already have it (Second chance
     * is therefore never offered twice).
     *
     * @param player player who will choose
     * @return true if the bonus can be in the next choice
     */
    default boolean canBeOfferedTo(Player player) {
        if (getRarity() != BonusRarity.SPECIAL) {
            return true;
        }
        for (Bonus owned : player.getBonuses()) {
            if (owned.getClass() == getClass()) {
                return false;
            }
        }
        return true;
    }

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
