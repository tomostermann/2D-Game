package com.hallowedblades.input;

/**
 * Buttons of a gamepad, named after their position (Xbox names, PlayStation in brackets).
 * The real button numbers depend on the brand and are found by {@link GdxGamepad}.
 */
public enum GamepadButton {
    /** Bottom face button: A (Cross). */
    A,
    /** Right face button: B (Circle). */
    B,
    /** Left face button: X (Square). */
    X,
    /** Top face button: Y (Triangle). */
    Y,
    /** Start / Menu (Options). */
    START,
    /** Back / View (Share). */
    BACK,
    /** Left bumper: LB (L1). */
    LEFT_BUMPER,
    /** Right bumper: RB (R1). */
    RIGHT_BUMPER,
    /** Left trigger: LT (L2). */
    LEFT_TRIGGER,
    /** Right trigger: RT (R2). */
    RIGHT_TRIGGER,
    /** D-pad up. */
    DPAD_UP,
    /** D-pad down. */
    DPAD_DOWN,
    /** D-pad left. */
    DPAD_LEFT,
    /** D-pad right. */
    DPAD_RIGHT
}
