package com.hallowedblades.world;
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

public class StageManager {

    public static final float DIFFICULTY_PER_STAGE = 0.5f;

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
            Enemy enemy = EnemyFactory.create(types[i % types.length], center.x + offset.x, center.y + offset.y);
            makeStronger(enemy);
            camp.addEnemy(enemy);
        }
        stage.addCamp(camp);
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