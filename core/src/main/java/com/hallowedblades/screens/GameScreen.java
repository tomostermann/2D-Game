package com.hallowedblades.screens;

import com.badlogic.gdx.Game;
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
import com.hallowedblades.engine.GameAssets;
import com.hallowedblades.engine.GameConfig;
import com.hallowedblades.entities.player.Player;
import com.hallowedblades.entities.player.PlayerClass;
import com.hallowedblades.entities.player.PlayerFactory;
import com.hallowedblades.events.EventBus;
import com.hallowedblades.input.AutoInputController;
import com.hallowedblades.settings.Settings;
import com.hallowedblades.world.CameraController;
import com.hallowedblades.world.GameStage;
import com.hallowedblades.events.CampClearedEvent;
import com.hallowedblades.ui.EntityRenderer;
import com.hallowedblades.ui.Hud;
import com.hallowedblades.events.BossKilledEvent;
import com.hallowedblades.bonus.RunState;
import com.hallowedblades.world.StageManager;
import com.hallowedblades.events.EnemyKilledEvent;
import com.hallowedblades.events.PlayerDiedEvent;
import com.hallowedblades.input.GameAction;
import com.hallowedblades.world.RunStats;
import com.hallowedblades.bonus.BonusFactory;
import com.hallowedblades.HallowedBlades;
import com.hallowedblades.engine.ScreenType;
import com.hallowedblades.bonus.Bonus;
import com.hallowedblades.world.RunResult;
import java.util.ArrayList;
import java.util.List;

import java.util.Random;
import com.hallowedblades.entities.boss.Boss;
import com.hallowedblades.ui.OptionsMenu;

/**
 * Screen of a run: the stage, the player, the HUD, and the pause, bonus and options overlays. The
 * run goes from stage to stage until the last boss dies or the player dies.
 */
public class GameScreen extends ScreenAdapter {
    /** Enables the debug keys (kill the boss, die, skip a stage). */
    public static final boolean DEBUG = true;

    private PauseOverlay pauseMenu;
    private boolean disposed;
    private OptionsMenu options;
    private boolean optionsOpen = false;

    private GameStage stage;
    private CameraController cameraController;
    private FitViewport viewport;
    private OrthogonalTiledMapRenderer mapRenderer;
    private ShapeRenderer shapes;
    private AutoInputController input;
    private Player player;
    private SpriteBatch batch;
    private BitmapFont font;
    private GameAssets assets;
    private EntityRenderer entityRenderer;
    private Hud hud;
    private Boss boss;

    private RunState run;
    private StageManager stageManager;
    private boolean nextStageReady = false;

    private Settings settings;
    private RunStats stats;
    private String endTitle = null;
    private boolean victory;
    private BonusFactory bonusFactory;
    private BonusChoiceOverlay bonusChoice;

    private final PlayerClass playerClass;

    /** Creates a run with the warrior. */
    public GameScreen() {
        this(PlayerClass.WARRIOR);
    }

    /**
     * Creates a run.
     *
     * @param playerClass class chosen by the player
     */
    public GameScreen(PlayerClass playerClass) {
        this.playerClass = playerClass;
    }

    @Override
    public void show() {
        settings = findSettings();
        run = new RunState(playerClass);
        stageManager = new StageManager(run, settings);
        stats = new RunStats();
        bonusFactory = BonusFactory.createDefault(new Random());
        stage = stageManager.createStage(new EventBus());
        boss = stageManager.getBoss();

        cameraController = new CameraController(stage.getWidth(), stage.getHeight());
        viewport = new FitViewport(GameConfig.VIEWPORT_WIDTH, GameConfig.VIEWPORT_HEIGHT,
                cameraController.getCamera());

        mapRenderer = new OrthogonalTiledMapRenderer(stage.getMap());
        shapes = new ShapeRenderer();

        input = AutoInputController.create(settings, viewport);
        Vector2 spawn = stage.getSpawnPoint();
        player = PlayerFactory.create(run.getPlayerClass(), spawn.x, spawn.y);
        player.setInput(input);
        run.setPlayer(player);
        stage.setPlayer(player);

        batch = new SpriteBatch();
        font = new BitmapFont();
        assets = new GameAssets();
        assets.queueAll();
        assets.finishLoading();
        entityRenderer = new EntityRenderer(assets);
        pauseMenu = new PauseOverlay(this::quitToMenu, this::openOptions, () -> true);
        pauseMenu.resize(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        options = new OptionsMenu(settings, this::closeOptions);
        listenToEvents();


        cameraController.follow(player.getPosition());
    }

    private Settings findSettings() {
        if (Gdx.app.getApplicationListener() instanceof HallowedBlades game) {
            return game.getSettings();
        }
        return new Settings();
    }

    private void openOptions() {
        pauseMenu.close();
        optionsOpen = true;
    }

    private void closeOptions() {
        optionsOpen = false;
        pauseMenu.open();
    }

    private void listenToEvents() {
        stage.getEventBus().subscribe(CampClearedEvent.class, event -> Gdx.app.log("GameScreen",
                "Camp vaincu : " + event.campsCleared() + "/" + event.totalCamps()));
        stage.getEventBus().subscribe(BossKilledEvent.class, event -> onBossKilled(event));
        stage.getEventBus().subscribe(PlayerDiedEvent.class, event -> onPlayerDied());
        stage.getEventBus().subscribe(EnemyKilledEvent.class, event -> stats.addKill());

        hud = new Hud(player, stage.getEventBus(), stage.getCamps().size());
        hud.resize(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        bonusChoice = new BonusChoiceOverlay(bonusFactory, run, stage.getEventBus());
        bonusChoice.resize(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
    }

    private void onBossKilled(BossKilledEvent event) {
        if (event.finalBoss()) {
            endTitle = "VICTOIRE !";
            victory = true;
        } else {
            Gdx.app.log("GameScreen", "Boss vaincu ! Stage suivant");
            nextStageReady = true;
        }
    }

    private void onPlayerDied() {
        endTitle = "GAME OVER";
    }

    private void goToNextStage() {
        nextStageReady = false;
        run.nextStage();
        stage.getMap().dispose();

        stage = stageManager.createStage(new EventBus());
        boss = stageManager.getBoss();
        mapRenderer.setMap(stage.getMap());

        Vector2 spawn = stage.getSpawnPoint();
        player.getPosition().set(spawn);
        player.heal(player.getMaxHealth());
        stage.setPlayer(player);

        listenToEvents();
    }

    private void restart() {
        Game game = (Game) Gdx.app.getApplicationListener();
        game.setScreen(new GameScreen(run.getPlayerClass()));
        dispose();
    }

    @Override
    public void render(float delta) {
        input.update();
        if (endTitle != null && Gdx.input.isKeyJustPressed(Input.Keys.R)) {
            restart();
            return;
        }

        if (bonusChoice.isOpen() && endTitle == null) {
            bonusChoice.handleInput(input);
            bonusChoice.handleMouse(Gdx.input.getX(), Gdx.input.getY(),
                    Gdx.input.isButtonJustPressed(Input.Buttons.LEFT));
            draw();
            return;
        }

        if (optionsOpen) {
            options.handleInput(input);
            draw();
            return;
        }

        if (pauseMenu.isOpen()) {
            pauseMenu.handleInput(input);
            pauseMenu.handleMouse(Gdx.input.getX(), Gdx.input.getY(),
                    Gdx.input.isButtonJustPressed(Input.Buttons.LEFT));
            if (!disposed) {
                draw();
            }
            return;
        }

        if (endTitle == null && input.isJustPressed(GameAction.PAUSE)) {
            pauseMenu.open();
            draw();
            return;
        }

        if (endTitle == null) {
            update(delta);
        }

        if (endTitle != null && openEndScreen()) {
            return;
        }

        draw();
    }

    private boolean openEndScreen() {
        if (!(Gdx.app.getApplicationListener() instanceof HallowedBlades game)
                || !game.getScreens().isRegistered(ScreenType.END)) {
            return false;
        }
        List<String> bonusNames = new ArrayList<>();
        for (Bonus bonus : run.getActiveBonuses()) {
            bonusNames.add(bonus.getName());
        }
        game.setLastResult(new RunResult(victory, run.getPlayerClass(), stats.getTimeText(),
                stats.getEnemiesKilled(), bonusNames));
        game.getScreens().goTo(ScreenType.END);
        return true;
    }

    private void quitToMenu() {
        if (Gdx.app.getApplicationListener() instanceof HallowedBlades game) {
            game.getScreens().goTo(ScreenType.MAIN_MENU);
        } else {
            Gdx.app.exit();
        }
    }

    private void update(float delta) {
        handleDebugKeys();
        stats.addTime(delta);
        stage.update(delta);
        hud.update(delta);
        cameraController.follow(player.getPosition());
        if (nextStageReady) {
            goToNextStage();
        }
    }

    private void handleDebugKeys() {
        if (!DEBUG) {
            return;
        }
        if (input.isJustPressed(GameAction.DEBUG_KILL_BOSS)) {
            boss.takeDamage(boss.getMaxHealth() * 100, player);
        }
        if (input.isJustPressed(GameAction.DEBUG_DIE)) {
            player.takeDamage(player.getMaxHealth() * 100, null);
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.J)) {
            goToBoss();
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.H)) {
            goToSpiderBoss();
        }
    }

    private void goToBoss() {
        int totalCamps = stage.getCamps().size();
        stage.getEventBus().publish(new CampClearedEvent(totalCamps, totalCamps));

        Rectangle gate = stage.getBossGate().getBounds();
        player.getPosition().set(gate.x - 30, gate.y + gate.height / 2);
    }

    private void goToSpiderBoss() {
        if (run.getStageNumber() < 2) {
            goToNextStage();
        }
        goToBoss();
    }

    private void draw() {
        ScreenUtils.clear(0.1f, 0.05f, 0.15f, 1f);
        viewport.apply();

        mapRenderer.setView(cameraController.getCamera());
        mapRenderer.render();

        entityRenderer.draw(batch, shapes, cameraController.getCamera().combined,
                stage.getEntities(), Gdx.graphics.getDeltaTime());

        shapes.setProjectionMatrix(cameraController.getCamera().combined);
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        if (!stage.getBossGate().isOpen()) {
            Rectangle gate = stage.getBossGate().getBounds();
            shapes.setColor(0.6f, 0.1f, 0.1f, 1f);
            shapes.rect(gate.x, gate.y, gate.width, gate.height);
        }
        drawBossHealth();
        shapes.end();

        hud.draw(batch, shapes, font);
        bonusChoice.draw(batch, shapes, font);
        pauseMenu.draw(batch, shapes, font);
        if (optionsOpen) {
            options.draw(batch, shapes, font);
        }

        if (endTitle != null) {
            drawEndScreen();
        }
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

    private void drawEndScreen() {
        float x = Gdx.graphics.getWidth() / 2f - 80;
        float y = Gdx.graphics.getHeight() / 2f + 40;

        batch.getProjectionMatrix().setToOrtho2D(0, 0, Gdx.graphics.getWidth(),
                Gdx.graphics.getHeight());
        batch.begin();
        font.draw(batch, endTitle, x, y);
        font.draw(batch, "Temps : " + stats.getTimeText(), x, y - 30);
        font.draw(batch, "Ennemis tues : " + stats.getEnemiesKilled(), x, y - 55);
        font.draw(batch, "Appuie sur R pour rejouer", x, y - 90);
        batch.end();
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height);
        hud.resize(width, height);
        bonusChoice.resize(width, height);
        pauseMenu.resize(width, height);
    }

    @Override
    public void dispose() {
        disposed = true;
        mapRenderer.dispose();
        stage.getMap().dispose();
        shapes.dispose();
        batch.dispose();
        font.dispose();
        assets.dispose();
    }
}
