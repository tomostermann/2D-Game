package com.hallowedblades.entities.boss;

import com.hallowedblades.engine.GameConfig;
import com.hallowedblades.entities.GameCharacter;
import com.hallowedblades.entities.Stats;
import com.hallowedblades.entities.enemies.Enemy;
import com.hallowedblades.events.BossKilledEvent;

public abstract class Boss extends Enemy {
    public static final float PHASE_TWO_LIMIT = 0.5f;
    private int stageNumber;

    protected Boss(float x, float y, float width, float height, Stats stats, int stageNumber) {
        super(x, y, width, height, stats);
        this.stageNumber = stageNumber;
    }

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