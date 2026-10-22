package com.hallowedblades.entities.enemies;

/** Kinds of enemies placed in the camps, used by the {@link EnemyFactory}. */
public enum EnemyType {
    /** Melee enemy, see {@link Skeleton}. */
    SKELETON,
    /** Ranged enemy, see {@link Ghost}. */
    GHOST,
    /** Jumping enemy, see {@link Wolf}. */
    WOLF,
    /** Exploding enemy, see {@link ExplodingPumpkin}. */
    PUMPKIN,
    /** Spider with webs and small spiders, see {@link GiantSpider}. */
    GIANT_SPIDER
}