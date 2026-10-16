package com.hallowedblades.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.hallowedblades.HallowedBlades;
import com.hallowedblades.engine.GameStateManager;
import com.hallowedblades.engine.ScreenType;
import com.hallowedblades.input.AutoInputController;
import com.hallowedblades.ui.Menu;
import com.hallowedblades.ui.MenuRenderer;

/**
 * Entry point of the game: Jouer, Options, Quitter.
 *
 * <p>The buttons only ask the {@link GameStateManager} to change screen, so this
 * screen does not know the other screen classes. Options stays greyed until the options screen
 * is registered.</p>
 */
public class MainMenuScreen extends ScreenAdapter {

    /** Width of a button. */
    public static final float BUTTON_WIDTH = 260f;
    /** Height of a button. */
    public static final float BUTTON_HEIGHT = 44f;
    /** Space between two buttons. */
    public static final float BUTTON_GAP = 14f;

    private final HallowedBlades game;
    private final Menu menu;
    private final ScreenViewport viewport = new ScreenViewport();
    private final MenuRenderer menuRenderer = new MenuRenderer();
    private SpriteBatch batch;
    private ShapeRenderer shapes;
    private BitmapFont font;
    private BitmapFont titleFont;
    private AutoInputController input;
    private boolean disposed;

    /**
     * Creates the Main menu screen.
     *
     * @param game the game, which gives the settings and the screen manager
     */
    public MainMenuScreen(HallowedBlades game) {
        this.game = game;
        this.menu = createMenu(game.getScreens());
    }

    /**
     * Builds the buttons of the main menu. Kept apart from the drawing so it can be tested.
     *
     * @param screens screen manager used by the buttons
     * @return the menu Jouer / Options / Quitter
     */
    public static Menu createMenu(GameStateManager screens) {
        return new Menu()
            .add("Jouer", () -> screens.goTo(screens.isRegistered(ScreenType.CLASS_SELECT)
                ? ScreenType.CLASS_SELECT : ScreenType.GAME))
            .add("Options", () -> screens.goTo(ScreenType.OPTIONS), () -> screens.isRegistered(ScreenType.OPTIONS))
            .add("Quitter", () -> Gdx.app.exit());
    }

    @Override
    public void show() {
        batch = new SpriteBatch();
        shapes = new ShapeRenderer();
        font = new BitmapFont();
        font.getData().setScale(1.4f);
        titleFont = new BitmapFont();
        titleFont.getData().setScale(3.5f);
        input = AutoInputController.create(game.getSettings(), viewport);
    }

    @Override
    public void render(float delta) {
        input.update();
        menu.handleInput(input);
        if (!disposed) {
            Vector2 mouse = viewport.unproject(new Vector2(Gdx.input.getX(), Gdx.input.getY()));
            menu.handlePointer(mouse.x, mouse.y, Gdx.input.isButtonJustPressed(Input.Buttons.LEFT));
        }
        if (disposed) {
            return;
        }

        ScreenUtils.clear(0.06f, 0.04f, 0.09f, 1f);
        viewport.apply();
        shapes.setProjectionMatrix(viewport.getCamera().combined);
        batch.setProjectionMatrix(viewport.getCamera().combined);
        float width = viewport.getWorldWidth();
        float height = viewport.getWorldHeight();

        batch.begin();
        titleFont.setColor(1f, 0.55f, 0.1f, 1f);
        titleFont.draw(batch, "HALLOWED BLADES", 0, height * 0.8f, width, Align.center, false);
        font.setColor(Color.LIGHT_GRAY);
        font.draw(batch, "Z / S ou souris pour choisir, Entree ou clic pour valider", 0, 40f, width,
            Align.center, false);
        batch.end();

        menuRenderer.draw(menu, batch, shapes, font);
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
        menu.layout(viewport.getWorldWidth() / 2f, viewport.getWorldHeight() * 0.58f, BUTTON_WIDTH, BUTTON_HEIGHT,
            BUTTON_GAP);
    }

    @Override
    public void dispose() {
        disposed = true;
        if (batch != null) {
            batch.dispose();
            shapes.dispose();
            font.dispose();
            titleFont.dispose();
        }
    }
}
