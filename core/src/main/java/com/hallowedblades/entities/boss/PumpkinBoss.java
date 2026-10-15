package com.hallowedblades.entities.boss;
import com.badlogic.gdx.math.Vector2;
import com.hallowedblades.entities.BaseStats;
import com.hallowedblades.entities.Stats;
import com.hallowedblades.entities.enemies.EnemyFactory;
import com.hallowedblades.entities.enemies.EnemyType;
import com.hallowedblades.entities.player.Player;
import com.hallowedblades.entities.projectiles.GhostBolt;

public class PumpkinBoss extends Boss {
    public static final Stats BASE_STATS = new BaseStats(400f, 12f, 5f, 40f, 0.5f, 1f);
    public static final int SEED_COUNT = 8;
    public static final float SEED_SPEED = 80f;

    private int attackCount = 0;

    public PumpkinBoss(float x, float y) {
        this(x, y, 1);
    }

    public PumpkinBoss(float x, float y, int stageNumber) {
        super(x, y, 28f, 28f, BASE_STATS, stageNumber);
    }

    @Override
    protected float getDetectionRadius() {
        return 150f;
    }

    @Override
    protected float getAttackRange() {
        return 90f;
    }

    @Override
    protected void performAttack(Player target) {
        attackCount++;
        if (attackCount % 2 == 1) {
            charge(target);
        } else if (isPhaseTwo()) {
            summonPumpkins();
        } else {
            seedRain();
        }
    }

    private void charge(Player target) {
        for (int i = 0; i < 10; i++) {
            moveTowards(target.getPosition(), 0.2f);
            if (getBounds().overlaps(target.getBounds())) {
                dealDamage(target, getStats().getDamage() * 2);
                return;
            }
        }}

    private void seedRain() {
        for (int i = 0; i < SEED_COUNT; i++) {
            Vector2 velocity = new Vector2(SEED_SPEED, 0).rotateDeg(i * 360f / SEED_COUNT);
            world.addEntity(new GhostBolt(position.x, position.y, this, velocity, getStats().getDamage()));
        }
    }

    private void summonPumpkins() {
        world.addEntity(EnemyFactory.create(EnemyType.PUMPKIN, position.x - 30, position.y));
        world.addEntity(EnemyFactory.create(EnemyType.PUMPKIN, position.x + 30, position.y));
    }
}