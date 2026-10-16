package com.hallowedblades.entities.enemies;

public final class EnemyFactory {
    private EnemyFactory() {
    }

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