package com.hallowedblades.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;

/**
 * Draws a {@link Menu}: one box per button, the highlighted one framed in orange, the disabled
 * ones greyed. The projection matrices must already be set by the screen.
 */
public final class MenuRenderer {

    private static final Color BUTTON = new Color(0.16f, 0.12f, 0.22f, 1f);
    private static final Color SELECTED = new Color(1f, 0.55f, 0.1f, 1f);
    private static final Color BORDER = new Color(0.35f, 0.3f, 0.45f, 1f);
    private static final Color DISABLED_TEXT = new Color(0.45f, 0.45f, 0.5f, 1f);

    private final GlyphLayout layout = new GlyphLayout();

    /** Creates the menu renderer. */
    public MenuRenderer() {
    }

    /**
     * Draws the buttons of the menu.
     *
     * @param menu   menu to draw
     * @param batch  batch used for the texts
     * @param shapes shape renderer used for the boxes
     * @param font   font of the labels
     */
    public void draw(Menu menu, SpriteBatch batch, ShapeRenderer shapes, BitmapFont font) {
        Gdx.gl.glEnable(GL20.GL_BLEND);
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        for (int i = 0; i < menu.getItems().size(); i++) {
            Rectangle box = menu.getItems().get(i).getBounds();
            shapes.setColor(i == menu.getSelectedIndex() ? SELECTED : BORDER);
            shapes.rect(box.x - 3f, box.y - 3f, box.width + 6f, box.height + 6f);
            shapes.setColor(BUTTON);
            shapes.rect(box.x, box.y, box.width, box.height);
        }
        shapes.end();

        batch.begin();
        for (int i = 0; i < menu.getItems().size(); i++) {
            Menu.Item item = menu.getItems().get(i);
            Rectangle box = item.getBounds();
            font.setColor(item.isEnabled() ? Color.WHITE : DISABLED_TEXT);
            layout.setText(font, item.getLabel());
            font.draw(batch, item.getLabel(), box.x + (box.width - layout.width) / 2f,
                box.y + (box.height + layout.height) / 2f);
        }
        font.setColor(Color.WHITE);
        batch.end();
    }
}
