package com.hallowedblades.entities.enemies;
import com.hallowedblades.entities.BaseStats;
import com.hallowedblades.entities.GameCharacter;
import com.hallowedblades.entities.Stats;
import com.hallowedblades.entities.Team;

public class SmallSpider extends Enemy {
    public static final Stats BASE_STATS = new BaseStats(10f, 10f, 0f, 60f, 1f, 1f);
    public static final float FUSE_TIME = 2f;
    public static final float EXPLOSION_RADIUS = 30f;

    private float lifeTimer = 0f;

    public SmallSpider(float x, float y) {
        super(x, y, 8f, 8f, BASE_STATS);
    }

    @Override
    protected float getDetectionRadius() {
        return 300f;
    }

    @Override
    protected float getAttackRange() {
        return 0f;
    }

    @Override
    protected void updateBehavior(float delta) {
        lifeTimer += delta;
        if (lifeTimer >= FUSE_TIME) {
            explode();
            return;
        }
        super.updateBehavior(delta);
    }

    private void explode() {
        if (world != null) {
            for (GameCharacter target : world.findTargetsInRadius(position, EXPLOSION_RADIUS, Team.PLAYER)) {
                dealDamage(target, getStats().getDamage());
            }
        }
        markForRemoval();
    }

    public float getLifeTimer() {
        return lifeTimer;
    }
}