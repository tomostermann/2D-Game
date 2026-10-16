package com.hallowedblades.entities.effects;

/**
 * Temporary effect applied to a character for a limited time.
 */
public final class StatusEffect {

    private final StatusEffectType type;
    private final float magnitude;
    private float remaining;

    /**
     * Creates an effect.
     *
     * @param type      kind of effect
     * @param magnitude strength, see {@link StatusEffectType}
     * @param duration  duration in seconds
     */
    public StatusEffect(StatusEffectType type, float magnitude, float duration) {
        this.type = type;
        this.magnitude = magnitude;
        this.remaining = duration;
    }

    /**
     * Makes time pass for this effect.
     *
     * @param delta time since the last frame, in seconds
     */
    public void update(float delta) {
        remaining -= delta;
    }

    /**
     * Returns true when the effect is over.
     *
     * @return true when the effect is over
     */
    public boolean isExpired() {
        return remaining <= 0;
    }

    /**
     * Returns the kind of effect.
     *
     * @return the kind of effect
     */
    public StatusEffectType getType() {
        return type;
    }

    /**
     * Returns the strength of the effect.
     *
     * @return the strength of the effect
     */
    public float getMagnitude() {
        return magnitude;
    }

    /**
     * Returns the remaining time, in seconds.
     *
     * @return the remaining time, in seconds
     */
    public float getRemaining() {
        return remaining;
    }
}
