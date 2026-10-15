package com.hallowedblades.entities.enemies;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.badlogic.gdx.math.Rectangle;
import com.hallowedblades.debug.DummyWorld;
import com.hallowedblades.entities.player.Player;
import com.hallowedblades.entities.player.PlayerClass;
import com.hallowedblades.entities.player.PlayerFactory;
import com.hallowedblades.events.EventBus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class NewEnemiesTest {

    private DummyWorld world;
    private Player player;

    @BeforeEach
    void setUp() {
        world = new DummyWorld(new EventBus(), new Rectangle(0, 0, 1000, 1000));
        player = PlayerFactory.create(PlayerClass.WARRIOR, 500, 500);
        world.setPlayer(player);
    }

    @Test
    void wolfJumpsOnPlayerAndBites() {
        Wolf wolf = new Wolf(460, 500);
        world.addEntity(wolf);
        float healthBefore = player.getHealth();

        wolf.update(0.1f);
        wolf.update(0.1f);
        wolf.update(0.1f);

        assertEquals(500, wolf.getPosition().x, 0.01f);
        assertTrue(player.getHealth() < healthBefore);
    }

    @Test
    void pumpkinExplodesAndDisappears() {
        ExplodingPumpkin pumpkin = new ExplodingPumpkin(490, 500);
        world.addEntity(pumpkin);
        float healthBefore = player.getHealth();

        pumpkin.update(0.1f);
        pumpkin.update(0.1f);
        pumpkin.update(0.1f);

        assertTrue(pumpkin.isRemoved());
        assertTrue(player.getHealth() < healthBefore);
    }
}