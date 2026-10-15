package com.hallowedblades.entities.boss;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import com.badlogic.gdx.math.Rectangle;
import com.hallowedblades.debug.DummyWorld;
import com.hallowedblades.entities.Entity;
import com.hallowedblades.entities.enemies.ExplodingPumpkin;
import com.hallowedblades.entities.player.Player;
import com.hallowedblades.entities.player.PlayerClass;
import com.hallowedblades.entities.player.PlayerFactory;
import com.hallowedblades.entities.projectiles.GhostBolt;
import com.hallowedblades.events.BossKilledEvent;
import com.hallowedblades.events.EventBus;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class PumpkinBossTest {

    private DummyWorld world;
    private Player player;
    private PumpkinBoss boss;

    @BeforeEach
    void setUp() {
        world = new DummyWorld(new EventBus(), new Rectangle(0, 0, 1000, 1000));
        player = PlayerFactory.create(PlayerClass.WARRIOR, 500, 500);
        world.setPlayer(player);
        boss = new PumpkinBoss(100, 100);
        world.addEntity(boss);
    }

    private int count(Class<?> type) {
        world.update(0f);
        int total = 0;
        for (Entity entity : world.getEntities()) {
            if (type.isInstance(entity)) {
                total++;
            }
        }
        return total;
    }

    @Test
    void startsInPhaseOne() {
        assertFalse(boss.isPhaseTwo());
    }

    @Test
    void goesToPhaseTwoUnderHalfHealth() {
        boss.takeDamage(250, null);
        assertTrue(boss.isPhaseTwo());
    }

    @Test
    void attacksTwiceFasterInPhaseTwo() {
        assertEquals(2f, boss.getAttackDelay(), 0.01f);
        boss.takeDamage(250, null);
        assertEquals(1f, boss.getAttackDelay(), 0.01f);
    }

    @Test
    void phaseOneThrowsEightSeeds() {
        boss.performAttack(player);
        boss.performAttack(player);
        assertEquals(8, count(GhostBolt.class));
    }

    @Test
    void phaseTwoSummonsTwoPumpkins() {
        boss.takeDamage(250, null);
        boss.performAttack(player);
        boss.performAttack(player);
        assertEquals(2, count(ExplodingPumpkin.class));
    }

    @Test
    void deathSendsBossKilledEvent() {
        List<BossKilledEvent> events = new ArrayList<>();
        world.getEventBus().subscribe(BossKilledEvent.class, event -> events.add(event));

        boss.takeDamage(10000, null);

        assertEquals(1, events.size());
        assertEquals(1, events.get(0).stageNumber());
    }
}