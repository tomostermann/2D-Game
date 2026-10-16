package com.hallowedblades.entities.enemies;

import com.badlogic.gdx.math.Rectangle;
import com.hallowedblades.debug.DummyWorld;
import com.hallowedblades.entities.Entity;
import com.hallowedblades.entities.player.Player;
import com.hallowedblades.entities.player.Warrior;
import com.hallowedblades.entities.projectiles.GhostBolt;
import com.hallowedblades.events.EventBus;
import com.hallowedblades.world.Web;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GhostAndSpiderTest {

    private static final float FRAME = 1f / 60f;

    private DummyWorld world;
    private Player player;

    @BeforeEach
    void setUp() {
        world = new DummyWorld(new EventBus(), new Rectangle(0, 0, 1000, 1000));
        player = new Warrior(500, 500);
        world.setPlayer(player);
    }

    private void play(float seconds) {
        for (int i = 0; i < Math.round(seconds / FRAME); i++) {
            world.update(FRAME);
        }
    }

    private boolean contains(Class<?> type) {
        for (Entity entity : world.getEntities()) {
            if (type.isInstance(entity)) {
                return true;
            }
        }
        return false;
    }

    @Test
    void factoryCreatesGhostsAndGiantSpiders() {
        assertInstanceOf(Ghost.class, EnemyFactory.create(EnemyType.GHOST, 0, 0));
        assertInstanceOf(GiantSpider.class, EnemyFactory.create(EnemyType.GIANT_SPIDER, 0, 0));
    }

    @Test
    void ghostSeesFurtherThanASkeleton() {
        Ghost ghost = new Ghost(600, 500);
        Skeleton skeleton = new Skeleton(600, 500);
        world.addEntity(ghost);
        world.addEntity(skeleton);
        world.update(0f);

        assertTrue(ghost.canSeeTarget());
        assertFalse(skeleton.canSeeTarget());
    }

    @Test
    void ghostShootsBoltsThatHurtThePlayerFromAfar() {
        Ghost ghost = new Ghost(560, 500);
        world.addEntity(ghost);
        world.update(0f);
        assertTrue(ghost.isTargetInAttackRange());

        play(0.1f);
        assertTrue(contains(GhostBolt.class));

        play(2f);
        assertTrue(player.getHealth() < player.getMaxHealth());
    }

    @Test
    void giantSpiderDropsWebsAndSmallSpiders() {
        world.addEntity(new GiantSpider(560, 500));

        play(8.5f);

        assertTrue(contains(Web.class));
        assertTrue(contains(SmallSpider.class) || player.getHealth() < player.getMaxHealth());
    }

    @Test
    void giantSpiderDoesNothingWhenThePlayerIsFar() {
        world.addEntity(new GiantSpider(100, 100));

        play(9f);

        assertFalse(contains(Web.class));
        assertFalse(contains(SmallSpider.class));
    }
}
