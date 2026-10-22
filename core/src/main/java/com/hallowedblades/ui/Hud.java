package com.hallowedblades.ui;

import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.hallowedblades.bonus.Bonus;
import com.hallowedblades.input.AutoInputController;
import com.hallowedblades.input.GamepadController;
import com.hallowedblades.input.InputController;
import com.hallowedblades.bonus.SecondChance;
import com.hallowedblades.entities.GameCharacter;
import com.hallowedblades.entities.player.Player;
import com.hallowedblades.events.BossKilledEvent;
import com.hallowedblades.events.CampClearedEvent;
import com.hallowedblades.events.EventBus;
import com.hallowedblades.skills.Skill;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * In-game HUD: health bar, skills with their cooldown, camps left, active bonuses and the boss
 * health bar during the boss fight.
 *
 * <p>The camps and the boss come from the event bus: it listens to
 * {@link CampClearedEvent} and {@link BossKilledEvent} and never asks the stage. The player
 * values (health, skills, bonuses) are read every frame. This class holds the logic and is tested
 * without a window; the drawing is in {@link HudRenderer}.</p>
 */
public class Hud {

    /** Space between the HUD and the window border. */
    public static final float MARGIN = 16f;
    /** Width of the health bar. */
    public static final float HEALTH_WIDTH = 220f;
    /** Height of the health bar. */
    public static final float HEALTH_HEIGHT = 16f;
    /** Width of a skill bar. */
    public static final float SKILL_WIDTH = 104f;
    /** Height of a skill bar. */
    public static final float SKILL_HEIGHT = 8f;
    /** Width of the boss bar. */
    public static final float BOSS_WIDTH = 420f;
    /** Height of the boss bar. */
    public static final float BOSS_HEIGHT = 14f;
    /** Time a message stays at the top of the screen, in seconds. */
    public static final float MESSAGE_TIME = 2.5f;
    /** Message shown when the Second chance bonus saves the player. */
    public static final String SECOND_CHANCE_MESSAGE = "Seconde chance ! Retour a 30 % de PV";
    /** Added after the name of a Second chance that was already used. */
    public static final String USED_SUFFIX = " (utilisee)";

    private final Player player;
    private final HudRenderer renderer = new HudRenderer(this);
    private final int totalCamps;
    private int campsCleared;
    private GameCharacter boss;
    private String bossName;
    private String message;
    private float messageTimeLeft;
    private boolean secondChanceSeen;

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

    /**
     * Returns true while the boss bar must be drawn.
     *
     * @return true while the boss bar must be drawn
     */
    public boolean isBossBarVisible() {
        return boss != null && !boss.isDead();
    }

    /**
     * Returns the boss health between 0 and 1, 0 when there is no boss.
     *
     * @return boss health between 0 and 1, 0 when there is no boss
     */
    public float getBossHealthRatio() {
        return isBossBarVisible() ? ratio(boss.getHealth(), boss.getMaxHealth()) : 0f;
    }

    /**
     * Returns the player health between 0 and 1.
     *
     * @return player health between 0 and 1
     */
    public float getHealthRatio() {
        return ratio(player.getHealth(), player.getMaxHealth());
    }

    /**
     * Returns the text written on the health bar, for example "PV 120 / 150".
     *
     * @return text written on the health bar, for example "PV 120 / 150"
     */
    public String getHealthText() {
        return String.format(Locale.ROOT, "PV %.0f / %.0f", player.getHealth(), player.getMaxHealth());
    }

    /**
     * Returns the number of camps not cleared yet.
     *
     * @return number of camps not cleared yet
     */
    public int getCampsLeft() {
        return Math.max(0, totalCamps - campsCleared);
    }

    /**
     * Returns the text of the camps counter, for example "Camps restants : 2 / 3".
     *
     * @return text of the camps counter, for example "Camps restants : 2 / 3"
     */
    public String getCampsText() {
        return "Camps restants : " + getCampsLeft() + " / " + totalCamps;
    }

    /**
     * Updates the timed message, and shows one when the Second chance bonus has just saved the
     * player. Called every frame while the game runs.
     *
     * @param delta time since the last frame, in seconds
     */
    public void update(float delta) {
        if (messageTimeLeft > 0f) {
            messageTimeLeft -= delta;
            if (messageTimeLeft <= 0f) {
                message = null;
            }
        }
        if (!secondChanceSeen && isSecondChanceUsed()) {
            secondChanceSeen = true;
            showMessage(SECOND_CHANCE_MESSAGE);
        }
    }

    /**
     * Shows a message at the top of the screen for {@link #MESSAGE_TIME} seconds.
     *
     * @param text message to show
     */
    public void showMessage(String text) {
        message = text;
        messageTimeLeft = MESSAGE_TIME;
    }

    /**
     * Returns the message shown at the top of the screen.
     *
     * @return the message, or null when there is none
     */
    public String getMessage() {
        return message;
    }

    private boolean isSecondChanceUsed() {
        for (Bonus bonus : player.getBonuses()) {
            if (bonus instanceof SecondChance secondChance && secondChance.isUsed()) {
                return true;
            }
        }
        return false;
    }

    /**
     * Returns the names of the active bonuses, in the order they were taken.
     *
     * @return names of the active bonuses, in the order they were taken
     */
    public List<String> getBonusNames() {
        List<String> names = new ArrayList<>();
        for (Bonus bonus : player.getBonuses()) {
            boolean used = bonus instanceof SecondChance secondChance && secondChance.isUsed();
            names.add(used ? bonus.getName() + USED_SUFFIX : bonus.getName());
        }
        return names;
    }

    /**
     * Tells if the player is playing with a gamepad, to show the gamepad buttons instead of the
     * keys.
     *
     * @return true if the last device used is a gamepad
     */
    public boolean isUsingGamepad() {
        InputController input = player.getInput();
        return input instanceof GamepadController
            || input instanceof AutoInputController auto && auto.isUsingGamepad();
    }

    /**
     * Returns the key or button of the first skill, for the device in use.
     *
     * @return "LB" with a gamepad, "A" with the keyboard
     */
    public String getPrimaryKey() {
        return isUsingGamepad() ? "LB" : "A";
    }

    /**
     * Returns the key or button of the second skill, for the device in use.
     *
     * @return "RB" with a gamepad, "E" with the keyboard
     */
    public String getSecondaryKey() {
        return isUsingGamepad() ? "RB" : "E";
    }

    /**
     * Gives the text shown for a skill.
     *
     * @param key   key shown before the name ("A", "E", "LB" or "RB")
     * @param skill skill to describe, may be null
     * @return text of a skill, for example "[A] Charge  prete" or "[E] Tournoiement  3.2 s"
     */
    public static String skillText(String key, Skill skill) {
        if (skill == null) {
            return "[" + key + "] -";
        }
        String state = skill.isReady() ? "prete" : String.format(Locale.ROOT, "%.1f s", skill.getRemainingCooldown());
        return "[" + key + "] " + skill.getName() + "  " + state;
    }

    /**
     * Gives how much of the cooldown of a skill is done.
     *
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
        renderer.resize(width, height);
    }

    /**
     * Draws the HUD over the game. The drawing itself is in {@link HudRenderer}.
     *
     * @param batch  batch used for the text
     * @param shapes shape renderer used for the bars
     * @param font   font of the texts
     */
    public void draw(SpriteBatch batch, ShapeRenderer shapes, BitmapFont font) {
        renderer.draw(batch, shapes, font);
    }

    /**
     * Returns the boss name shown above its bar, null when hidden.
     *
     * @return the boss name shown above its bar, null when hidden
     */
    public String getBossName() {
        return bossName;
    }

    /**
     * Returns the player shown by the HUD.
     *
     * @return the player shown by the HUD
     */
    public Player getPlayer() {
        return player;
    }
}
