package com.hallowedblades.entities.projectiles;
import com.badlogic.gdx.math.Vector2;
import com.hallowedblades.entities.GameCharacter;

/** Projectile of the ghost, it disappears on the first hit. */
public class GhostBolt extends Projectile {

    /**
     * Creates a ghost bolt.
     *
     * @param x        start x
     * @param y        start y
     * @param owner    ghost that shoots
     * @param velocity speed and direction
     * @param damage   damage on hit
     */
    public GhostBolt(float x, float y, GameCharacter owner, Vector2 velocity, float damage) {
        super(x, y, 6f, 6f, owner, velocity, damage);
    }

    @Override
    protected void onHit(GameCharacter target) {
        owner.dealDamage(target, damage);
        markForRemoval();}
}