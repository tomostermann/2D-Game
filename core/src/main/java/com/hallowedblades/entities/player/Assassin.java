package com.hallowedblades.entities.player;

import com.hallowedblades.entities.BaseStats;
import com.hallowedblades.entities.Stats;
import com.hallowedblades.skills.ShurikenCircleSkill;
import com.hallowedblades.skills.ShurikenSkill;

/**
 * Fast and fragile melee class with high damage. Skills: Shurikens and Shuriken circle.
 */
public class Assassin extends Player {

    /**
     * Base stats: low health and defense, high damage, high speed. Values to tune during
     * balancing.
     */
    public static final Stats BASE_STATS = new BaseStats(90f, 18f, 10f, 90f, 1.6f, 1f);

    /**
     * Creates an assassin.
     *
     * @param x x coordinate of the center
     * @param y y coordinate of the center
     */
    public Assassin(float x, float y) {
        super(x, y, HITBOX_SIZE, HITBOX_SIZE, BASE_STATS, PlayerClass.ASSASSIN);
        primarySkill = new ShurikenSkill();
        secondarySkill = new ShurikenCircleSkill();
    }
}
