package com.hallowedblades.entities.enemies;
import com.hallowedblades.entities.BaseStats;
import com.hallowedblades.entities.Stats;

/** Basic melee enemy. */
public class Skeleton extends Enemy {

    /** Base stats of the skeleton. */
    public static final Stats BASE_STATS = new BaseStats(40f, 6f, 5f, 55f, 1f, 1f);

    /**
     * Creates a skeleton.
     *
     * @param x center x
     * @param y center y
     */
    public Skeleton(float x, float y) {
        super(x, y, 14f, 14f, BASE_STATS);}
}