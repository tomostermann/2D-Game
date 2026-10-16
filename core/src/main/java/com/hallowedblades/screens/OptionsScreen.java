package com.hallowedblades.screens;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.hallowedblades.HallowedBlades;
import com.hallowedblades.engine.ScreenType;
import com.hallowedblades.input.AutoInputController;
import com.hallowedblades.ui.OptionsMenu;

/**
 * Options screen opened from the main menu. It shows an {@link OptionsMenu} and goes back to the
 * menu when it is closed.
 */
public class OptionsScreen extends ScreenAdapter {

    private HallowedBlades game;
    private OptionsMenu options;
    private AutoInputController input;
    private SpriteBatch batch;
    private ShapeRenderer shapes;
    private BitmapFont font;
    private boolean leaving = false;

    /**
     * Creates the options screen.
     *
     * @param game the game, which gives the settings and the screen manager
     */
    public OptionsScreen(HallowedBlades game) {
        this.game = game;
    }

    @Override
    public void show() {
        batch = new SpriteBatch();
        shapes = new ShapeRenderer();
        font = new BitmapFont();
        font.getData().setScale(1.4f);
        input = AutoInputController.create(game.getSettings(), new ScreenViewport());
        options = new OptionsMenu(game.getSettings(), () -> leaving = true);
    }

    @Override
    public void render(float delta) {
        input.update();
        options.handleInput(input);
        if (leaving) {
            game.getScreens().goTo(ScreenType.MAIN_MENU);
            return;
        }
        ScreenUtils.clear(0.06f, 0.04f, 0.09f, 1f);
        options.draw(batch, shapes, font);
    }

    @Override
    public void dispose() {
        batch.dispose();
        shapes.dispose();
        font.dispose();
    }
}