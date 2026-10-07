package com.hallowedblades.entities;

/**
 * Base of every stat modifier (Decorator pattern).
 *
 * <p>It forwards every getter to the wrapped stats. A subclass only overrides the stat it
 * changes, for example:</p>
 * <pre>{@code
 * public float getDamage() {
 *     return wrapped.getDamage() * 1.15f;
 * }
 * }</pre>
 * <p>Apply it with {@code character.setStats(new MyBonus(character.getStats()))}.</p>
 */
public abstract class StatsDecorator implements Stats {

    /** Stats being decorated. */
    protected final Stats wrapped;

    /**
     * Wraps existing stats.
     *
     * @param wrapped stats to decorate
     */
    protected StatsDecorator(Stats wrapped) {
        this.wrapped = wrapped;
    }

    @Override
    public float getMaxHealth() {
        return wrapped.getMaxHealth();
    }

    @Override
    public float getDamage() {
        return wrapped.getDamage();
    }

    @Override
    public float getDefense() {
        return wrapped.getDefense();
    }

    @Override
    public float getMoveSpeed() {
        return wrapped.getMoveSpeed();
    }

    @Override
    public float getAttackSpeed() {
        return wrapped.getAttackSpeed();
    }

    @Override
    public float getCooldownMultiplier() {
        return wrapped.getCooldownMultiplier();
    }
}
