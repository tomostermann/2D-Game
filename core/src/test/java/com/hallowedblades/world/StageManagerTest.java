package com.hallowedblades.world;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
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
}