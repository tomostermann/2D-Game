package com.hallowedblades.entities.enemies;

import com.badlogic.gdx.math.Vector2;
import com.hallowedblades.entities.BaseStats;
import com.hallowedblades.entities.Stats;
import com.hallowedblades.entities.player.Player;
import com.hallowedblades.entities.projectiles.GhostBolt;

/** Enemy that keeps its distance and shoots {@link GhostBolt}s at the player. */
public class Ghost extends Enemy {

    /** Base stats of the ghost. */
    public static final Stats BASE_STATS = new BaseStats(30f, 5f, 0f, 35f, 0.6f, 1f);
    /** Speed of its projectiles. */
    public static final float BOLT_SPEED = 90f;

    /**
     * Creates a ghost.
     *
     * @param x center x
     * @param y center y
     */
    public Ghost(float x, float y) {
        super(x, y, 14f, 14f, BASE_STATS);
    }

    @Override
    protected float getDetectionRadius() {
        return 110f;
    }
    @Override
    protected float getAttackRange() {
        return 70f;}

    @Override
    protected void performAttack(Player target) {
        Vector2 direction = new Vector2(target.getPosition()).sub(position).nor();
        Vector2 velocity = direction.scl(BOLT_SPEED);
        world.addEntity(new GhostBolt(position.x, position.y, this, velocity, getStats().getDamage()));
    }
}