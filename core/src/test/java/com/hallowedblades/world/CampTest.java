package com.hallowedblades.world;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;
import com.hallowedblades.entities.enemies.Enemy;
import com.hallowedblades.entities.enemies.EnemyFactory;
import com.hallowedblades.entities.enemies.EnemyType;
import com.hallowedblades.entities.enemies.Wolf;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CampTest {
    private Camp camp;
    private Enemy skeleton;
    private Enemy wolf;

    @BeforeEach
    void setUp() {
        camp = new Camp("camp1");
        skeleton = EnemyFactory.create(EnemyType.SKELETON, 0, 0);
        wolf = EnemyFactory.create(EnemyType.WOLF, 10, 0);
        camp.addEnemy(skeleton);
        camp.addEnemy(wolf);
    }

    @Test
    void notClearedWhileEnemiesAreAlive() {
        assertFalse(camp.justCleared());
    }

    @Test
    void notClearedIfOneEnemyIsAlive() {
        skeleton.takeDamage(1000, null);
        assertFalse(camp.justCleared());
    }

    @Test
    void clearedWhenAllEnemiesAreDead() {
        skeleton.takeDamage(1000, null);
        wolf.takeDamage(1000, null);
        assertTrue(camp.justCleared());
        assertTrue(camp.isCleared());
    }

    @Test
    void clearedOnlyOnce() {
        skeleton.takeDamage(1000, null);
        wolf.takeDamage(1000, null);
        camp.justCleared();
        assertFalse(camp.justCleared());
    }

    @Test
    void explodedPumpkinCountsAsGone() {
        Enemy pumpkin = EnemyFactory.create(EnemyType.PUMPKIN, 20, 0);
        camp.addEnemy(pumpkin);
        skeleton.takeDamage(1000, null);
        wolf.takeDamage(1000, null);
        assertFalse(camp.justCleared());

        pumpkin.markForRemoval();

        assertTrue(camp.justCleared());
    }

    @Test
    void factoryCreatesTheRightEnemy() {
        assertInstanceOf(Wolf.class, EnemyFactory.create(EnemyType.WOLF, 0, 0));
    }
}