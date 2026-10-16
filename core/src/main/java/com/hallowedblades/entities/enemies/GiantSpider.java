package com.hallowedblades.entities.enemies;
import com.hallowedblades.entities.BaseStats;
import com.hallowedblades.entities.Stats;

public class GiantSpider extends Enemy {

    public static final Stats BASE_STATS = new BaseStats(60f, 7f, 3f, 45f, 0.8f, 1f);

    private SpiderPowers powers = new SpiderPowers(6f, 8f, 3);

    public GiantSpider(float x, float y) {
        super(x, y, 18f, 18f, BASE_STATS);
    }

    @Override
    protected float getDetectionRadius() {
        return 100f;
    }

    @Override
    protected void updateBehavior(float delta) {
        super.updateBehavior(delta);
        powers.update(this, delta);
    }
}