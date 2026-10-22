package com.hallowedblades.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.hallowedblades.entities.player.Player;
import com.hallowedblades.skills.Skill;

/**
 * Draws the {@link Hud} in screen pixels. Only OpenGL code here: every value comes from the Hud,
 * which holds the logic and is tested.
 */
public class HudRenderer {

    private static final Color BACKGROUND = new Color(0f, 0f, 0f, 0.6f);
    private static final Color HEALTH = new Color(0.85f, 0.15f, 0.2f, 1f);
    private static final Color READY = new Color(0.35f, 0.8f, 0.45f, 1f);
    private static final Color COOLDOWN = new Color(0.4f, 0.4f, 0.45f, 1f);
    private static final Color BOSS = new Color(1f, 0.5f, 0f, 1f);
    private static final Color MESSAGE = new Color(1f, 0.85f, 0.3f, 1f);

    private final Hud hud;
    private final ScreenViewport viewport = new ScreenViewport();
    private final GlyphLayout layout = new GlyphLayout();

    /**
     * Creates the Hud renderer.
     *
     * @param hud HUD to draw
     */
    public HudRenderer(Hud hud) {
        this.hud = hud;
    }

    /**
     * Updates the HUD camera to the new window size.
     *
     * @param width  window width in pixels
     * @param height window height in pixels
     */
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    /**
     * Draws the HUD over the game.
     *
     * @param batch  batch used for the text
     * @param shapes shape renderer used for the bars
     * @param font   font of the texts
     */
    public void draw(SpriteBatch batch, ShapeRenderer shapes, BitmapFont font) {
        Player player = hud.getPlayer();
        viewport.apply();
        float width = viewport.getWorldWidth();
        float top = viewport.getWorldHeight() - Hud.MARGIN;
        float healthY = top - Hud.HEALTH_HEIGHT;
        float skillY = healthY - 34f;
        float bossX = (width - Hud.BOSS_WIDTH) / 2f;
        float bossY = top - Hud.BOSS_HEIGHT - 18f;
        float secondSkillX = Hud.MARGIN + Hud.SKILL_WIDTH + 12f;

        Gdx.gl.glEnable(GL20.GL_BLEND);
        shapes.setProjectionMatrix(viewport.getCamera().combined);
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        bar(shapes, Hud.MARGIN, healthY, Hud.HEALTH_WIDTH, Hud.HEALTH_HEIGHT, hud.getHealthRatio(), HEALTH);
        drawSkillBar(shapes, player.getPrimarySkill(), Hud.MARGIN, skillY);
        drawSkillBar(shapes, player.getSecondarySkill(), secondSkillX, skillY);
        if (hud.isBossBarVisible()) {
            bar(shapes, bossX, bossY, Hud.BOSS_WIDTH, Hud.BOSS_HEIGHT, hud.getBossHealthRatio(), BOSS);
        }
        shapes.end();

        batch.setProjectionMatrix(viewport.getCamera().combined);
        batch.begin();
        font.setColor(Color.WHITE);
        font.draw(batch, hud.getHealthText(), Hud.MARGIN + 6f, healthY + Hud.HEALTH_HEIGHT - 2f);
        font.draw(batch, Hud.skillText(hud.getPrimaryKey(), player.getPrimarySkill()), Hud.MARGIN, skillY + 22f);
        font.draw(batch, Hud.skillText(hud.getSecondaryKey(), player.getSecondarySkill()), secondSkillX, skillY + 22f);
        float rightX = width - Hud.MARGIN - 200f;
        font.draw(batch, hud.getCampsText(), rightX, top);
        float bonusY = top - 22f;
        for (String name : hud.getBonusNames()) {
            font.draw(batch, "+ " + name, rightX, bonusY);
            bonusY -= 18f;
        }
        if (hud.isBossBarVisible()) {
            font.draw(batch, hud.getBossName(), bossX, bossY + Hud.BOSS_HEIGHT + 16f);
        }
        if (hud.getMessage() != null) {
            font.setColor(MESSAGE);
            layout.setText(font, hud.getMessage());
            font.draw(batch, layout, (width - layout.width) / 2f, bossY - 24f);
            font.setColor(Color.WHITE);
        }
        batch.end();
    }

    private void drawSkillBar(ShapeRenderer shapes, Skill skill, float x, float y) {
        float ratio = Hud.skillReadyRatio(skill);
        bar(shapes, x, y, Hud.SKILL_WIDTH, Hud.SKILL_HEIGHT, ratio, ratio >= 1f ? READY : COOLDOWN);
    }

    private static void bar(ShapeRenderer shapes, float x, float y, float width, float height, float ratio,
                            Color color) {
        shapes.setColor(BACKGROUND);
        shapes.rect(x - 2f, y - 2f, width + 4f, height + 4f);
        shapes.setColor(color);
        shapes.rect(x, y, width * ratio, height);
    }
}
