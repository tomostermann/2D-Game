package com.hallowedblades.screens;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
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

public class GameScreen extends ScreenAdapter {
    private boolean paused = false;

    private GameStage stage;
    private CameraController cameraController;
    private FitViewport viewport;
    private OrthogonalTiledMapRenderer mapRenderer;
    private ShapeRenderer shapes;
    private KeyboardMouseController input;
    private Player player;

    @Override
    public void show() {
        stage = new GameStage("maps/map.tmx", new EventBus());

        cameraController = new CameraController(stage.getWidth(), stage.getHeight());
        viewport = new FitViewport(GameConfig.VIEWPORT_WIDTH, GameConfig.VIEWPORT_HEIGHT, cameraController.getCamera());

        mapRenderer = new OrthogonalTiledMapRenderer(stage.getMap());
        shapes = new ShapeRenderer();

        input = new KeyboardMouseController(new Settings(), viewport);
        Vector2 spawn = stage.getSpawnPoint();
        player = PlayerFactory.create(PlayerClass.WARRIOR, spawn.x, spawn.y);
        player.setInput(input);
        stage.setPlayer(player);

        Vector2 camp = stage.getZoneCenter("camp1");
        stage.addEntity(new Skeleton(camp.x - 20, camp.y));
        stage.addEntity(new Skeleton(camp.x + 20, camp.y));
        stage.addEntity(new Ghost(camp.x, camp.y + 30));

        Vector2 camp2 = stage.getZoneCenter("camp2");
        stage.addEntity(new Wolf(camp2.x - 20, camp2.y));
        stage.addEntity(new Wolf(camp2.x + 20, camp2.y));

        Vector2 camp3 = stage.getZoneCenter("camp3");
        stage.addEntity(new ExplodingPumpkin(camp3.x - 20, camp3.y));
        stage.addEntity(new ExplodingPumpkin(camp3.x + 20, camp3.y));
        stage.addEntity(new Wolf(camp3.x, camp3.y + 30));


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
            } else {
                shapes.setColor(1f, 0.2f, 0.2f, 1f);
            }
            Rectangle body = entity.getBounds();
            shapes.rect(body.x, body.y, body.width, body.height);
        }
        shapes.end();
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height);
    }

    @Override
    public void dispose() {
        mapRenderer.dispose();
        stage.getMap().dispose();
        shapes.dispose();
    }
}