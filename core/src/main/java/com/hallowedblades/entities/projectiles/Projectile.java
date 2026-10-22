package com.hallowedblades.entities.projectiles;

import com.badlogic.gdx.math.Vector2;
import com.hallowedblades.entities.Entity;
import com.hallowedblades.entities.GameCharacter;

/**
 * Base class of everything that is thrown: ghost projectiles, shurikens...
 *
 * <p>By default a projectile moves in a straight line, calls {@link #onHit(GameCharacter)} on
 * every hostile character it touches and disappears when it hits a wall. Damage must be dealt
 * with {@code owner.dealDamage(target, damage)} so the owner's bonuses apply.</p>
 */
public abstract class Projectile extends Entity {

    /** Character that threw the projectile. */
    protected final GameCharacter owner;
    /** Velocity, in world units per second. */
    protected final Vector2 velocity;
    /** Damage dealt on hit, before modifiers. */
    protected final float damage;

    /**
     * Creates a projectile.
     *
     * @param x        x coordinate of the center
     * @param y        y coordinate of the center
     * @param width    hitbox width
     * @param height   hitbox height
     * @param owner    character that threw it
     * @param velocity velocity in world units per second, copied
     * @param damage   damage on hit
     */
    protected Projectile(float x, float y, float width, float height,
                         GameCharacter owner, Vector2 velocity, float damage) {
        super(x, y, width, height);
        this.owner = owner;
        this.velocity = new Vector2(velocity);
        this.damage = damage;
    }

    @Override
    public void update(float delta) {
        position.mulAdd(velocity, delta);
        if (world == null) {
            return;
        }
        if (world.collidesWithMap(getBounds())) {
            onWallHit();
            return;
        }
        for (GameCharacter target : world.findTargetsInArea(getBounds(), owner.getTeam().opposite())) {
            onHit(target);
            if (isRemoved()) {
                return;
            }
        }
    }

    /**
     * Called for each hostile character touched during a frame.
     *
     * @param target character touched
     */
    protected abstract void onHit(GameCharacter target);

    /** Called when the projectile touches a wall. Removes it by default. */
    protected void onWallHit() {
        markForRemoval();
    }

    /**
     * Returns the character that threw the projectile.
     *
     * @return the character that threw the projectile
     */
    public GameCharacter getOwner() {
        return owner;
    }
}
