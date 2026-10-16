package com.hallowedblades.entities.boss;
import com.badlogic.gdx.math.Vector2;
import com.hallowedblades.entities.BaseStats;
import com.hallowedblades.entities.Stats;
import com.hallowedblades.entities.player.Player;
import com.hallowedblades.entities.projectiles.GhostBolt;

public class PumpkinBoss extends Boss {
    public static final Stats BASE_STATS = new BaseStats(400f, 12f, 5f, 40f, 0.5f, 1f);
    public static final int SEED_COUNT = 8;
    public static final int SEED_COUNT_PHASE_TWO = 16;
    public static final float SEED_SPEED = 80f;
    public static final float WIND_UP_TIME = 0.8f;
    public static final float CHARGE_TIME = 0.7f;
    public static final float CHARGE_SPEED = 140f;

    private int attackCount = 0;
    private Vector2 chargeDirection = new Vector2();
    private float windUpTimer = 0f;
    private float chargeTimer = 0f;
    private boolean hasHit = false;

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
    protected void updateBehavior(float delta) {
        if (windUpTimer > 0) {
            windUpTimer -= delta;
            if (windUpTimer <= 0) {
                chargeTimer = CHARGE_TIME;
            }
            return;
        }
        if (chargeTimer > 0) {
            charge(delta);
            chargeTimer -= delta;
            return;
        }
        super.updateBehavior(delta);
    }

    @Override
    protected void performAttack(Player target) {
        attackCount++;
        if (attackCount % 2 == 1) {
            prepareCharge(target);
        } else if (isPhaseTwo()) {
            seedRain(SEED_COUNT_PHASE_TWO);
        } else {
            seedRain(SEED_COUNT);
        }
    }

    private void prepareCharge(Player target) {
        chargeDirection.set(target.getPosition()).sub(position).nor();
        windUpTimer = WIND_UP_TIME;
        hasHit = false;
    }

    private void charge(float delta) {
        Vector2 destination = new Vector2(chargeDirection).scl(1000).add(position);
        moveTowards(destination, delta);
        Player target = getTarget();
        if (!hasHit && target != null && getBounds().overlaps(target.getBounds())) {
            dealDamage(target, getStats().getDamage() * 2);
            hasHit = true;
        }}

    @Override
    public float getEffectiveMoveSpeed() {
        if (chargeTimer > 0) {
            return CHARGE_SPEED;
        }
        return super.getEffectiveMoveSpeed();
    }

    public boolean isPreparingCharge() {
        return windUpTimer > 0;
    }

    public boolean isCharging() {
        return chargeTimer > 0;
    }

    private void seedRain(int count) {
        for (int i = 0; i < count; i++) {
            Vector2 velocity = new Vector2(SEED_SPEED, 0).rotateDeg(i * 360f / count);
            world.addEntity(new GhostBolt(position.x, position.y, this, velocity, getStats().getDamage()));
        }
    }
}