package com.hallowedblades.settings;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Preferences;
import com.hallowedblades.input.GameAction;

import java.util.EnumMap;
import java.util.Map;

/**
 * Options of the game, shared by the menus and the input.
 *
 * <p>Code reads the values when it needs them (every frame if necessary) instead of copying
 * them, so a change in the options applies immediately.</p>
 *
 * <p>Key codes are LibGDX {@link Input.Keys} codes, which follow the <b>physical</b> position
 * of keys on a QWERTY keyboard: {@code Keys.W} is the Z key on an AZERTY keyboard. The mouse
 * button of {@link GameAction#ATTACK} is handled by the keyboard/mouse controller, not here.</p>
 */
public final class Settings {

    /** Name of the file where the settings are saved. */
    public static final String PREFERENCES_NAME = "hallowed-blades";

    private ControlMode controlMode = ControlMode.KEYBOARD_MOUSE;
    private Difficulty difficulty = Difficulty.NORMAL;
    private final Map<GameAction, Integer> keyBindings = new EnumMap<>(GameAction.class);
    private float masterVolume = 1f;
    private float musicVolume = 0.7f;
    private float soundVolume = 0.8f;
    private boolean arrowKeys = false;

    /** Creates the default settings. */
    public Settings() {
        resetKeyBindings();
    }

    /** Restores the default keys: ZQSD, A / E, Escape, Enter, F1 / F2 for debug (AZERTY). */
    public void resetKeyBindings() {
        keyBindings.clear();
        arrowKeys = false;
        keyBindings.put(GameAction.MOVE_UP, Input.Keys.W);
        keyBindings.put(GameAction.MOVE_DOWN, Input.Keys.S);
        keyBindings.put(GameAction.MOVE_LEFT, Input.Keys.A);
        keyBindings.put(GameAction.MOVE_RIGHT, Input.Keys.D);
        keyBindings.put(GameAction.SKILL_PRIMARY, Input.Keys.Q);
        keyBindings.put(GameAction.SKILL_SECONDARY, Input.Keys.E);
        keyBindings.put(GameAction.PAUSE, Input.Keys.ESCAPE);
        keyBindings.put(GameAction.CONFIRM, Input.Keys.ENTER);
        keyBindings.put(GameAction.BACK, Input.Keys.ESCAPE);
        keyBindings.put(GameAction.DEBUG_KILL_BOSS, Input.Keys.F1);
        keyBindings.put(GameAction.DEBUG_DIE, Input.Keys.F2);
    }

    /**
     * Gives the key bound to a command.
     *
     * @param action command
     * @return the key bound to it, or {@link Input.Keys#UNKNOWN} if none
     */
    public int getKey(GameAction action) {
        return keyBindings.getOrDefault(action, Input.Keys.UNKNOWN);
    }

    /**
     * Binds a key to a command.
     *
     * @param action  command
     * @param keyCode LibGDX key code
     */
    public void setKey(GameAction action, int keyCode) {
        keyBindings.put(action, keyCode);
    }

    /**
     * Returns the device used to play.
     *
     * @return the device used to play
     */
    public ControlMode getControlMode() {
        return controlMode;
    }

    /**
     * Sets the device used to play.
     *
     * @param controlMode the device used to play
     */
    public void setControlMode(ControlMode controlMode) {
        this.controlMode = controlMode;
    }

    /**
     * Returns the difficulty.
     *
     * @return the difficulty
     */
    public Difficulty getDifficulty() {
        return difficulty;
    }

    /**
     * Sets the difficulty.
     *
     * @param difficulty the difficulty
     */
    public void setDifficulty(Difficulty difficulty) {
        this.difficulty = difficulty;
    }

    /**
     * Returns the general volume, between 0 and 1.
     *
     * @return general volume, between 0 and 1
     */
    public float getMasterVolume() {
        return masterVolume;
    }

    /**
     * Sets the general volume.
     *
     * @param volume general volume, kept between 0 and 1
     */
    public void setMasterVolume(float volume) {
        masterVolume = clampVolume(volume);
    }

    /**
     * Returns the music volume, between 0 and 1.
     *
     * @return music volume, between 0 and 1
     */
    public float getMusicVolume() {
        return musicVolume;
    }

    /**
     * Sets the music volume.
     *
     * @param volume music volume, kept between 0 and 1
     */
    public void setMusicVolume(float volume) {
        musicVolume = clampVolume(volume);
    }

    /**
     * Returns the sound effects volume, between 0 and 1.
     *
     * @return sound effects volume, between 0 and 1
     */
    public float getSoundVolume() {
        return soundVolume;
    }

    /**
     * Sets the sound effects volume.
     *
     * @param volume sound effects volume, kept between 0 and 1
     */
    public void setSoundVolume(float volume) {
        soundVolume = clampVolume(volume);
    }

    /**
     * Returns the volume to give to the music: general volume times music volume.
     *
     * @return volume to give to the music: general volume times music volume
     */
    public float getEffectiveMusicVolume() {
        return masterVolume * musicVolume;
    }

    /**
     * Returns the volume to give to the sound effects: general volume times sound volume.
     *
     * @return volume to give to the sound effects: general volume times sound volume
     */
    public float getEffectiveSoundVolume() {
        return masterVolume * soundVolume;
    }

    private static float clampVolume(float volume) {
        return Math.max(0f, Math.min(1f, volume));
    }

    /**
     * Tells if the player moves with the arrow keys.
     *
     * @return true for the arrows, false for ZQSD
     */
    public boolean usesArrowKeys() {
        return arrowKeys;
    }

    /**
     * Chooses the movement keys: the arrows or ZQSD.
     *
     * @param arrowKeys true for the arrows
     */
    public void setArrowKeys(boolean arrowKeys) {
        this.arrowKeys = arrowKeys;
        if (arrowKeys) {
            keyBindings.put(GameAction.MOVE_UP, Input.Keys.UP);
            keyBindings.put(GameAction.MOVE_DOWN, Input.Keys.DOWN);
            keyBindings.put(GameAction.MOVE_LEFT, Input.Keys.LEFT);
            keyBindings.put(GameAction.MOVE_RIGHT, Input.Keys.RIGHT);
        } else {
            keyBindings.put(GameAction.MOVE_UP, Input.Keys.W);
            keyBindings.put(GameAction.MOVE_DOWN, Input.Keys.S);
            keyBindings.put(GameAction.MOVE_LEFT, Input.Keys.A);
            keyBindings.put(GameAction.MOVE_RIGHT, Input.Keys.D);
        }
    }

    /** Saves the settings on the computer. Does nothing without a running game (tests). */
    public void save() {
        if (Gdx.app == null) {
            return;
        }
        Preferences preferences = Gdx.app.getPreferences(PREFERENCES_NAME);
        preferences.putFloat("masterVolume", masterVolume);
        preferences.putFloat("musicVolume", musicVolume);
        preferences.putFloat("soundVolume", soundVolume);
        preferences.putString("difficulty", difficulty.name());
        preferences.putBoolean("arrowKeys", arrowKeys);
        preferences.flush();
    }

    /** Loads the saved settings. Does nothing without a running game (tests). */
    public void load() {
        if (Gdx.app == null) {
            return;
        }
        Preferences preferences = Gdx.app.getPreferences(PREFERENCES_NAME);
        setMasterVolume(preferences.getFloat("masterVolume", masterVolume));
        setMusicVolume(preferences.getFloat("musicVolume", musicVolume));
        setSoundVolume(preferences.getFloat("soundVolume", soundVolume));
        difficulty = Difficulty.valueOf(preferences.getString("difficulty", difficulty.name()));
        setArrowKeys(preferences.getBoolean("arrowKeys", arrowKeys));
    }
}