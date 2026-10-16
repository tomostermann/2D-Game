package com.hallowedblades.world;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.hallowedblades.bonus.LifeSteal;
import com.hallowedblades.bonus.RunState;
import com.hallowedblades.entities.enemies.Skeleton;
import com.hallowedblades.entities.player.Player;
import com.hallowedblades.entities.player.PlayerClass;
import com.hallowedblades.entities.player.PlayerFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class StageManagerTest {
    private RunState run;
    private StageManager stageManager;

    @BeforeEach
    void setUp() {
        run = new RunState(PlayerClass.WARRIOR);
        stageManager = new StageManager(run);
    }

    @Test
    void stageOneIsNormal() {
        assertEquals(1f, stageManager.getDifficulty(), 0.01f);
        assertEquals(0, stageManager.getExtraEnemies());
    }

    @Test
    void stageTwoIsHarder() {
        run.nextStage();
        assertEquals(1.5f, stageManager.getDifficulty(), 0.01f);
        assertEquals(1, stageManager.getExtraEnemies());
    }

    @Test
    void difficultyStatsMultipliesHealthAndDamage() {
        DifficultyStats stats = new DifficultyStats(Skeleton.BASE_STATS, 1.5f);
        assertEquals(60f, stats.getMaxHealth(), 0.01f);
        assertEquals(9f, stats.getDamage(), 0.01f);
        assertEquals(5f, stats.getDefense(), 0.01f);
    }

    @Test
    void bonusesAreKeptOnNextStage() {
        Player player = PlayerFactory.create(PlayerClass.WARRIOR, 0, 0);
        run.setPlayer(player);
        player.addBonus(new LifeSteal());

        run.nextStage();

        assertEquals(2, run.getStageNumber());
        assertSame(player, run.getPlayer());
        assertEquals(1, run.getPlayer().getBonuses().size());
    }

    @Test
    void freeSpotIsKept() {
        Vector2 wanted = new Vector2(130, 100);

        Vector2 spot = StageManager.findFreeSpot(new Vector2(100, 100), wanted, 18f, bounds -> false);

        assertEquals(wanted, spot);
    }

    @Test
    void enemyInsideAnObstacleIsMovedTowardsTheCenter() {
        Rectangle rock = new Rectangle(120, 90, 32, 32);
        Vector2 center = new Vector2(100, 100);

        Vector2 spot = StageManager.findFreeSpot(center, new Vector2(130, 100), 18f, rock::overlaps);

        assertEquals(false, rock.overlaps(new Rectangle(spot.x - 9, spot.y - 9, 18, 18)));
        assertEquals(true, spot.dst(center) < 30f);
    }

    @Test
    void centerIsUsedWhenNothingIsFree() {
        Vector2 center = new Vector2(100, 100);

        Vector2 spot = StageManager.findFreeSpot(center, new Vector2(130, 100), 18f, bounds -> true);

        assertEquals(center, spot);
    }
}
