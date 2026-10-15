package com.hallowedblades.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.hallowedblades.bonus.Bonus;
import com.hallowedblades.entities.GameCharacter;
import com.hallowedblades.entities.player.Player;
import com.hallowedblades.events.BossKilledEvent;
import com.hallowedblades.events.CampClearedEvent;
import com.hallowedblades.events.EventBus;
import com.hallowedblades.skills.Skill;

import java.util.ArrayList;
import java.util.List;

/**
 * In-game HUD: health bar, skills with their cooldown, camps left, active bonuses and the boss
 * health bar during the boss fight.
 *
 * <p>The camps and the boss come from the event bus (Observer pattern): the HUD listens to
 * {@link CampClearedEvent} and {@link BossKilledEvent} and never asks the stage. The player
 * values (health, skills, bonuses) are read every frame. The logic needs no window, so it is
 * tested; only {@link #draw} uses OpenGL.</p>
 */
public class Hud {

    public static final float MARGIN = 16f;
    public static final float HEALTH_WIDTH = 220f;
    public static final float HEALTH_HEIGHT = 16f;
    public static final float SKILL_WIDTH = 104f;
    public static final float SKILL_HEIGHT = 8f;
    public static final float BOSS_WIDTH = 420f;
    public static final float BOSS_HEIGHT = 14f;

    private static final Color BACKGROUND = new Color(0f, 0f, 0f, 0.6f);
    private static final Color HEALTH = new Color(0.85f, 0.15f, 0.2f, 1f);
    private static final Color READY = new Color(0.35f, 0.8f, 0.45f, 1f);
    private static final Color COOLDOWN = new Color(0.4f, 0.4f, 0.45f, 1f);
    private static final Color BOSS = new Color(1f, 0.5f, 0f, 1f);

    private final Player player;
    private final ScreenViewport viewport = new ScreenViewport();
    private final int totalCamps;
    private int campsCleared;
    private GameCharacter boss;
    private String bossName;

    /**
     * Creates the HUD and subscribes it to the game events.
     *
     * @param player     player to show
     * @param eventBus   event bus of the stage
     * @param totalCamps number of camps of the stage
     */
    public Hud(Player player, EventBus eventBus, int totalCamps) {
        this.player = player;
        this.totalCamps = totalCamps;
        eventBus.subscribe(CampClearedEvent.class, event -> campsCleared = event.campsCleared());
        eventBus.subscribe(BossKilledEvent.class, event -> hideBoss());
    }

    /**
     * Shows the boss health bar at the top of the screen. Called when the boss fight starts.
     *
     * @param boss boss to follow
     * @param name name shown above the bar
     */
    public void showBoss(GameCharacter boss, String name) {
        this.boss = boss;
        this.bossName = name;
    }

    /** Hides the boss health bar. */
    public void hideBoss() {
        boss = null;
        bossName = null;
    }

    /** @return true while the boss bar must be drawn */
    public boolean isBossBarVisible() {
        return boss != null && !boss.isDead();
    }

    /** @return boss health between 0 and 1, 0 when there is no boss */
    public float getBossHealthRatio() {
        return isBossBarVisible() ? ratio(boss.getHealth(), boss.getMaxHealth()) : 0f;
    }

    /** @return player health between 0 and 1 */
    public float getHealthRatio() {
        return ratio(player.getHealth(), player.getMaxHealth());
    }

    /** @return text written on the health bar, for example "PV 120 / 150" */
    public String getHealthText() {
        return String.format("PV %.0f / %.0f", player.getHealth(), player.getMaxHealth());
    }

    /** @return number of camps not cleared yet */
    public int getCampsLeft() {
        return Math.max(0, totalCamps - campsCleared);
    }

    /** @return text of the camps counter, for example "Camps restants : 2 / 3" */
    public String getCampsText() {
        return "Camps restants : " + getCampsLeft() + " / " + totalCamps;
    }

    /** @return names of the active bonuses, in the order they were taken */
    public List<String> getBonusNames() {
        List<String> names = new ArrayList<>();
        for (Bonus bonus : player.getBonuses()) {
            names.add(bonus.getName());
        }
        return names;
    }

    /**
     * @param key   key shown before the name ("A" or "E")
     * @param skill skill to describe, may be null
     * @return text of a skill, for example "[A] Charge  prete" or "[E] Tournoiement  3.2 s"
     */
    public static String skillText(String key, Skill skill) {
        if (skill == null) {
            return "[" + key + "] -";
        }
        String state = skill.isReady() ? "prete" : String.format("%.1f s", skill.getRemainingCooldown());
        return "[" + key + "] " + skill.getName() + "  " + state;
    }

    /**
     * @param skill skill to describe, may be null
     * @return part of the cooldown already done, between 0 and 1 (1 = ready)
     */
    public static float skillReadyRatio(Skill skill) {
        if (skill == null || skill.isReady() || skill.getCooldown() <= 0f) {
            return 1f;
        }
        return 1f - ratio(skill.getRemainingCooldown(), skill.getCooldown());
    }

    private static float ratio(float value, float max) {
        return max <= 0f ? 0f : Math.max(0f, Math.min(1f, value / max));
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
     * Draws the HUD over the game, in screen pixels.
     *
     * @param batch  batch used for the text
     * @param shapes shape renderer used for the bars
     * @param font   font of the texts
     */
    public void draw(SpriteBatch batch, ShapeRenderer shapes, BitmapFont font) {
        viewport.apply();
        float width = viewport.getWorldWidth();
        float top = viewport.getWorldHeight() - MARGIN;
        float healthY = top - HEALTH_HEIGHT;
        float skillY = healthY - 34f;
        float bossX = (width - BOSS_WIDTH) / 2f;
        float bossY = top - BOSS_HEIGHT - 18f;

        Gdx.gl.glEnable(GL20.GL_BLEND);
        shapes.setProjectionMatrix(viewport.getCamera().combined);
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        bar(shapes, MARGIN, healthY, HEALTH_WIDTH, HEALTH_HEIGHT, getHealthRatio(), HEALTH);
        drawSkillBar(shapes, player.getPrimarySkill(), MARGIN, skillY);
        drawSkillBar(shapes, player.getSecondarySkill(), MARGIN + SKILL_WIDTH + 12f, skillY);
        if (isBossBarVisible()) {
            bar(shapes, bossX, bossY, BOSS_WIDTH, BOSS_HEIGHT, getBossHealthRatio(), BOSS);
        }
        shapes.end();

        batch.setProjectionMatrix(viewport.getCamera().combined);
        batch.begin();
        font.setColor(Color.WHITE);
        font.draw(batch, getHealthText(), MARGIN + 6f, healthY + HEALTH_HEIGHT - 2f);
        font.draw(batch, skillText("A", player.getPrimarySkill()), MARGIN, skillY + 22f);
        font.draw(batch, skillText("E", player.getSecondarySkill()), MARGIN + SKILL_WIDTH + 12f, skillY + 22f);
        float rightX = width - MARGIN - 200f;
        font.draw(batch, getCampsText(), rightX, top);
        float bonusY = top - 22f;
        for (String name : getBonusNames()) {
            font.draw(batch, "+ " + name, rightX, bonusY);
            bonusY -= 18f;
        }
        if (isBossBarVisible()) {
            font.draw(batch, bossName, bossX, bossY + BOSS_HEIGHT + 16f);
        }
        batch.end();
    }

    private void drawSkillBar(ShapeRenderer shapes, Skill skill, float x, float y) {
        float ratio = skillReadyRatio(skill);
        bar(shapes, x, y, SKILL_WIDTH, SKILL_HEIGHT, ratio, ratio >= 1f ? READY : COOLDOWN);
    }

    private static void bar(ShapeRenderer shapes, float x, float y, float width, float height, float ratio,
                            Color color) {
        shapes.setColor(BACKGROUND);
        shapes.rect(x - 2f, y - 2f, width + 4f, height + 4f);
        shapes.setColor(color);
        shapes.rect(x, y, width * ratio, height);
    }
}
