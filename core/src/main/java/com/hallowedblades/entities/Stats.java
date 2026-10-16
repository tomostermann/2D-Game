package com.hallowedblades.entities;

/**
 * Permanent statistics of a character.
 *
 * <p>Base values come from {@link BaseStats}. Run bonuses wrap them with a
 * {@link StatsDecorator} (Decorator pattern). Temporary changes (slow, shield...) are not stats:
 * they are {@link com.hallowedblades.entities.effects.StatusEffect}s.</p>
 */
public interface Stats {

    /**
     * Returns the maximum health.
     *
     * @return maximum health
     */
    float getMaxHealth();

    /**
     * Returns the damage of a basic attack.
     *
     * @return damage of a basic attack
     */
    float getDamage();

    /**
     * Returns the defense, see {@link GameCharacter#takeDamage(float, GameCharacter)} for the formula.
     *
     * @return defense, see {@link GameCharacter#takeDamage(float, GameCharacter)} for the formula
     */
    float getDefense();

    /**
     * Returns the movement speed, in world units per second.
     *
     * @return movement speed, in world units per second
     */
    float getMoveSpeed();

    /**
     * Returns the number of basic attacks per second.
     *
     * @return basic attacks per second
     */
    float getAttackSpeed();

    /**
     * Multiplier applied to skill cooldowns: 1 is normal, 0.85 means cooldowns are 15 % shorter.
     *
     * @return the cooldown multiplier
     */
    float getCooldownMultiplier();
}
