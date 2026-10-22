package com.hallowedblades.entities.projectiles;

import com.badlogic.gdx.math.Vector2;
import com.hallowedblades.entities.GameCharacter;
import com.hallowedblades.entities.effects.StatusEffect;
import com.hallowedblades.entities.effects.StatusEffectType;

import java.util.HashSet;
import java.util.Set;

/**
 * Boomerang shuriken: flies straight for {@link #MAX_DISTANCE}, then comes back to its owner.
 * Each enemy can be hit once on the way out and once on the way back. Shurikens thrown together
 * share these two lists, so an enemy hit by several of them only takes one hit per way (like
 * Talon's W). A hit slows the target for 1 second and lowers its defense for 3 seconds. A wall
 * makes it come back early.
 */
public class Shuriken extends Projectile {

    /** Size of the hitbox. */
    public static final float SIZE = 6f;
    /** Speed, in world units per second. */
    public static final float SPEED = 160f;
    /** Distance before the shuriken comes back. */
    public static final float MAX_DISTANCE = 64f;
    /** Distance at which the assassin catches it back. */
    public static final float CATCH_DISTANCE = 6f;
    /** Safety limit: the shuriken is removed after this time, in seconds. */
    public static final float MAX_LIFETIME = 3f;
    /** Slow applied on hit. */
    public static final float SLOW = 0.5f;
    /** Duration of the slow, in seconds. */
    public static final float SLOW_DURATION = 1f;
    /** Defense reduction applied on hit. */
    public static final float DEFENSE_DOWN = 0.3f;
    /** Duration of the defense reduction, in seconds. */
    public static final float DEFENSE_DOWN_DURATION = 3f;

    private final Vector2 start;
    private final Set<GameCharacter> hitOnTheWayOut;
    private final Set<GameCharacter> hitOnTheWayBack;
    private boolean returning;
    private float lifetime;

    /**
     * Creates a shuriken that hits each target once on the way out and once on the way back.
     *
     * @param x         start x
     * @param y         start y
     * @param owner     assassin that throws it
     * @param direction direction of the throw
     * @param damage    damage on hit
     */
    public Shuriken(float x, float y, GameCharacter owner, Vector2 direction, float damage) {
        this(x, y, owner, direction, damage, new HashSet<>(), new HashSet<>());
    }

    /**
     * Creates a shuriken that shares its hit lists with the other shurikens of the same throw, so a
     * target is hit once per way.
     *
     * @param x               start x
     * @param y               start y
     * @param owner           assassin that throws it
     * @param direction       direction of the throw
     * @param damage          damage on hit
     * @param hitOnTheWayOut  targets already hit on the way out
     * @param hitOnTheWayBack targets already hit on the way back
     */
    public Shuriken(float x, float y, GameCharacter owner, Vector2 direction, float damage,
                    Set<GameCharacter> hitOnTheWayOut, Set<GameCharacter> hitOnTheWayBack) {
        super(x, y, SIZE, SIZE, owner, new Vector2(direction).nor().scl(SPEED), damage);
        this.start = new Vector2(x, y);
        this.hitOnTheWayOut = hitOnTheWayOut;
        this.hitOnTheWayBack = hitOnTheWayBack;
    }

    @Override
    public void update(float delta) {
        lifetime += delta;
        if (lifetime > MAX_LIFETIME) {
            markForRemoval();
            return;
        }
        if (!returning && position.dst(start) >= MAX_DISTANCE) {
            startReturn();
        }
        if (returning) {
            Vector2 toOwner = new Vector2(owner.getPosition()).sub(position);
            if (toOwner.len() <= CATCH_DISTANCE) {
                markForRemoval();
                return;
            }
            velocity.set(toOwner.nor().scl(SPEED));
        }
        super.update(delta);
    }

    private void startReturn() {
        returning = true;
    }

    @Override
    protected void onHit(GameCharacter target) {
        Set<GameCharacter> alreadyHit = returning ? hitOnTheWayBack : hitOnTheWayOut;
        if (!alreadyHit.add(target)) {
            return;
        }
        owner.dealDamage(target, damage);
        target.applyEffect(new StatusEffect(StatusEffectType.SLOW, SLOW, SLOW_DURATION));
        target.applyEffect(new StatusEffect(StatusEffectType.DEFENSE_DOWN, DEFENSE_DOWN, DEFENSE_DOWN_DURATION));
    }

    @Override
    protected void onWallHit() {
        if (!returning) {
            startReturn();
        }
    }

    /**
     * Returns true once the shuriken flies back to its owner.
     *
     * @return true once the shuriken flies back to its owner
     */
    public boolean isReturning() {
        return returning;
    }
}
