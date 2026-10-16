package com.hallowedblades.world;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.hallowedblades.bonus.RunState;
import com.hallowedblades.entities.boss.Boss;
import com.hallowedblades.entities.boss.PumpkinBoss;
import com.hallowedblades.entities.boss.SpiderBoss;
import com.hallowedblades.entities.enemies.Enemy;
import com.hallowedblades.entities.enemies.EnemyFactory;
import com.hallowedblades.entities.enemies.EnemyType;
import com.hallowedblades.events.EventBus;
import com.hallowedblades.settings.Settings;
import java.util.function.Predicate;

public class StageManager {

    public static final float DIFFICULTY_PER_STAGE = 0.5f;
    /** Number of tries to move an enemy out of an obstacle, towards the center of its camp. */
    public static final int SPAWN_STEPS = 10;

    private RunState run;
    private Boss boss;
    private Settings settings;

    public StageManager(RunState run) {
        this(run, new Settings());
    }

    public StageManager(RunState run, Settings settings) {
        this.run = run;
        this.settings = settings;
    }

    public GameStage createStage(EventBus eventBus) {
        GameStage stage = new GameStage("maps/map.tmx", eventBus);

        EnemyType[] camp1 = {EnemyType.SKELETON, EnemyType.SKELETON, EnemyType.GHOST};
        EnemyType[] camp2 = {EnemyType.WOLF, EnemyType.WOLF, EnemyType.SKELETON, EnemyType.PUMPKIN};
        EnemyType[] camp3 = {EnemyType.WOLF, EnemyType.GHOST, EnemyType.SKELETON, EnemyType.PUMPKIN, EnemyType.PUMPKIN};
        if (run.getStageNumber() >= 2) {
            camp2 = new EnemyType[] {EnemyType.WOLF, EnemyType.WOLF, EnemyType.GIANT_SPIDER, EnemyType.PUMPKIN};
            camp3 = new EnemyType[] {EnemyType.WOLF, EnemyType.GHOST, EnemyType.GIANT_SPIDER, EnemyType.PUMPKIN, EnemyType.PUMPKIN};
        }
        addCamp(stage, "camp1", camp1);
        addCamp(stage, "camp2", camp2);
        addCamp(stage, "camp3", camp3);

        Vector2 arena = stage.getZoneCenter("boss_arena");
        boss = createBoss(arena.x, arena.y);
        makeStronger(boss);
        stage.addEntity(boss);

        return stage;
    }

    private Boss createBoss(float x, float y) {
        if (run.getStageNumber() >= 2) {
            return new SpiderBoss(x, y, run.getStageNumber());
        }
        return new PumpkinBoss(x, y, run.getStageNumber());
    }

    private void addCamp(GameStage stage, String name, EnemyType[] types) {
        Vector2 center = stage.getZoneCenter(name);
        Camp camp = new Camp(name);
        int count = types.length + getExtraEnemies();
        for (int i = 0; i < count; i++) {
            Vector2 offset = new Vector2(30, 0).rotateDeg(i * 360f / count);
            Vector2 wanted = new Vector2(center).add(offset);
            EnemyType type = types[i % types.length];
            Enemy enemy = EnemyFactory.create(type, wanted.x, wanted.y);
            Vector2 spot = findFreeSpot(center, wanted, enemy.getWidth(), stage::collidesWithMap);
            if (!spot.equals(wanted)) {
                enemy = EnemyFactory.create(type, spot.x, spot.y);
            }
            makeStronger(enemy);
            camp.addEnemy(enemy);
        }
        stage.addCamp(camp);
    }

    /**
     * Finds where to put an enemy so that it does not start inside an obstacle (it could not move
     * at all). Tries the wanted spot, then moves it step by step towards the center of the camp.
     *
     * @param center  center of the camp
     * @param wanted  spot chosen for the enemy
     * @param size    size of the enemy hitbox
     * @param blocked tells if a hitbox touches an obstacle
     * @return the first free spot, or the center of the camp if none is free
     */
    static Vector2 findFreeSpot(Vector2 center, Vector2 wanted, float size, Predicate<Rectangle> blocked) {
        for (int step = 0; step < SPAWN_STEPS; step++) {
            Vector2 spot = new Vector2(wanted).lerp(center, step / (float) SPAWN_STEPS);
            Rectangle bounds = new Rectangle(spot.x - size / 2f, spot.y - size / 2f, size, size);
            if (!blocked.test(bounds)) {
                return spot;
            }
        }
        return new Vector2(center);
    }

    private void makeStronger(Enemy enemy) {
        enemy.setStats(new DifficultyStats(enemy.getStats(), getDifficulty(), settings));
        enemy.heal(enemy.getMaxHealth());
    }

    public float getDifficulty() {
        return 1f + (run.getStageNumber() - 1) * DIFFICULTY_PER_STAGE;
    }

    public int getExtraEnemies() {
        return run.getStageNumber() - 1;
    }

    public Boss getBoss() {
        return boss;
    }
}