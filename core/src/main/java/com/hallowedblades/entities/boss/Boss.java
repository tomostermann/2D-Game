package com.hallowedblades.entities.boss;

import com.hallowedblades.engine.GameConfig;
import com.hallowedblades.entities.GameCharacter;
import com.hallowedblades.entities.Stats;
import com.hallowedblades.entities.enemies.Enemy;
import com.hallowedblades.events.BossKilledEvent;

/**
 * Boss at the end of a stage. Under half health it enters phase 2 and attacks twice as fast. Its
 * death publishes a {@link BossKilledEvent}.
 */
public abstract class Boss extends Enemy {
    /** Health ratio under which phase 2 starts. */
    public static final float PHASE_TWO_LIMIT = 0.5f;
    private int stageNumber;

    /**
     * Creates a boss.
     *
     * @param x           center x
     * @param y           center y
     * @param width       hitbox width
     * @param height      hitbox height
     * @param stats       base stats
     * @param stageNumber stage of the boss
     */
    protected Boss(float x, float y, float width, float height, Stats stats, int stageNumber) {
        super(x, y, width, height, stats);
        this.stageNumber = stageNumber;
    }

    /**
     * Tells if the boss is in phase 2.
     *
     * @return true under half health
     */
    public boolean isPhaseTwo() {
        return getHealth() < getMaxHealth() * PHASE_TWO_LIMIT;}

    
    
    @Override
    protected float getAttackDelay() {
        if (isPhaseTwo()) {
            return super.getAttackDelay() / 2;
        }
        return super.getAttackDelay();
    }

    @Override
    protected void onDeath(GameCharacter killer) {
        if (world != null) {
            world.getEventBus().publish(new BossKilledEvent(stageNumber, stageNumber >= GameConfig.TOTAL_STAGES));
        }
        super.onDeath(killer);
    }
}