package com.hallowedblades.entities;

import com.badlogic.gdx.math.Vector2;
import com.hallowedblades.entities.effects.StatusEffect;
import com.hallowedblades.entities.effects.StatusEffectType;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public abstract class GameCharacter extends Entity implements Damageable {
    protected Stats stats;
    protected float health;
    protected final Vector2 facing = new Vector2(1, 0);
    private final Team team;
    private final List<StatusEffect> effects = new ArrayList<>();
    private boolean dead;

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

    protected float computeDamageTaken(float rawDamage) {
        return rawDamage * 100f / (100f + Math.max(0f, getEffectiveDefense()));
    }

    protected boolean tryPreventDeath() {
        return false;
    }

    protected void onDeath(GameCharacter killer) {
        markForRemoval();
    }

    public float dealDamage(Damageable target, float baseDamage) {
        float damage = modifyOutgoingDamage(target, baseDamage);
        float dealt = target.takeDamage(damage, this);
        if (dealt > 0) {
            onDamageDealt(target, dealt);
        }
        return dealt;
    }

    protected float modifyOutgoingDamage(Damageable target, float damage) {
        return damage;
    }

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

    public Stats getStats() {
        return stats;
    }

    public void setStats(Stats stats) {
        this.stats = stats;
        health = Math.min(health, stats.getMaxHealth());
    }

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

    public void applyEffect(StatusEffect effect) {
        removeEffect(effect.getType());
        effects.add(effect);
    }

    public void removeEffect(StatusEffectType type) {
        effects.removeIf(effect -> effect.getType() == type);
    }

    public boolean hasEffect(StatusEffectType type) {
        for (StatusEffect effect : effects) {
            if (effect.getType() == type) {
                return true;
            }
        }
        return false;
    }

    public List<StatusEffect> getEffects() {
        return Collections.unmodifiableList(effects);
    }

    private void updateEffects(float delta) {
        for (StatusEffect effect : effects) {
            effect.update(delta);
        }
        effects.removeIf(StatusEffect::isExpired);
    }

    public Team getTeam() {
        return team;
    }

    public boolean isHostileTo(GameCharacter other) {
        return other != null && team != other.team;
    }

    public Vector2 getFacing() {
        return facing;
    }

    public void setFacing(Vector2 direction) {
        if (!direction.isZero()) {
            facing.set(direction).nor();
        }
    }
}
