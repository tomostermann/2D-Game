package com.hallowedblades.world;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.badlogic.gdx.math.Rectangle;
import com.hallowedblades.debug.DummyWorld;
import com.hallowedblades.entities.enemies.EnemyFactory;
import com.hallowedblades.entities.enemies.EnemyType;
import com.hallowedblades.entities.enemies.Enemy;
import com.hallowedblades.events.EnemyKilledEvent;
import com.hallowedblades.events.EventBus;
import org.junit.jupiter.api.Test;

class RunStatsTest {

    @Test
    void startsAtZero() {
        RunStats stats = new RunStats();
        assertEquals(0, stats.getEnemiesKilled());
        assertEquals("00:00", stats.getTimeText());
    }

    @Test
    void countsTimeAndKills() {
        RunStats stats = new RunStats();
        stats.addTime(75.5f);
        stats.addKill();
        stats.addKill();
        assertEquals("01:15", stats.getTimeText());
        assertEquals(2, stats.getEnemiesKilled());
    }

    @Test
    void deadEnemySendsEnemyKilledEvent() {
        DummyWorld world = new DummyWorld(new EventBus(), new Rectangle(0, 0, 1000, 1000));
        RunStats stats = new RunStats();
        world.getEventBus().subscribe(EnemyKilledEvent.class, event -> stats.addKill());
        Enemy skeleton = EnemyFactory.create(EnemyType.SKELETON, 100, 100);
        world.addEntity(skeleton);

        skeleton.takeDamage(10000, null);

        assertEquals(1, stats.getEnemiesKilled());
    }
}