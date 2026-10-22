package com.hallowedblades.entities.boss;

import com.hallowedblades.entities.BaseStats;
import com.hallowedblades.entities.Stats;
import com.hallowedblades.entities.enemies.SpiderPowers;

/** Boss of the last stage, with the powers of the spiders ({@link SpiderPowers}). */
public class SpiderBoss extends Boss {
    /** Base stats of the Spider boss. */
    public static final Stats BASE_STATS = new BaseStats(300f, 8f, 5f, 35f, 0.8f, 1f);

    private SpiderPowers powers = new SpiderPowers(4f, 5f, 8);

    /**
     * Creates the Spider boss.
     *
     * @param x           center x
     * @param y           center y
     * @param stageNumber stage of the boss
     */
    public SpiderBoss(float x, float y, int stageNumber) {
        super(x, y, 30f, 30f, BASE_STATS, stageNumber);
    }

    @Override
    protected float getDetectionRadius() {
        return 150f;
    }

    @Override
    protected float getAttackRange() {
        return 22f;
    }

    @Override
    protected void updateBehavior(float delta) {
        super.updateBehavior(delta);
        powers.update(this, delta);
    }

    /**
     * Returns the powers of the boss.
     *
     * @return the powers
     */
    public SpiderPowers getPowers() {
        return powers;
    }
}