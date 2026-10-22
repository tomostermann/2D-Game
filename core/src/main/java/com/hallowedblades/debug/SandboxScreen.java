package com.hallowedblades.debug;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.hallowedblades.engine.GameAssets;
import com.hallowedblades.engine.GameConfig;
import com.hallowedblades.entities.Direction;
import com.hallowedblades.entities.Entity;
import com.hallowedblades.entities.GameCharacter;
import com.hallowedblades.entities.effects.StatusEffectType;
import com.hallowedblades.entities.player.Player;
import com.hallowedblades.entities.player.PlayerClass;
import com.hallowedblades.entities.player.PlayerFactory;
import com.hallowedblades.entities.projectiles.Projectile;
import com.hallowedblades.events.EventBus;
import com.hallowedblades.events.PlayerAttackedEvent;
import com.hallowedblades.input.GameAction;
import com.hallowedblades.input.AutoInputController;
import com.hallowedblades.settings.Settings;
import com.hallowedblades.skills.ShurikenCircleSkill;
import com.hallowedblades.skills.Skill;
import com.hallowedblades.skills.WhirlwindSkill;

import java.util.HashMap;
import java.util.Map;

/**
 * Test window, separate from the real game: an empty arena with the player and a few
 * training dummies, plus debug drawings (hitboxes, attack zone, aim) and live information
 * (position, speed, cooldown, pressed actions).
 *
 * <p>Keys: ZQSD move, mouse aim, left click attack, Tab switch class, R respawn the dummies,
 * F3 show / hide the debug drawings, Escape quit.</p>
 */
public class SandboxScreen extends ScreenAdapter {

    private static final float FRAME_DURATION = 0.15f;
    private static final int DUMMY_COUNT = 4;

    private final OrthographicCamera camera = new OrthographicCamera();
    private final FitViewport viewport = new FitViewport(GameConfig.VIEWPORT_WIDTH, GameConfig.VIEWPORT_HEIGHT, camera);
    private final ScreenViewport hudViewport = new ScreenViewport();
    private final Map<String, Animation<TextureRegion>> animations = new HashMap<>();

    private SpriteBatch batch;
    private ShapeRenderer shapes;
    private BitmapFont font;
    private GameAssets assets;
    private Settings settings;
    private EventBus eventBus;
    private AutoInputController input;
    private DummyWorld world;
    private Player player;
    private PlayerClass playerClass = PlayerClass.WARRIOR;
    private boolean showDebug = true;
    private float time;
    private String lastEvent = "-";

    /** Creates the sandbox screen. */
    public SandboxScreen() {
    }

    @Override
    public void show() {
        batch = new SpriteBatch();
        shapes = new ShapeRenderer();
        font = new BitmapFont();
        assets = new GameAssets();
        assets.queueAll();
        assets.finishLoading();
        settings = new Settings();
        eventBus = new EventBus();
        eventBus.subscribe(PlayerAttackedEvent.class, event -> lastEvent = String.format(
            "attaque en (%.0f, %.0f) a %.1f s", event.attackPosition().x, event.attackPosition().y, time));
        input = AutoInputController.create(settings, viewport);
        resetWorld();
    }

    private void resetWorld() {
        Vector2 previous = player == null ? null : player.getPosition().cpy();
        world = new DummyWorld(eventBus, new Rectangle(0, 0, GameConfig.VIEWPORT_WIDTH, GameConfig.VIEWPORT_HEIGHT));
        float x = previous == null ? GameConfig.VIEWPORT_WIDTH / 2f : previous.x;
        float y = previous == null ? GameConfig.VIEWPORT_HEIGHT / 2f : previous.y;
        player = PlayerFactory.create(playerClass, x, y);
        player.setInput(input);
        world.setPlayer(player);
        for (int i = 0; i < DUMMY_COUNT; i++) {
            float angle = i * 360f / DUMMY_COUNT;
            world.addEntity(new DummyEnemy(
                GameConfig.VIEWPORT_WIDTH / 2f + 60f * (float) Math.cos(Math.toRadians(angle)),
                GameConfig.VIEWPORT_HEIGHT / 2f + 50f * (float) Math.sin(Math.toRadians(angle))));
        }
        world.update(0f);
    }

    @Override
    public void render(float delta) {
        float dt = Math.min(delta, 1f / 20f);
        time += dt;
        handleSandboxKeys();
        input.update();
        world.update(dt);

        ScreenUtils.clear(0.06f, 0.05f, 0.09f, 1f);
        viewport.apply();
        camera.position.set(GameConfig.VIEWPORT_WIDTH / 2f, GameConfig.VIEWPORT_HEIGHT / 2f, 0f);
        camera.update();
        drawGrid();
        drawSprites();
        if (showDebug) {
            drawDebug();
        }
        drawHud();
    }

    private void handleSandboxKeys() {
        if (Gdx.input.isKeyJustPressed(Input.Keys.TAB)) {
            playerClass = playerClass == PlayerClass.WARRIOR ? PlayerClass.ASSASSIN : PlayerClass.WARRIOR;
            resetWorld();
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.R)) {
            resetWorld();
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.F3)) {
            showDebug = !showDebug;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            Gdx.app.exit();
        }
    }

    private void drawGrid() {
        shapes.setProjectionMatrix(camera.combined);
        shapes.begin(ShapeRenderer.ShapeType.Line);
        shapes.setColor(0.14f, 0.12f, 0.2f, 1f);
        for (int x = 0; x <= GameConfig.VIEWPORT_WIDTH; x += GameConfig.TILE_SIZE) {
            shapes.line(x, 0, x, GameConfig.VIEWPORT_HEIGHT);
        }
        for (int y = 0; y <= GameConfig.VIEWPORT_HEIGHT; y += GameConfig.TILE_SIZE) {
            shapes.line(0, y, GameConfig.VIEWPORT_WIDTH, y);
        }
        shapes.end();
    }

    private void drawSprites() {
        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        for (Entity entity : world.getEntities()) {
            if (entity instanceof DummyEnemy enemy) {
                drawFrame(animation("skeleton", "idle", Direction.DOWN), enemy, 0f);
            }
        }
        batch.setColor(1f, 1f, 1f, player.hasEffect(StatusEffectType.INVISIBLE) ? 0.35f : 1f);
        String anim = player.isAttacking() ? "attack" : player.isMoving() ? "walk" : "idle";
        String name = player.getPlayerClass().name().toLowerCase();
        drawFrame(animation(name, anim, Direction.fromVector(player.getFacing())), player, time);
        batch.setColor(Color.WHITE);
        batch.end();
        drawProjectiles();
    }

    private void drawProjectiles() {
        shapes.setProjectionMatrix(camera.combined);
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        shapes.setColor(Color.LIGHT_GRAY);
        for (Entity entity : world.getEntities()) {
            if (entity instanceof Projectile) {
                Vector2 pos = entity.getPosition();
                float size = entity.getWidth();
                shapes.rect(pos.x - size / 2f, pos.y - size / 2f, size / 2f, size / 2f, size, size, 1f, 1f,
                    time * 720f);
            }
        }
        shapes.end();
    }

    private void drawFrame(Animation<TextureRegion> animation, Entity entity, float stateTime) {
        TextureRegion frame = animation.getKeyFrame(stateTime);
        Vector2 pos = entity.getPosition();
        batch.draw(frame, pos.x - frame.getRegionWidth() / 2f, pos.y - frame.getRegionHeight() / 2f);
    }

    private Animation<TextureRegion> animation(String character, String anim, Direction direction) {
        String key = GameAssets.regionName(character, anim, direction);
        return animations.computeIfAbsent(key, k -> assets.getAnimation(character, anim, direction, FRAME_DURATION));
    }

    private void drawDebug() {
        shapes.setProjectionMatrix(camera.combined);
        shapes.begin(ShapeRenderer.ShapeType.Line);
        for (Entity entity : world.getEntities()) {
            shapes.setColor(entity == player ? Color.LIME : Color.ORANGE);
            Rectangle bounds = entity.getBounds();
            shapes.rect(bounds.x, bounds.y, bounds.width, bounds.height);
        }
        Rectangle attack = player.getAttackArea();
        shapes.setColor(player.isAttacking() ? Color.RED : Color.FIREBRICK);
        shapes.rect(attack.x, attack.y, attack.width, attack.height);
        if (player.getSecondarySkill() instanceof WhirlwindSkill whirlwind && whirlwind.isSpinning()) {
            shapes.setColor(Color.CYAN);
            shapes.circle(player.getPosition().x, player.getPosition().y, WhirlwindSkill.RADIUS, 24);
        }
        if (player.getSecondarySkill() instanceof ShurikenCircleSkill circle && circle.isOpen()) {
            shapes.setColor(Color.VIOLET);
            shapes.circle(circle.getCenter().x, circle.getCenter().y, ShurikenCircleSkill.RADIUS, 32);
        }
        Vector2 mouse = viewport.unproject(new Vector2(Gdx.input.getX(), Gdx.input.getY()));
        shapes.setColor(Color.GOLD);
        shapes.line(player.getPosition(), mouse);
        shapes.circle(mouse.x, mouse.y, 2f, 8);
        shapes.end();

        shapes.begin(ShapeRenderer.ShapeType.Filled);
        for (Entity entity : world.getEntities()) {
            if (entity instanceof GameCharacter character) {
                Rectangle bounds = character.getBounds();
                float ratio = character.getHealth() / character.getMaxHealth();
                shapes.setColor(Color.DARK_GRAY);
                shapes.rect(bounds.x, bounds.y + bounds.height + 4f, bounds.width, 2f);
                shapes.setColor(entity == player ? Color.LIME : Color.SCARLET);
                shapes.rect(bounds.x, bounds.y + bounds.height + 4f, bounds.width * ratio, 2f);
            }
        }
        shapes.end();
    }

    private void drawHud() {
        hudViewport.apply();
        batch.setProjectionMatrix(hudViewport.getCamera().combined);
        batch.begin();
        float top = hudViewport.getWorldHeight() - 10f;
        StringBuilder pressed = new StringBuilder();
        for (GameAction action : GameAction.values()) {
            if (input.isPressed(action)) {
                pressed.append(action.name()).append(' ');
            }
        }
        Vector2 pos = player.getPosition();
        Vector2 facing = player.getFacing();
        String text = String.join("\n",
            "SANDBOX  -  " + player.getPlayerClass() + "   (Tab : changer de classe)",
            String.format("position (%.1f, %.1f)   vise (%.2f, %.2f) -> %s", pos.x, pos.y, facing.x, facing.y,
                Direction.fromVector(facing)),
            String.format("vitesse %.0f u/s   en mouvement : %s", player.getEffectiveMoveSpeed(), player.isMoving()),
            String.format("PV %.0f / %.0f   cooldown attaque %.2f s", player.getHealth(), player.getMaxHealth(),
                player.getAttackCooldown()),
            "competences : " + skillText("A", player.getPrimarySkill()) + "   " + skillText("E", player.getSecondarySkill())
                + (player.isNextAttackEmpowered() ? "   [prochaine attaque renforcee]" : ""),
            "actions : " + (pressed.length() == 0 ? "-" : pressed.toString()),
            "evenement : " + lastEvent,
            "",
            "ZQSD bouger | souris viser | clic gauche attaquer | A / E competences | R mannequins | F3 debug | Echap quitter");
        font.draw(batch, text, 10f, top);
        batch.end();
    }

    private String skillText(String key, Skill skill) {
        if (skill == null) {
            return key + " : -";
        }
        String state = skill.isReady() ? "prete" : String.format("%.1f s", skill.getRemainingCooldown());
        return key + " : " + skill.getName() + " (" + state + ")";
    }

    @Override
    public void resize(int width, int height) {
        if (width <= 0 || height <= 0) {
            return;
        }
        viewport.update(width, height, true);
        hudViewport.update(width, height, true);
    }

    @Override
    public void dispose() {
        batch.dispose();
        shapes.dispose();
        font.dispose();
        assets.dispose();
    }
}
