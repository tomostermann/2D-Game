package com.hallowedblades.entities;

/**
 * Anything that has health and can be hurt or healed.
 */
public interface Damageable {

    /**
     * Applies damage after the target's own reductions (defense, shield...).
     *
     * @param rawDamage damage before reductions
     * @param source    character responsible for the damage, or null (environment, debug...)
     * @return the health actually lost, used by effects such as life steal
     */
    float takeDamage(float rawDamage, GameCharacter source);

    /**
     * Restores health, without going above the maximum. Does nothing on a dead target.
     *
     * @param amount health to restore
     */
    void heal(float amount);

    /**
     * Returns the current health.
     *
     * @return the current health
     */
    float getHealth();

    /**
     * Returns the maximum health.
     *
     * @return the maximum health
     */
    float getMaxHealth();

    /**
     * Returns true once the health reached 0 and death was not prevented.
     *
     * @return true once the health reached 0 and death was not prevented
     */
    boolean isDead();
}
