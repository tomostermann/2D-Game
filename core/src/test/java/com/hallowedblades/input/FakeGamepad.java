package com.hallowedblades.input;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/**
 * Gamepad driven by the test: buttons and sticks are set by hand.
 */
final class FakeGamepad implements Gamepad {

    boolean connected = true;
    final Set<GamepadButton> buttons = EnumSet.noneOf(GamepadButton.class);
    final Map<GamepadAxis, Float> axes = new EnumMap<>(GamepadAxis.class);

    void press(GamepadButton button) {
        buttons.add(button);
    }

    void release(GamepadButton button) {
        buttons.remove(button);
    }

    void stick(GamepadAxis axis, float value) {
        axes.put(axis, value);
    }

    @Override
    public boolean isConnected() {
        return connected;
    }

    @Override
    public boolean isPressed(GamepadButton button) {
        return buttons.contains(button);
    }

    @Override
    public float getAxis(GamepadAxis axis) {
        return axes.getOrDefault(axis, 0f);
    }
}
