package com.hallowedblades.world;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.hallowedblades.debug.DummyEnemy;
import com.hallowedblades.debug.DummyPlayer;
import com.hallowedblades.debug.DummyWorld;
import com.hallowedblades.entities.Team;
import com.hallowedblades.events.EventBus;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DummyWorldTest {

    private DummyWorld newWorld() {
        DummyWorld world = new DummyWorld(new EventBus(), new Rectangle(0, 0, 200, 200));
        world.setPlayer(new DummyPlayer(100, 100));
        world.addEntity(new DummyEnemy(130, 100));
        world.addEntity(new DummyEnemy(180, 180));
        return world;
    }

    @Test
    void findsOnlyTargetsOfTheRequestedTeamInRadius() {
        DummyWorld world = newWorld();

        assertEquals(1, world.findTargetsInRadius(new Vector2(100, 100), 30f, Team.ENEMY).size());
        assertEquals(1, world.findTargetsInRadius(new Vector2(100, 100), 30f, Team.PLAYER).size());
    }

    @Test
    void findsTargetsInArea() {
        DummyWorld world = newWorld();

        assertEquals(2, world.findTargetsInArea(new Rectangle(120, 90, 80, 100), Team.ENEMY).size());
    }

    @Test
    void deadEnemiesAreRemovedAndNotFound() {
        DummyWorld world = newWorld();
        world.update(0f);
        DummyEnemy target = (DummyEnemy) world.findTargetsInRadius(new Vector2(130, 100), 1f, Team.ENEMY).get(0);

        target.takeDamage(1000f, null);
        world.update(0f);

        assertTrue(world.findTargetsInRadius(new Vector2(130, 100), 1f, Team.ENEMY).isEmpty());
        assertFalse(world.getEntities().contains(target));
    }

    @Test
    void mapLimitsCollide() {
        DummyWorld world = newWorld();

        assertFalse(world.collidesWithMap(new Rectangle(10, 10, 16, 16)));
        assertTrue(world.collidesWithMap(new Rectangle(-5, 10, 16, 16)));
    }
}
