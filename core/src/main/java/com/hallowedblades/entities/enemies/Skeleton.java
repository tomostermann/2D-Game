package com.hallowedblades.entities.enemies;
import com.hallowedblades.entities.BaseStats;
import com.hallowedblades.entities.Stats;

public class Skeleton extends Enemy {

    public static final Stats BASE_STATS = new BaseStats(40f, 6f, 5f, 55f, 1f, 1f);

    public Skeleton(float x, float y) {
        super(x, y, 14f, 14f, BASE_STATS);}
}