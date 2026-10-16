package com.hallowedblades.entities.boss;

import com.badlogic.gdx.math.Rectangle;
import com.hallowedblades.debug.DummyWorld;
import com.hallowedblades.entities.player.Player;
import com.hallowedblades.entities.player.Warrior;
import com.hallowedblades.events.BossKilledEvent;
import com.hallowedblades.events.EventBus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SpiderBossTest {

    private static final float FRAME = 1f / 60f;

    private EventBus bus;
    private DummyWorld world;
    private Player player;
    private SpiderBoss boss;

    @BeforeEach
    void setUp() {
        bus = new EventBus();
        world = new DummyWorld(bus, new Rectangle(0, 0, 1000, 1000));
        player = new Warrior(500, 500);
        world.setPlayer(player);
        boss = new SpiderBoss(600, 500, 2);
        world.addEntity(boss);
        world.update(0f);
    }

    private void play(float seconds) {
        for (int i = 0; i < Math.round(seconds / FRAME); i++) {
            world.update(FRAME);
        }
    }

    @Test
    void seesThePlayerFromFar() {
        assertTrue(boss.canSeeTarget());
        assertFalse(boss.isTargetInAttackRange());
    }

    @Test
    void dropsWebsWhileFighting() {
        play(4.5f);

        assertTrue(boss.getPowers().getWebsDropped() >= 1);
    }

    @Test
    void comesToBiteThePlayer() {
        play(5f);

        assertTrue(player.getHealth() < player.getMaxHealth());
    }

    @Test
    void phaseTwoUnderHalfHealth() {
        assertFalse(boss.isPhaseTwo());

        boss.takeDamage(boss.getMaxHealth() * 0.6f, player);

        assertTrue(boss.isPhaseTwo());
    }

    @Test
    void deathSendsBossKilledWithItsStage() {
        List<BossKilledEvent> events = new ArrayList<>();
        bus.subscribe(BossKilledEvent.class, events::add);

        boss.takeDamage(boss.getMaxHealth() * 100, player);

        assertEquals(1, events.size());
        assertEquals(2, events.get(0).stageNumber());
    }
}
