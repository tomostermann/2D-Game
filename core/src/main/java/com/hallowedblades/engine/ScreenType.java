package com.hallowedblades.engine;

/**
 * Full screens of the game. Pause and bonus choice are not screens but overlays drawn on top of
 * the game screen, so the run is not lost while they are open.
 */
public enum ScreenType {
    /** Title menu. */
    MAIN_MENU,
    /** Warrior / Assassin choice. */
    CLASS_SELECT,
    /** Volume, controls, keys, difficulty. */
    OPTIONS,
    /** The game itself. */
    GAME,
    /** Victory or game over. */
    END
}
