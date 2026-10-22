package com.hallowedblades.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.hallowedblades.bonus.Bonus;
import com.hallowedblades.bonus.BonusRarity;

import java.util.List;

/**
 * Draws the {@link BonusChoiceOverlay} in screen pixels. Only OpenGL code here: the cards, the
 * choices and the selection come from the overlay, which holds the logic and is tested.
 */
public class BonusChoiceRenderer {

    private static final Color SHADE = new Color(0f, 0f, 0f, 0.7f);
    private static final Color CARD = new Color(0.16f, 0.12f, 0.22f, 1f);
    private static final Color SELECTED = new Color(1f, 0.75f, 0.2f, 1f);
    private static final Color SPECIAL = new Color(0.75f, 0.45f, 1f, 1f);

    private final BonusChoiceOverlay overlay;
    private final ScreenViewport viewport = new ScreenViewport();

    /**
     * Creates the Bonus choice renderer.
     *
     * @param overlay overlay to draw
     */
    public BonusChoiceRenderer(BonusChoiceOverlay overlay) {
        this.overlay = overlay;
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
     * Converts a mouse position (screen pixels, origin top left) to overlay coordinates.
     *
     * @param screenX mouse x
     * @param screenY mouse y
     * @return the point in overlay coordinates (origin bottom left)
     */
    public Vector2 toOverlay(int screenX, int screenY) {
        return viewport.unproject(new Vector2(screenX, screenY));
    }

    /**
     * Draws the darkened background, the 3 cards and the texts.
     *
     * @param batch  batch used for the texts
     * @param shapes shape renderer used for the cards
     * @param font   font of the texts
     */
    public void draw(SpriteBatch batch, ShapeRenderer shapes, BitmapFont font) {
        List<Bonus> choices = overlay.getChoices();
        float width = overlay.getWidth();
        viewport.apply();
        Gdx.gl.glEnable(GL20.GL_BLEND);
        shapes.setProjectionMatrix(viewport.getCamera().combined);
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        shapes.setColor(SHADE);
        shapes.rect(0, 0, width, overlay.getHeight());
        for (int i = 0; i < choices.size(); i++) {
            Rectangle card = overlay.getCardBounds(i);
            shapes.setColor(i == overlay.getSelectedIndex() ? SELECTED : rarityColor(choices.get(i)));
            shapes.rect(card.x - 3f, card.y - 3f, card.width + 6f, card.height + 6f);
            shapes.setColor(CARD);
            shapes.rect(card.x, card.y, card.width, card.height);
        }
        shapes.end();

        batch.setProjectionMatrix(viewport.getCamera().combined);
        batch.begin();
        Rectangle first = overlay.getCardBounds(0);
        font.setColor(Color.WHITE);
        font.draw(batch, "Camp vaincu ! Choisis un bonus", 0, first.y + first.height + 50f, width,
            Align.center, false);
        for (int i = 0; i < choices.size(); i++) {
            Bonus bonus = choices.get(i);
            Rectangle card = overlay.getCardBounds(i);
            font.setColor(rarityColor(bonus));
            font.draw(batch, bonus.getRarity() == BonusRarity.SPECIAL ? "SPECIAL" : "STAT",
                card.x, card.y + card.height - 12f, card.width, Align.center, false);
            font.setColor(Color.WHITE);
            font.draw(batch, bonus.getName(), card.x, card.y + card.height - 40f, card.width, Align.center, false);
            font.draw(batch, bonus.getDescription(), card.x + 12f, card.y + card.height - 72f,
                card.width - 24f, Align.center, true);
        }
        font.draw(batch, overlay.getTakenText(), 0, first.y - 30f, width, Align.center, true);
        font.draw(batch, "Q / D (ou stick) pour choisir, Entree pour valider, ou clic sur une carte",
            0, first.y - 60f, width, Align.center, false);
        batch.end();
    }

    private static Color rarityColor(Bonus bonus) {
        return bonus.getRarity() == BonusRarity.SPECIAL ? SPECIAL : Color.GRAY;
    }
}
