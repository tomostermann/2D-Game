package com.hallowedblades.entities.projectiles;

import com.badlogic.gdx.math.Vector2;
import com.hallowedblades.entities.GameCharacter;
import com.hallowedblades.entities.effects.StatusEffect;
import com.hallowedblades.entities.effects.StatusEffectType;

import java.util.Set;

/**
 * Shuriken of the Shuriken circle. It flies out from the center until it reaches the circle,
 * waits there, then flies back to its owner when {@link #recall()} is called. It hurts and
 * slows the enemies it crosses on the way out and on the way back, once per way for the whole
 * circle (the sets are shared by every shuriken of the circle). It does nothing while waiting.
 */
public class CircleShuriken extends Projectile {

    /** Size of the hitbox. */
    public static final float SIZE = 6f;
    /** Speed, in world units per second. */
    public static final float SPEED = 160f;
    /** Distance at which the assassin catches it back. */
    public static final float CATCH_DISTANCE = 6f;
    /** Safety limit: the shuriken is removed after this time, in seconds. */
    public static final float MAX_LIFETIME = 6f;
    /** Slow applied on hit. */
    public static final float SLOW = 0.5f;
    /** Duration of the slow, in seconds. */
    public static final float SLOW_DURATION = 1f;

    private enum Phase { OUT, HOLD, BACK }

    private final Vector2 center;
    private final float radius;
    private final Set<GameCharacter> hitOnTheWayOut;
    private final Set<GameCharacter> hitOnTheWayBack;
    private Phase phase = Phase.OUT;
    private float lifetime;

    /**
     * Creates a shuriken of the circle. It flies to the circle, waits, then comes back to the
     * assassin.
     *
     * @param x               center of the circle, x
     * @param y               center of the circle, y
     * @param owner           assassin that uses the skill
     * @param direction       direction of this shuriken from the center
     * @param radius          radius of the circle
     * @param damage          damage on hit
     * @param hitOnTheWayOut  targets already hit on the way out
     * @param hitOnTheWayBack targets already hit on the way back
     */
    public CircleShuriken(float x, float y, GameCharacter owner, Vector2 direction, float radius, float damage,
                          Set<GameCharacter> hitOnTheWayOut, Set<GameCharacter> hitOnTheWayBack) {
        super(x, y, SIZE, SIZE, owner, new Vector2(direction).nor().scl(SPEED), damage);
        this.center = new Vector2(x, y);
        this.radius = radius;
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
        if (phase == Phase.OUT && position.dst(center) >= radius) {
            hold();
        }
        if (phase == Phase.BACK) {
            Vector2 toOwner = new Vector2(owner.getPosition()).sub(position);
            if (toOwner.len() <= CATCH_DISTANCE) {
                markForRemoval();
                return;
            }
            velocity.set(toOwner.nor().scl(SPEED));
        }
        super.update(delta);
    }

    private void hold() {
        phase = Phase.HOLD;
        velocity.setZero();
    }

    /** Sends the shuriken back to its owner. */
    public void recall() {
        phase = Phase.BACK;
    }

    @Override
    protected void onHit(GameCharacter target) {
        if (phase == Phase.HOLD) {
            return;
        }
        Set<GameCharacter> alreadyHit = phase == Phase.BACK ? hitOnTheWayBack : hitOnTheWayOut;
        if (!alreadyHit.add(target)) {
            return;
        }
        owner.dealDamage(target, damage);
        target.applyEffect(new StatusEffect(StatusEffectType.SLOW, SLOW, SLOW_DURATION));
    }

    @Override
    protected void onWallHit() {
        if (phase == Phase.OUT) {
            hold();
        }
    }

    /**
     * Returns true while the shuriken waits on the circle.
     *
     * @return true while the shuriken waits on the circle
     */
    public boolean isHolding() {
        return phase == Phase.HOLD;
    }

    /**
     * Returns true once the shuriken flies back to its owner.
     *
     * @return true once the shuriken flies back to its owner
     */
    public boolean isReturning() {
        return phase == Phase.BACK;
    }
}
