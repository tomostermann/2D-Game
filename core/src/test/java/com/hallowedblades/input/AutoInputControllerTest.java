package com.hallowedblades.input;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.math.Vector2;
import com.hallowedblades.settings.ControlMode;
import com.hallowedblades.settings.Settings;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AutoInputControllerTest {

    private final FakeInput keys = new FakeInput();
    private final FakeGamepad pad = new FakeGamepad();
    private final Settings settings = new Settings();
    private final AutoInputController input = new AutoInputController(
        new KeyboardMouseController(keys.asInput(), settings, screen -> screen),
        new GamepadController(pad), settings);

    @Test
    void startsOnKeyboard() {
        input.update();

        assertFalse(input.isUsingGamepad());
        assertEquals(ControlMode.KEYBOARD_MOUSE, settings.getControlMode());
    }

    @Test
    void usingTheGamepadSwitchesToIt() {
        input.update();
        pad.stick(GamepadAxis.LEFT_X, 1f);

        input.update();

        assertTrue(input.isUsingGamepad());
        assertEquals(ControlMode.GAMEPAD, settings.getControlMode());
        assertEquals(new Vector2(1, 0), input.getMoveDirection());
    }

    @Test
    void usingTheKeyboardSwitchesBack() {
        input.update();
        pad.stick(GamepadAxis.LEFT_X, 1f);
        input.update();
        pad.stick(GamepadAxis.LEFT_X, 0f);

        keys.press(Input.Keys.A);
        input.update();

        assertFalse(input.isUsingGamepad());
        assertEquals(-1f, input.getMoveDirection().x, 0.001f);
    }

    @Test
    void movingTheMouseSwitchesBackToo() {
        input.update();
        pad.press(GamepadButton.A);
        input.update();
        pad.release(GamepadButton.A);

        keys.moveMouse(50, 50);
        input.update();

        assertFalse(input.isUsingGamepad());
    }

    @Test
    void buttonsWorkFromBothDevices() {
        input.update();
        pad.press(GamepadButton.A);
        input.update();
        assertTrue(input.isJustPressed(GameAction.CONFIRM));

        pad.release(GamepadButton.A);
        input.update();
        keys.press(Input.Keys.ENTER);
        input.update();
        assertTrue(input.isJustPressed(GameAction.CONFIRM));
        assertTrue(input.isPressed(GameAction.CONFIRM));
    }

    @Test
    void aimFollowsTheDeviceUsed() {
        keys.moveMouse(0, 10);
        input.update();
        assertEquals(new Vector2(0, 1), input.getAimDirection(new Vector2()));

        pad.stick(GamepadAxis.RIGHT_X, 1f);
        input.update();
        assertEquals(new Vector2(1, 0), input.getAimDirection(new Vector2()));
    }

    @Test
    void startsOnGamepadIfTheSettingsSaySo() {
        Settings gamepadSettings = new Settings();
        gamepadSettings.setControlMode(ControlMode.GAMEPAD);

        AutoInputController other = new AutoInputController(
            new KeyboardMouseController(keys.asInput(), gamepadSettings, screen -> screen),
            new GamepadController(pad), gamepadSettings);

        assertTrue(other.isUsingGamepad());
    }
}
