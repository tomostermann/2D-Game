package com.hallowedblades.entities.enemies;

/** Creates the enemies from their type (Factory pattern). The stage only asks for a type. */
public final class EnemyFactory {
    private EnemyFactory() {
    }

    /**
     * Creates an enemy.
     *
     * @param type kind of enemy
     * @param x    center x
     * @param y    center y
     * @return the new enemy
     */
    public static Enemy create(EnemyType type, float x, float y) {
        return switch (type) {
            case SKELETON -> new Skeleton(x, y);
            case GHOST -> new Ghost(x, y);
            case WOLF -> new Wolf(x, y);
            case PUMPKIN -> new ExplodingPumpkin(x, y);
            case GIANT_SPIDER -> new GiantSpider(x, y);
        };
    }
}