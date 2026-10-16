package com.hallowedblades.entities.enemies;
import com.hallowedblades.entities.BaseStats;
import com.hallowedblades.entities.Stats;
import com.hallowedblades.entities.player.Player;

/** Fast enemy that jumps on the player from a distance. */
public class Wolf extends Enemy {
    /** Base stats of the wolf. */
    public static final Stats BASE_STATS = new BaseStats(35f, 8f, 2f, 70f, 0.5f, 1f);

    /**
     * Creates a wolf.
     *
     * @param x center x
     * @param y center y
     */
    public Wolf(float x, float y) {
        super(x, y, 14f, 14f, BASE_STATS);}

    
    
    @Override
    protected float getDetectionRadius() {
        return 100f;
    }

    @Override
    protected float getAttackRange() {
        return 50f;
    }

    @Override
    protected void performAttack(Player target) {
        position.set(target.getPosition());
        dealDamage(target, getStats().getDamage());

        
    }
}