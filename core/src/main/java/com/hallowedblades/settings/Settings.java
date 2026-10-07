package com.hallowedblades.settings;

import com.badlogic.gdx.Input;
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

    private ControlMode controlMode = ControlMode.KEYBOARD_MOUSE;
    private Difficulty difficulty = Difficulty.NORMAL;
    private final Map<GameAction, Integer> keyBindings = new EnumMap<>(GameAction.class);

    /** Creates the default settings. */
    public Settings() {
        resetKeyBindings();
    }

    /** Restores the default keys: ZQSD, A / E, Escape, Enter, F1 / F2 for debug (AZERTY). */
    public void resetKeyBindings() {
        keyBindings.clear();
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

    /** @return the device used to play */
    public ControlMode getControlMode() {
        return controlMode;
    }

    /** @param controlMode the device used to play */
    public void setControlMode(ControlMode controlMode) {
        this.controlMode = controlMode;
    }

    /** @return the difficulty */
    public Difficulty getDifficulty() {
        return difficulty;
    }

    /** @param difficulty the difficulty */
    public void setDifficulty(Difficulty difficulty) {
        this.difficulty = difficulty;
    }
}
