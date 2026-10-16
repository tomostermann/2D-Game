package com.hallowedblades.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.hallowedblades.ui.MenuRenderer;

/**
 * Draws the {@link PauseOverlay}: the game darkened behind, "PAUSE" and the buttons.
 */
public class PauseRenderer {

    private static final Color SHADE = new Color(0f, 0f, 0f, 0.65f);

    private final PauseOverlay pause;
    private final ScreenViewport viewport = new ScreenViewport();
    private final MenuRenderer menuRenderer = new MenuRenderer();

    /**
     * Creates the Pause renderer.
     *
     * @param pause pause menu to draw
     */
    public PauseRenderer(PauseOverlay pause) {
        this.pause = pause;
    }

    /**
     * Updates the camera to the new window size.
     *
     * @param width  window width in pixels
     * @param height window height in pixels
     */
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    /**
     * Converts a mouse position into overlay coordinates.
     *
     * @param screenX mouse x in screen pixels
     * @param screenY mouse y in screen pixels
     * @return the point in overlay coordinates (origin bottom left)
     */
    public Vector2 toOverlay(int screenX, int screenY) {
        return viewport.unproject(new Vector2(screenX, screenY));
    }

    /**
     * Draws the pause over the game.
     *
     * @param batch  batch used for the texts
     * @param shapes shape renderer used for the buttons
     * @param font   font of the texts
     */
    public void draw(SpriteBatch batch, ShapeRenderer shapes, BitmapFont font) {
        viewport.apply();
        float width = viewport.getWorldWidth();
        float height = viewport.getWorldHeight();
        Gdx.gl.glEnable(GL20.GL_BLEND);
        shapes.setProjectionMatrix(viewport.getCamera().combined);
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        shapes.setColor(SHADE);
        shapes.rect(0, 0, width, height);
        shapes.end();

        batch.setProjectionMatrix(viewport.getCamera().combined);
        batch.begin();
        font.setColor(1f, 0.55f, 0.1f, 1f);
        font.draw(batch, "PAUSE", 0, height * 0.6f + 60f, width, Align.center, false);
        font.setColor(Color.WHITE);
        batch.end();

        menuRenderer.draw(pause.getMenu(), batch, shapes, font);
    }
}
