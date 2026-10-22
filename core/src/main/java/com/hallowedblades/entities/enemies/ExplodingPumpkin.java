package com.hallowedblades.entities.enemies;
import com.hallowedblades.entities.BaseStats;
import com.hallowedblades.entities.GameCharacter;
import com.hallowedblades.entities.Stats;
import com.hallowedblades.entities.Team;
import com.hallowedblades.entities.player.Player;

/** Slow pumpkin that explodes when it reaches the player, then disappears. */
public class ExplodingPumpkin extends Enemy {
    /** Base stats of the pumpkin. */
    public static final Stats BASE_STATS = new BaseStats(25f, 20f, 0f, 25f, 1f, 1f);
    
    /** Radius of the explosion. */
    public static final float EXPLOSION_RADIUS = 40f;

    /**
     * Creates a pumpkin.
     *
     * @param x center x
     * @param y center y
     */
    public ExplodingPumpkin(float x, float y) {
        super(x, y, 14f, 14f, BASE_STATS);
    }

    @Override
    protected void performAttack(Player target) {
        for (GameCharacter character : world.findTargetsInRadius(position, EXPLOSION_RADIUS, Team.PLAYER)) {
            dealDamage(character, getStats().getDamage());
        }
        markForRemoval();
    }
}