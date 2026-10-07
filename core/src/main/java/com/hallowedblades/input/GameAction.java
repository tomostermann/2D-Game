package com.hallowedblades.input;

/**
 * Every command the game understands, whatever the device.
 *
 * <p>Game code asks "is ATTACK pressed?" and never "is the left button pressed?". This lets
 * the player rebind keys and switch between keyboard/mouse and gamepad.</p>
 */
public enum GameAction {
    /** Move up (keyboard only, the gamepad uses the left stick). */
    MOVE_UP,
    /** Move down (keyboard only). */
    MOVE_DOWN,
    /** Move left (keyboard only). */
    MOVE_LEFT,
    /** Move right (keyboard only). */
    MOVE_RIGHT,
    /** Basic attack: left click / RT. */
    ATTACK,
    /** First skill: A / LB. */
    SKILL_PRIMARY,
    /** Second skill: E / RB. */
    SKILL_SECONDARY,
    /** Pause: Escape / Menu. */
    PAUSE,
    /** Validate in menus: Enter / A. */
    CONFIRM,
    /** Go back in menus: Escape / B. */
    BACK,
    /** Debug mode: kill the current boss. */
    DEBUG_KILL_BOSS,
    /** Debug mode: kill the player. */
    DEBUG_DIE
}
