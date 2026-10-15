package com.hallowedblades.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.hallowedblades.engine.GameConfig;
import com.hallowedblades.entities.Entity;
import com.hallowedblades.entities.enemies.Ghost;
import com.hallowedblades.entities.enemies.Skeleton;
import com.hallowedblades.entities.player.Player;
import com.hallowedblades.entities.player.PlayerClass;
import com.hallowedblades.entities.player.PlayerFactory;
import com.hallowedblades.entities.projectiles.GhostBolt;
import com.hallowedblades.events.EventBus;
import com.hallowedblades.input.KeyboardMouseController;
import com.hallowedblades.settings.Settings;
import com.hallowedblades.world.CameraController;
import com.hallowedblades.world.GameStage;
import com.hallowedblades.entities.enemies.ExplodingPumpkin;
import com.hallowedblades.entities.enemies.Wolf;
import com.hallowedblades.entities.enemies.EnemyFactory;
import com.hallowedblades.entities.enemies.EnemyType;
import com.hallowedblades.events.CampClearedEvent;
import com.hallowedblades.world.Camp;
import com.hallowedblades.ui.Hud;
import com.hallowedblades.entities.boss.PumpkinBoss;
import com.hallowedblades.events.BossKilledEvent;

public class GameScreen extends ScreenAdapter {
    private boolean paused = false;

    private GameStage stage;
    private CameraController cameraController;
    private FitViewport viewport;
    private OrthogonalTiledMapRenderer mapRenderer;
    private ShapeRenderer shapes;
    private KeyboardMouseController input;
    private Player player;
    private SpriteBatch batch;
    private BitmapFont font;
    private Hud hud;
    private PumpkinBoss boss;

    @Override
    public void show() {
        stage = new GameStage("maps/map.tmx", new EventBus());

        cameraController = new CameraController(stage.getWidth(), stage.getHeight());
        viewport = new FitViewport(GameConfig.VIEWPORT_WIDTH, GameConfig.VIEWPORT_HEIGHT,
                cameraController.getCamera());

        mapRenderer = new OrthogonalTiledMapRenderer(stage.getMap());
        shapes = new ShapeRenderer();

        input = new KeyboardMouseController(new Settings(), viewport);
        Vector2 spawn = stage.getSpawnPoint();
        player = PlayerFactory.create(PlayerClass.WARRIOR, spawn.x, spawn.y);
        player.setInput(input);
        stage.setPlayer(player);

        Vector2 c1 = stage.getZoneCenter("camp1");
        Camp camp1 = new Camp("camp1");
        camp1.addEnemy(EnemyFactory.create(EnemyType.SKELETON, c1.x - 20, c1.y));
        camp1.addEnemy(EnemyFactory.create(EnemyType.SKELETON, c1.x + 20, c1.y));
        camp1.addEnemy(EnemyFactory.create(EnemyType.GHOST, c1.x, c1.y + 30));
        stage.addCamp(camp1);

        Vector2 c2 = stage.getZoneCenter("camp2");
        Camp camp2 = new Camp("camp2");
        camp2.addEnemy(EnemyFactory.create(EnemyType.WOLF, c2.x - 20, c2.y));
        camp2.addEnemy(EnemyFactory.create(EnemyType.WOLF, c2.x + 20, c2.y));
        camp2.addEnemy(EnemyFactory.create(EnemyType.SKELETON, c2.x, c2.y - 30));
        camp2.addEnemy(EnemyFactory.create(EnemyType.PUMPKIN, c2.x, c2.y + 30));
        stage.addCamp(camp2);

        Vector2 c3 = stage.getZoneCenter("camp3");
        Camp camp3 = new Camp("camp3");
        camp3.addEnemy(EnemyFactory.create(EnemyType.WOLF, c3.x - 30, c3.y));
        camp3.addEnemy(EnemyFactory.create(EnemyType.GHOST, c3.x + 30, c3.y));
        camp3.addEnemy(EnemyFactory.create(EnemyType.SKELETON, c3.x, c3.y - 30));
        camp3.addEnemy(EnemyFactory.create(EnemyType.PUMPKIN, c3.x - 20, c3.y + 30));
        camp3.addEnemy(EnemyFactory.create(EnemyType.PUMPKIN, c3.x + 20, c3.y + 30));
        stage.addCamp(camp3);

        Vector2 arena = stage.getZoneCenter("boss_arena");
        boss = new PumpkinBoss(arena.x, arena.y);
        stage.addEntity(boss);

        stage.getEventBus().subscribe(CampClearedEvent.class, event -> Gdx.app.log("GameScreen",
                "Camp vaincu : " + event.campsCleared() + "/" + event.totalCamps()));
        stage.getEventBus().subscribe(BossKilledEvent.class,
                event -> Gdx.app.log("GameScreen", "Boss vaincu !"));


        batch = new SpriteBatch();
        font = new BitmapFont();
        hud = new Hud(player, stage.getEventBus(), stage.getCamps().size());

        cameraController.follow(player.getPosition());
    }

    @Override
    public void render(float delta) {
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            paused = !paused;
            Gdx.app.log("GameScreen", "Pause:" + paused);
        }

        if (!paused) {
            update(delta);
        }

        draw();
    }

    private void update(float delta) {
        input.update();
        stage.update(delta);
        cameraController.follow(player.getPosition());
    }

    private void draw() {
        ScreenUtils.clear(0.1f, 0.05f, 0.15f, 1f);
        viewport.apply();

        mapRenderer.setView(cameraController.getCamera());
        mapRenderer.render();

        shapes.setProjectionMatrix(cameraController.getCamera().combined);
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        for (Entity entity : stage.getEntities()) {
            if (entity instanceof Skeleton) {
                shapes.setColor(0.9f, 0.9f, 0.9f, 1f);
            } else if (entity instanceof Ghost) {
                shapes.setColor(0.5f, 0.8f, 1f, 1f);
            } else if (entity instanceof GhostBolt) {
                shapes.setColor(0.7f, 0.3f, 1f, 1f);
            } else if (entity instanceof Wolf) {
                shapes.setColor(0.5f, 0.5f, 0.5f, 1f);
            } else if (entity instanceof ExplodingPumpkin) {
                shapes.setColor(1f, 0.55f, 0f, 1f);
            } else if (entity instanceof PumpkinBoss) {
                shapes.setColor(0.8f, 0.3f, 0f, 1f);
            } else {
                shapes.setColor(1f, 0.2f, 0.2f, 1f);
            }
            Rectangle body = entity.getBounds();
            shapes.rect(body.x, body.y, body.width, body.height);
        }
        if (!stage.getBossGate().isOpen()) {
            Rectangle gate = stage.getBossGate().getBounds();
            shapes.setColor(0.6f, 0.1f, 0.1f, 1f);
            shapes.rect(gate.x, gate.y, gate.width, gate.height);
        }
        drawBossHealth();
        shapes.end();

        hud.draw(batch, shapes, font);
    }

    private void drawBossHealth() {
        if (boss.isDead()) {
            return;
        }
        float x = cameraController.getCamera().position.x - 100;
        float y = cameraController.getCamera().position.y + 75;
        float ratio = boss.getHealth() / boss.getMaxHealth();

        shapes.setColor(0.2f, 0.2f, 0.2f, 1f);
        shapes.rect(x, y, 200, 6);
        shapes.setColor(1f, 0.5f, 0f, 1f);
        shapes.rect(x, y, 200 * ratio, 6);
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height);
        hud.resize(width, height);
    }

    @Override
    public void dispose() {
        mapRenderer.dispose();
        stage.getMap().dispose();
        shapes.dispose();
        batch.dispose();
        font.dispose();
    }
}
