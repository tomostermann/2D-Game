package com.hallowedblades.entities.enemies;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import com.badlogic.gdx.math.Rectangle;
import com.hallowedblades.debug.DummyWorld;
import com.hallowedblades.entities.Entity;
import com.hallowedblades.entities.effects.StatusEffectType;
import com.hallowedblades.entities.player.Player;
import com.hallowedblades.entities.player.PlayerClass;
import com.hallowedblades.entities.player.PlayerFactory;
import com.hallowedblades.events.EventBus;
import com.hallowedblades.world.Web;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class SpiderTest {

    private DummyWorld world;
    private Player player;

    @BeforeEach
    void setUp() {
        world = new DummyWorld(new EventBus(), new Rectangle(0, 0, 1000, 1000));
        player = PlayerFactory.create(PlayerClass.WARRIOR, 110, 100);
        world.setPlayer(player);
    }

    private int countWebs() {
        world.update(0f);
        int total = 0;
        for (Entity entity : world.getEntities()) {
            if (entity instanceof Web) {
                total++;
            }
        }
        return total;
    }

    @Test
    void smallSpiderWaitsBeforeExploding() {
        SmallSpider spider = new SmallSpider(100, 100);
        world.addEntity(spider);

        for (int i = 0; i < 7; i++) {
            spider.update(0.25f);
        }

        assertFalse(spider.isRemoved());
    }

    @Test
    void smallSpiderExplodesAfterTwoSeconds() {
        SmallSpider spider = new SmallSpider(100, 100);
        world.addEntity(spider);
        float healthBefore = player.getHealth();

        for (int i = 0; i < 8; i++) {
            spider.update(0.25f);
        }

        assertTrue(spider.isRemoved());
        assertTrue(player.getHealth() < healthBefore);
    }

    @Test
    void webSlowsThePlayer() {
        world.addEntity(new Web(110, 100));
        world.update(0f);
        assertTrue(player.hasEffect(StatusEffectType.SLOW));
    }

    @Test
    void spiderPowersDropAWebOnThePlayer() {
        Skeleton owner = new Skeleton(150, 100);
        world.addEntity(owner);
        SpiderPowers powers = new SpiderPowers(1f, 100f, 3);

        powers.update(owner, 1f);

        assertEquals(1, countWebs());
    }

    @Test
    void websAreLimited() {
        Skeleton owner = new Skeleton(150, 100);
        world.addEntity(owner);
        SpiderPowers powers = new SpiderPowers(1f, 100f, 3);

        for (int i = 0; i < 10; i++) {
            powers.update(owner, 1f);
        }

        assertEquals(3, powers.getWebsDropped());
        assertEquals(3, countWebs());
    }
}