package com.hallowedblades.input;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.hallowedblades.settings.ControlMode;
import com.hallowedblades.settings.Settings;

/**
 * Keyboard / mouse and gamepad at the same time, switching to the last one used.
 *
 * <p>It is itself an {@link InputController} that wraps the two others: the
 * game and the menus do not know which device is used. Buttons work from both devices at any
 * time; movement and aim come from the device used last, and {@link Settings#getControlMode()}
 * is updated so the rest of the game can show the right hints.</p>
 */
public class AutoInputController implements InputController {

    private final KeyboardMouseController keyboard;
    private final GamepadController gamepad;
    private final Settings settings;
    private boolean usingGamepad;

    /**
     * Creates the Auto input controller.
     *
     * @param keyboard keyboard and mouse controls
     * @param gamepad  gamepad controls
     * @param settings settings, whose control mode follows the device used
     */
    public AutoInputController(KeyboardMouseController keyboard, GamepadController gamepad, Settings settings) {
        this.keyboard = keyboard;
        this.gamepad = gamepad;
        this.settings = settings;
        this.usingGamepad = settings.getControlMode() == ControlMode.GAMEPAD;
    }

    /**
     * Creates the controls used by the screens: keyboard / mouse and any gamepad.
     *
     * @param settings settings of the game (keys, control mode)
     * @param viewport viewport used to turn the mouse position into world coordinates
     * @return the controller for the screen
     */
    public static AutoInputController create(Settings settings, Viewport viewport) {
        return new AutoInputController(new KeyboardMouseController(settings, viewport),
            new GamepadController(new GdxGamepad()), settings);
    }

    @Override
    public void update() {
        keyboard.update();
        gamepad.update();
        if (gamepad.hasActivity()) {
            usingGamepad = true;
        } else if (keyboard.hasActivity()) {
            usingGamepad = false;
        }
        settings.setControlMode(usingGamepad ? ControlMode.GAMEPAD : ControlMode.KEYBOARD_MOUSE);
    }

    @Override
    public Vector2 getMoveDirection() {
        return usingGamepad ? gamepad.getMoveDirection() : keyboard.getMoveDirection();
    }

    @Override
    public Vector2 getAimDirection(Vector2 playerPosition) {
        return usingGamepad ? gamepad.getAimDirection(playerPosition) : keyboard.getAimDirection(playerPosition);
    }

    @Override
    public boolean isPressed(GameAction action) {
        return keyboard.isPressed(action) || gamepad.isPressed(action);
    }

    @Override
    public boolean isJustPressed(GameAction action) {
        return keyboard.isJustPressed(action) || gamepad.isJustPressed(action);
    }

    /**
     * Returns true if the gamepad was the last device used.
     *
     * @return true if the gamepad was the last device used
     */
    public boolean isUsingGamepad() {
        return usingGamepad;
    }
}
