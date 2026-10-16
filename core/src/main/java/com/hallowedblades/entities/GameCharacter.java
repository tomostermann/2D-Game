package com.hallowedblades.entities;

import com.badlogic.gdx.math.Vector2;
import com.hallowedblades.entities.effects.StatusEffect;
import com.hallowedblades.entities.effects.StatusEffectType;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Character with health, stats, a team and status effects: the player, enemies and bosses.
 */
public abstract class GameCharacter extends Entity implements Damageable {
    /** Current stats, possibly wrapped in decorators (bonuses, difficulty). */
    protected Stats stats;
    /** Current health. */
    protected float health;
    /** Direction the character looks at, normalized. */
    protected final Vector2 facing = new Vector2(1, 0);
    private final Team team;
    private final List<StatusEffect> effects = new ArrayList<>();
    private boolean dead;

    /**
     * Creates a character with full health.
     *
     * @param x      center x
     * @param y      center y
     * @param width  hitbox width
     * @param height hitbox height
     * @param stats  starting stats
     * @param team   side of the character
     */
    protected GameCharacter(float x, float y, float width, float height, Stats stats, Team team) {
        super(x, y, width, height);
        this.stats = stats;
        this.team = team;
        this.health = stats.getMaxHealth();
    }

    @Override
    public void update(float delta) {
        updateEffects(delta);
        if (!dead) {
            updateBehavior(delta);
        }
    }

    /**
     * Behavior of the character for one frame: moving, attacking...
     *
     * @param delta time since the last frame, in seconds
     */
    protected abstract void updateBehavior(float delta);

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
     * Applies the defense to incoming damage: damage x 100 / (100 + defense).
     *
     * @param rawDamage damage before defense
     * @return damage after defense
     */
    protected float computeDamageTaken(float rawDamage) {
        return rawDamage * 100f / (100f + Math.max(0f, getEffectiveDefense()));
    }

    /**
     * Called when the health reaches 0. The player uses it for the Second chance bonus.
     *
     * @return true if the death is prevented, false by default
     */
    protected boolean tryPreventDeath() {
        return false;
    }

    /**
     * Called once when the character dies. Removes it from the world by default.
     *
     * @param killer character that dealt the last hit, may be null
     */
    protected void onDeath(GameCharacter killer) {
        markForRemoval();
    }

    /**
     * Deals damage to a target, going through the hooks of the subclasses.
     *
     * @param target     target hit
     * @param baseDamage damage before modifiers
     * @return damage really dealt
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
     * Hook to change the damage before it is dealt (Execution bonus).
     *
     * @param target target hit
     * @param damage damage before the change
     * @return damage to deal, unchanged by default
     */
    protected float modifyOutgoingDamage(Damageable target, float damage) {
        return damage;
    }

    /**
     * Hook called after damage was dealt (Life steal bonus). Does nothing by default.
     *
     * @param target target hit
     * @param dealt  damage really dealt
     */
    protected void onDamageDealt(Damageable target, float dealt) {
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

    /**
     * Returns the current stats.
     *
     * @return the stats
     */
    public Stats getStats() {
        return stats;
    }

    /**
     * Replaces the stats, for example with a decorator. The health is kept under the new maximum.
     *
     * @param stats new stats
     */
    public void setStats(Stats stats) {
        this.stats = stats;
        health = Math.min(health, stats.getMaxHealth());
    }

    /**
     * Returns the speed after slows and speed boosts.
     *
     * @return the speed, in world units per second
     */
    public float getEffectiveMoveSpeed() {
        float speed = stats.getMoveSpeed();
        for (StatusEffect effect : effects) {
            if (effect.getType() == StatusEffectType.SLOW) {
                speed *= 1f - effect.getMagnitude();
            } else if (effect.getType() == StatusEffectType.SPEED_BOOST) {
                speed *= 1f + effect.getMagnitude();
            }
        }
        return Math.max(0f, speed);
    }

    /**
     * Returns the defense after shields and defense reductions.
     *
     * @return the defense
     */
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

    /**
     * Applies a status effect. An effect of the same type is replaced.
     *
     * @param effect effect to apply
     */
    public void applyEffect(StatusEffect effect) {
        removeEffect(effect.getType());
        effects.add(effect);
    }

    /**
     * Removes every effect of a type.
     *
     * @param type type to remove
     */
    public void removeEffect(StatusEffectType type) {
        effects.removeIf(effect -> effect.getType() == type);
    }

    /**
     * Tells if an effect of a type is active.
     *
     * @param type type to look for
     * @return true if the character has it
     */
    public boolean hasEffect(StatusEffectType type) {
        for (StatusEffect effect : effects) {
            if (effect.getType() == type) {
                return true;
            }
        }
        return false;
    }

    /**
     * Returns the active effects.
     *
     * @return the effects, read only
     */
    public List<StatusEffect> getEffects() {
        return Collections.unmodifiableList(effects);
    }

    private void updateEffects(float delta) {
        for (StatusEffect effect : effects) {
            effect.update(delta);
        }
        effects.removeIf(StatusEffect::isExpired);
    }

    /**
     * Returns the side of the character.
     *
     * @return the team
     */
    public Team getTeam() {
        return team;
    }

    /**
     * Tells if another character is an enemy.
     *
     * @param other character to test
     * @return true if it is in the other team
     */
    public boolean isHostileTo(GameCharacter other) {
        return other != null && team != other.team;
    }

    /**
     * Returns the direction the character looks at.
     *
     * @return the direction, normalized
     */
    public Vector2 getFacing() {
        return facing;
    }

    /**
     * Turns the character. A zero vector is ignored.
     *
     * @param direction new direction
     */
    public void setFacing(Vector2 direction) {
        if (!direction.isZero()) {
            facing.set(direction).nor();
        }
    }
}
