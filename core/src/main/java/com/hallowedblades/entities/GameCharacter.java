package com.hallowedblades.entities;

import com.badlogic.gdx.math.Vector2;
import com.hallowedblades.entities.effects.StatusEffect;
import com.hallowedblades.entities.effects.StatusEffectType;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Base class of the player and of the enemies: health, stats, team and temporary effects.
 *
 * <p>Named {@code GameCharacter} rather than {@code Character} to avoid any confusion with
 * {@code java.lang.Character}.</p>
 *
 * <p>Two Template Methods structure the class:</p>
 * <ul>
 *     <li>{@link #update(float)} updates the effects then calls {@link #updateBehavior(float)},
 *     which subclasses implement (movement, AI...).</li>
 *     <li>{@link #dealDamage(Damageable, float)} goes through {@link #modifyOutgoingDamage} and
 *     {@link #onDamageDealt}, which the player overrides to apply its bonuses.</li>
 * </ul>
 */
public abstract class GameCharacter extends Entity implements Damageable {

    /** Current stats, possibly wrapped in decorators. */
    protected Stats stats;
    /** Current health. */
    protected float health;
    /** Normalized direction the character is looking at. */
    protected final Vector2 facing = new Vector2(1, 0);

    private final Team team;
    private final List<StatusEffect> effects = new ArrayList<>();
    private boolean dead;

    /**
     * Creates a character with full health.
     *
     * @param x      x coordinate of the center
     * @param y      y coordinate of the center
     * @param width  hitbox width
     * @param height hitbox height
     * @param stats  base stats
     * @param team   side of the character
     */
    protected GameCharacter(float x, float y, float width, float height, Stats stats, Team team) {
        super(x, y, width, height);
        this.stats = stats;
        this.team = team;
        this.health = stats.getMaxHealth();
    }

    /**
     * Updates the effects, then the behavior if the character is alive.
     *
     * @param delta time since the last frame, in seconds
     */
    @Override
    public void update(float delta) {
        updateEffects(delta);
        if (!dead) {
            updateBehavior(delta);
        }
    }

    /**
     * Character specific logic: movement and attacks for the player, AI for enemies.
     *
     * @param delta time since the last frame, in seconds
     */
    protected abstract void updateBehavior(float delta);

    // ---------------------------------------------------------------- Damage

    /**
     * Applies damage reduced by defense: {@code damage = raw * 100 / (100 + defense)}.
     * When health reaches 0, {@link #tryPreventDeath()} is asked first, then
     * {@link #onDeath(GameCharacter)} is called.
     *
     * @param rawDamage damage before reductions
     * @param source    character responsible for the damage, or null
     * @return the health actually lost
     */
    @Override
    public float takeDamage(float rawDamage, GameCharacter source) {
        if (dead || rawDamage <= 0) {
            return 0;
        }
        float dealt = Math.min(computeDamageTaken(rawDamage), health);
        health -= dealt;
        if (health <= 0) {
            health = 0;
            if (!tryPreventDeath()) {
                dead = true;
                onDeath(source);
            }
        }
        return dealt;
    }

    /**
     * Computes the damage taken after defense.
     *
     * @param rawDamage damage before reductions
     * @return damage after reductions
     */
    protected float computeDamageTaken(float rawDamage) {
        return rawDamage * 100f / (100f + Math.max(0f, getEffectiveDefense()));
    }

    /**
     * Called when health reaches 0. Return true after restoring some health to cancel the death
     * (used by the Second Chance bonus).
     *
     * @return true if the death is cancelled
     */
    protected boolean tryPreventDeath() {
        return false;
    }

    /**
     * Called once when the character dies. By default the character is removed from the world.
     *
     * @param killer character that dealt the last hit, or null
     */
    protected void onDeath(GameCharacter killer) {
        markForRemoval();
    }

    /**
     * Hits a target in the name of this character. Every attack, skill and projectile must use
     * this method so that bonuses (execution, life steal...) are applied.
     *
     * @param target     what is hit
     * @param baseDamage damage before modifiers
     * @return the health the target actually lost
     */
    public float dealDamage(Damageable target, float baseDamage) {
        float damage = modifyOutgoingDamage(target, baseDamage);
        float dealt = target.takeDamage(damage, this);
        if (dealt > 0) {
            onDamageDealt(target, dealt);
        }
        return dealt;
    }

    /**
     * Changes the damage before it is sent to the target.
     *
     * @param target target of the attack
     * @param damage current damage
     * @return modified damage
     */
    protected float modifyOutgoingDamage(Damageable target, float damage) {
        return damage;
    }

    /**
     * Called after a hit that removed health.
     *
     * @param target target of the attack
     * @param dealt  health removed
     */
    protected void onDamageDealt(Damageable target, float dealt) {
        // Nothing by default.
    }

    @Override
    public void heal(float amount) {
        if (dead || amount <= 0) {
            return;
        }
        health = Math.min(health + amount, getMaxHealth());
    }

    @Override
    public float getHealth() {
        return health;
    }

    @Override
    public float getMaxHealth() {
        return stats.getMaxHealth();
    }

    @Override
    public boolean isDead() {
        return dead;
    }

    // ---------------------------------------------------------------- Stats

    /** @return the current stats, decorators included */
    public Stats getStats() {
        return stats;
    }

    /**
     * Replaces the stats, usually with a decorator wrapping the current ones. Health is kept but
     * clamped to the new maximum.
     *
     * @param stats new stats
     */
    public void setStats(Stats stats) {
        this.stats = stats;
        health = Math.min(health, stats.getMaxHealth());
    }

    /** @return movement speed after {@link StatusEffectType#SLOW} effects */
    public float getEffectiveMoveSpeed() {
        float speed = stats.getMoveSpeed();
        for (StatusEffect effect : effects) {
            if (effect.getType() == StatusEffectType.SLOW) {
                speed *= 1f - effect.getMagnitude();
            }
        }
        return Math.max(0f, speed);
    }

    /** @return defense after {@link StatusEffectType#DEFENSE_DOWN} and {@link StatusEffectType#SHIELD} */
    public float getEffectiveDefense() {
        float defense = stats.getDefense();
        for (StatusEffect effect : effects) {
            if (effect.getType() == StatusEffectType.DEFENSE_DOWN) {
                defense *= 1f - effect.getMagnitude();
            } else if (effect.getType() == StatusEffectType.SHIELD) {
                defense *= 1f + effect.getMagnitude();
            }
        }
        return defense;
    }

    // ---------------------------------------------------------------- Effects

    /**
     * Applies an effect. An effect of the same type already active is replaced, so hitting
     * again refreshes the duration instead of stacking.
     *
     * @param effect effect to apply
     */
    public void applyEffect(StatusEffect effect) {
        removeEffect(effect.getType());
        effects.add(effect);
    }

    /**
     * Removes an active effect, for example invisibility when the player attacks.
     *
     * @param type type of the effect to remove
     */
    public void removeEffect(StatusEffectType type) {
        effects.removeIf(effect -> effect.getType() == type);
    }

    /**
     * @param type type of effect
     * @return true if an effect of that type is active
     */
    public boolean hasEffect(StatusEffectType type) {
        for (StatusEffect effect : effects) {
            if (effect.getType() == type) {
                return true;
            }
        }
        return false;
    }

    /** @return the active effects, read only */
    public List<StatusEffect> getEffects() {
        return Collections.unmodifiableList(effects);
    }

    private void updateEffects(float delta) {
        for (StatusEffect effect : effects) {
            effect.update(delta);
        }
        effects.removeIf(StatusEffect::isExpired);
    }

    // ---------------------------------------------------------------- Team and facing

    /** @return the side of this character */
    public Team getTeam() {
        return team;
    }

    /**
     * @param other another character
     * @return true if both characters are on opposite teams
     */
    public boolean isHostileTo(GameCharacter other) {
        return other != null && team != other.team;
    }

    /** @return the normalized direction the character is looking at */
    public Vector2 getFacing() {
        return facing;
    }

    /**
     * Changes the looking direction. A zero vector is ignored.
     *
     * @param direction new direction, normalized by this method
     */
    public void setFacing(Vector2 direction) {
        if (!direction.isZero()) {
            facing.set(direction).nor();
        }
    }
}
