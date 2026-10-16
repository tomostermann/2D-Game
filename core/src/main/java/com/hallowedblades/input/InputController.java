package com.hallowedblades.input;

import com.badlogic.gdx.math.Vector2;

/**
 * Source of the player's commands. Implemented by {@code KeyboardMouseController} and
 * {@code GamepadController}; game code only depends on this interface.
 */
public interface InputController {

    /**
     * Reads the device state. Must be called once per frame, before any other method, so that
     * {@link #isJustPressed(GameAction)} works.
     */
    void update();

    /**
     * Returns the movement wanted by the player.
     *
     * @return a vector of length between 0 (no movement) and 1
     */
    Vector2 getMoveDirection();

    /**
     * Returns where the player is aiming.
     *
     * @param playerPosition center of the player, in world units
     * @return a normalized direction in world space, never zero
     */
    Vector2 getAimDirection(Vector2 playerPosition);

    /**
     * Tells if a command is held down.
     *
     * @param action command to test
     * @return true while the command is held
     */
    boolean isPressed(GameAction action);

    /**
     * Tells if a command was pressed during this frame only.
     *
     * @param action command to test
     * @return true only during the frame the command was pressed
     */
    boolean isJustPressed(GameAction action);
}
