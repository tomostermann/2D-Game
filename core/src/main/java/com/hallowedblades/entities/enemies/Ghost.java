package com.hallowedblades.entities.enemies;

import com.badlogic.gdx.math.Vector2;
import com.hallowedblades.entities.BaseStats;
import com.hallowedblades.entities.Stats;
import com.hallowedblades.entities.player.Player;
import com.hallowedblades.entities.projectiles.GhostBolt;

public class Ghost extends Enemy {

    public static final Stats BASE_STATS = new BaseStats(30f, 5f, 0f, 35f, 0.6f, 1f);
    public static final float BOLT_SPEED = 90f;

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