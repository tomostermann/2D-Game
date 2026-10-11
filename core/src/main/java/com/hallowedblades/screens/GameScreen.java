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
import com.hallowedblades.entities.player.Player;
import com.hallowedblades.entities.player.PlayerClass;
import com.hallowedblades.entities.player.PlayerFactory;
import com.hallowedblades.events.EventBus;
import com.hallowedblades.input.KeyboardMouseController;
import com.hallowedblades.settings.Settings;
import com.hallowedblades.world.CameraController;
import com.hallowedblades.world.GameStage;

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

        cameraController.follow(player.getPosition());}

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
        shapes.setColor(1f, 0.2f, 0.2f, 1f);
        Rectangle body = player.getBounds();
        shapes.rect(body.x, body.y, body.width, body.height);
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