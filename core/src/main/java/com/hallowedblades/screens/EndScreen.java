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
import com.hallowedblades.world.RunResult;

/**
 * End of a run, victory or game over, built from a {@link RunResult}: title, summary (class,
 * time, enemies killed, bonuses) and two buttons. "Rejouer" starts a clean run with the same
 * class and no bonus (a new game screen), "Menu principal" goes back to the menu.
 */
public class EndScreen extends ScreenAdapter {

    /** Width of a button. */
    public static final float BUTTON_WIDTH = 260f;
    /** Height of a button. */
    public static final float BUTTON_HEIGHT = 44f;
    /** Space between two buttons. */
    public static final float BUTTON_GAP = 14f;

    private final HallowedBlades game;
    private final RunResult result;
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
     * Creates the End screen.
     *
     * @param game the game, which gives the last result and the screen manager
     */
    public EndScreen(HallowedBlades game) {
        this.game = game;
        this.result = game.getLastResult();
        this.menu = createMenu(game.getScreens());
    }

    /**
     * Builds the buttons of the end screen. Kept apart from the drawing so it can be tested.
     *
     * @param screens screen manager
     * @return the menu Rejouer / Menu principal, Escape going to the main menu
     */
    public static Menu createMenu(GameStateManager screens) {
        return new Menu()
            .add("Rejouer", () -> screens.goTo(ScreenType.GAME))
            .add("Menu principal", () -> screens.goTo(ScreenType.MAIN_MENU))
            .onBack(() -> screens.goTo(ScreenType.MAIN_MENU));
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
        if (result != null) {
            if (result.victory()) {
                titleFont.setColor(1f, 0.75f, 0.2f, 1f);
            } else {
                titleFont.setColor(0.85f, 0.15f, 0.2f, 1f);
            }
            titleFont.draw(batch, result.getTitle(), 0, height * 0.85f, width, Align.center, false);
            font.setColor(Color.WHITE);
            float y = height * 0.68f;
            for (String line : result.getSummaryLines()) {
                font.draw(batch, line, 0, y, width, Align.center, true);
                y -= 30f;
            }
        }
        font.setColor(Color.LIGHT_GRAY);
        font.draw(batch, "Z / S ou souris pour choisir, Entree ou clic pour valider", 0, 40f, width,
            Align.center, false);
        batch.end();

        menuRenderer.draw(menu, batch, shapes, font);
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
        menu.layout(viewport.getWorldWidth() / 2f, viewport.getWorldHeight() * 0.38f, BUTTON_WIDTH, BUTTON_HEIGHT,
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
