package com.hallowedblades.screens;

import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;
import com.hallowedblades.input.InputController;
import com.hallowedblades.ui.Menu;

import java.util.function.BooleanSupplier;

/**
 * Pause menu drawn over the game: Reprendre, Options, Quitter la partie.
 *
 * <p>It is an overlay and not a screen: changing screen would destroy the game, and the game
 * must resume exactly where it stopped. While it is open, the game screen stops updating the
 * world. Escape (or the gamepad Menu button) opens it, Escape / B or "Reprendre" closes it. The
 * buttons are a {@link Menu}. No drawing here, see {@link PauseRenderer}.</p>
 */
public class PauseOverlay {

    /** Width of a button. */
    public static final float BUTTON_WIDTH = 260f;
    /** Height of a button. */
    public static final float BUTTON_HEIGHT = 44f;
    /** Space between two buttons. */
    public static final float BUTTON_GAP = 14f;

    private final Menu menu;
    private final PauseRenderer renderer = new PauseRenderer(this);
    private boolean open;

    /**
     * Creates the Pause overlay.
     *
     * @param onQuit           leaves the game (back to the main menu)
     * @param onOptions        opens the options
     * @param optionsAvailable tells whether the options can be opened from the pause
     */
    public PauseOverlay(Runnable onQuit, Runnable onOptions, BooleanSupplier optionsAvailable) {
        menu = new Menu()
            .add("Reprendre", this::close)
            .add("Options", onOptions, optionsAvailable)
            .add("Quitter la partie", onQuit)
            .onBack(this::close);
        layout(1280, 720);
    }

    /** Opens the pause, "Reprendre" highlighted. */
    public void open() {
        open = true;
        menu.select(0);
    }

    /** Closes the pause: the game resumes. */
    public void close() {
        open = false;
    }

    /**
     * Returns true while the game is paused.
     *
     * @return true while the game is paused
     */
    public boolean isOpen() {
        return open;
    }

    /**
     * Returns the buttons of the pause.
     *
     * @return the buttons of the pause
     */
    public Menu getMenu() {
        return menu;
    }

    /**
     * Reads the keyboard / gamepad actions. Does nothing when closed.
     *
     * @param input input of the player
     */
    public void handleInput(InputController input) {
        if (open) {
            menu.handleInput(input);
        }
    }

    /**
     * Mouse in screen pixels (origin top left). Does nothing when closed.
     *
     * @param screenX mouse x
     * @param screenY mouse y
     * @param clicked true if the left button was just pressed
     */
    public void handleMouse(int screenX, int screenY, boolean clicked) {
        if (open) {
            Vector2 point = renderer.toOverlay(screenX, screenY);
            menu.handlePointer(point.x, point.y, clicked);
        }
    }

    /**
     * Places the buttons in the middle of an area of this size.
     *
     * @param width  width of the area
     * @param height height of the area
     */
    public void layout(float width, float height) {
        menu.layout(width / 2f, height * 0.6f, BUTTON_WIDTH, BUTTON_HEIGHT, BUTTON_GAP);
    }

    /**
     * Updates the camera and the buttons to the new window size.
     *
     * @param width  window width in pixels
     * @param height window height in pixels
     */
    public void resize(int width, int height) {
        renderer.resize(width, height);
        layout(width, height);
    }

    /**
     * Draws the pause over the game. Does nothing when closed.
     *
     * @param batch  batch used for the texts
     * @param shapes shape renderer used for the buttons
     * @param font   font of the texts
     */
    public void draw(SpriteBatch batch, ShapeRenderer shapes, BitmapFont font) {
        if (open) {
            renderer.draw(batch, shapes, font);
        }
    }
}
