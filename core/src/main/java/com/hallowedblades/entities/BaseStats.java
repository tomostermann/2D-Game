package com.hallowedblades.entities;

/**
 * Immutable base statistics of a character type (Warrior, Skeleton...).
 */
public final class BaseStats implements Stats {

    private final float maxHealth;
    private final float damage;
    private final float defense;
    private final float moveSpeed;
    private final float attackSpeed;
    private final float cooldownMultiplier;

    /**
     * Creates base statistics.
     *
     * @param maxHealth          maximum health
     * @param damage             basic attack damage
     * @param defense            defense
     * @param moveSpeed          world units per second
     * @param attackSpeed        attacks per second
     * @param cooldownMultiplier skill cooldown multiplier (1 = normal)
     */
    public BaseStats(float maxHealth, float damage, float defense,
                     float moveSpeed, float attackSpeed, float cooldownMultiplier) {
        this.maxHealth = maxHealth;
        this.damage = damage;
        this.defense = defense;
        this.moveSpeed = moveSpeed;
        this.attackSpeed = attackSpeed;
        this.cooldownMultiplier = cooldownMultiplier;
    }

    @Override
    public float getMaxHealth() {
        return maxHealth;
    }

    @Override
    public float getDamage() {
        return damage;
    }

    @Override
    public float getDefense() {
        return defense;
    }

    @Override
    public float getMoveSpeed() {
        return moveSpeed;
    }

    @Override
    public float getAttackSpeed() {
        return attackSpeed;
    }

    @Override
    public float getCooldownMultiplier() {
        return cooldownMultiplier;
    }
}
