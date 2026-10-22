package com.hallowedblades.entities.player;

import com.hallowedblades.entities.BaseStats;
import com.hallowedblades.entities.Stats;
import com.hallowedblades.skills.ChargeSkill;
import com.hallowedblades.skills.WhirlwindSkill;

/**
 * Melee class with high health and medium damage. Skills: Charge and Whirlwind.
 */
public class Warrior extends Player {

    /**
     * Base stats: high health and defense, medium damage, medium speed. Values to tune during
     * balancing.
     */
    public static final Stats BASE_STATS = new BaseStats(150f, 15f, 30f, 70f, 1.2f, 1f);

    /**
     * Creates a warrior.
     *
     * @param x x coordinate of the center
     * @param y y coordinate of the center
     */
    public Warrior(float x, float y) {
        super(x, y, HITBOX_SIZE, HITBOX_SIZE, BASE_STATS, PlayerClass.WARRIOR);
        primarySkill = new ChargeSkill();
        secondarySkill = new WhirlwindSkill();
    }
}
