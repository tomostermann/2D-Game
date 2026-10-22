package com.hallowedblades.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Matrix4;
import com.hallowedblades.input.GameAction;
import com.hallowedblades.input.InputController;
import com.hallowedblades.settings.Difficulty;
import com.hallowedblades.settings.Settings;
import java.util.ArrayList;
import java.util.List;

/**
 * Options shown on the options screen and in the pause: volume, difficulty and movement keys. The
 * settings are saved when it is closed.
 */
public class OptionsMenu {

    /** Line of the volume. */
    public static final int VOLUME = 0;
    /** Line of the difficulty. */
    public static final int DIFFICULTY = 1;
    /** Line of the movement keys. */
    public static final int CONTROLS = 2;
    /** Line of the back button. */
    public static final int BACK = 3;
    /** Number of lines. */
    public static final int LINE_COUNT = 4;
    /** Volume change for one press. */
    public static final float VOLUME_STEP = 0.1f;

    private Settings settings;
    private Runnable onBack;
    private int selected = 0;
    private Matrix4 projection = new Matrix4();

    /**
     * Creates the options menu.
     *
     * @param settings settings to change
     * @param onBack   action run when the menu is closed
     */
    public OptionsMenu(Settings settings, Runnable onBack) {
        this.settings = settings;
        this.onBack = onBack;
    }

    /**
     * Reads the commands: up and down choose a line, left and right change its value, back closes.
     *
     * @param input input of the player
     */
    public void handleInput(InputController input) {
        if (input.isJustPressed(GameAction.MOVE_UP)) {
            selectPrevious();
        }
        if (input.isJustPressed(GameAction.MOVE_DOWN)) {
            selectNext();
        }
        if (input.isJustPressed(GameAction.MOVE_LEFT)) {
            changeValue(-1);
        }
        if (input.isJustPressed(GameAction.MOVE_RIGHT)) {
            changeValue(1);
        }
        if (input.isJustPressed(GameAction.BACK)) {
            back();
            return;
        }
        if (input.isJustPressed(GameAction.CONFIRM)) {
            if (selected == BACK) {
                back();
            } else {
                changeValue(1);
            }
        }
    }

    /** Selects the next line, back to the first after the last. */
    public void selectNext() {
        selected = (selected + 1) % LINE_COUNT;
    }

    /** Selects the previous line, back to the last before the first. */
    public void selectPrevious() {
        selected = (selected + LINE_COUNT - 1) % LINE_COUNT;
    }

    /**
     * Selects a line.
     *
     * @param line line to select
     */
    public void select(int line) {
        selected = line;
    }

    /**
     * Returns the selected line.
     *
     * @return the index of the line
     */
    public int getSelected() {
        return selected;
    }

    /**
     * Changes the value of the selected line.
     *
     * @param direction 1 to increase, -1 to decrease
     */
    public void changeValue(int direction) {
        if (selected == VOLUME) {
            settings.setMasterVolume(settings.getMasterVolume() + direction * VOLUME_STEP);
        } else if (selected == DIFFICULTY) {
            Difficulty[] all = Difficulty.values();
            int index = Math.floorMod(settings.getDifficulty().ordinal() + direction, all.length);
            settings.setDifficulty(all[index]);
        } else if (selected == CONTROLS) {
            settings.setArrowKeys(!settings.usesArrowKeys());
        }
    }

    /** Saves the settings and closes the menu. */
    public void back() {
        settings.save();
        onBack.run();
    }

    /**
     * Returns the text of each line.
     *
     * @return the lines, in order
     */
    public List<String> getLines() {
        List<String> lines = new ArrayList<>();
        lines.add("Volume : " + Math.round(settings.getMasterVolume() * 100) + " %");
        lines.add("Difficulte : " + difficultyName(settings.getDifficulty()));
        lines.add("Touches : " + (settings.usesArrowKeys() ? "Fleches" : "ZQSD"));
        lines.add("Retour");
        return lines;
    }

    private String difficultyName(Difficulty difficulty) {
        return switch (difficulty) {
            case EASY -> "Facile";
            case NORMAL -> "Normal";
            case HARD -> "Difficile";
        };
    }

    /**
     * Draws the menu in the middle of the window.
     *
     * @param batch  batch used for the text
     * @param shapes renderer used for the background
     * @param font   font of the text
     */
    public void draw(SpriteBatch batch, ShapeRenderer shapes, BitmapFont font) {
        float width = Gdx.graphics.getWidth();
        float height = Gdx.graphics.getHeight();
        projection.setToOrtho2D(0, 0, width, height);

        shapes.setProjectionMatrix(projection);
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        shapes.setColor(0.08f, 0.05f, 0.12f, 1f);
        shapes.rect(width / 2 - 200, height / 2 - 150, 400, 300);
        shapes.end();

        float x = width / 2 - 150;
        float y = height / 2 + 110;
        batch.setProjectionMatrix(projection);
        batch.begin();
        font.setColor(1f, 0.55f, 0.1f, 1f);
        font.draw(batch, "OPTIONS", x, y);
        List<String> lines = getLines();
        for (int i = 0; i < lines.size(); i++) {
            if (i == selected) {
                font.setColor(1f, 0.55f, 0.1f, 1f);
                font.draw(batch, "> " + lines.get(i), x, y - 50 - i * 35);
            } else {
                font.setColor(Color.WHITE);
                font.draw(batch, "  " + lines.get(i), x, y - 50 - i * 35);
            }
        }
        font.setColor(Color.LIGHT_GRAY);
        font.draw(batch, "Z/S choisir   Q/D changer   Echap retour", x, height / 2 - 120);
        font.setColor(Color.WHITE);
        batch.end();
    }
}