package com.hallowedblades.input;

/**
 * What the game needs from a gamepad, whatever its brand. Implemented by {@link GdxGamepad}
 * with the gdx-controllers library, and by a fake gamepad in the tests.
 */
public interface Gamepad {

    /**
     * Returns true if a gamepad is plugged in.
     *
     * @return true if a gamepad is plugged in
     */
    boolean isConnected();

    /**
     * Tells if a button is held down.
     *
     * @param button button to read
     * @return true while the button is held
     */
    boolean isPressed(GamepadButton button);

    /**
     * Reads the position of a stick or trigger.
     *
     * @param axis axis to read
     * @return position of the axis, between -1 and 1
     */
    float getAxis(GamepadAxis axis);
}
