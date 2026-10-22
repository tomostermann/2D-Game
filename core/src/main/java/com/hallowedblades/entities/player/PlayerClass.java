package com.hallowedblades.entities.player;

/**
 * Class chosen by the player at the start of a run.
 */
public enum PlayerClass {
    /** Melee, high health, medium damage. */
    WARRIOR("Guerrier"),
    /** Melee, fast and fragile, high damage. */
    ASSASSIN("Assassin");

    private final String displayName;

    PlayerClass(String displayName) {
        this.displayName = displayName;
    }

    /**
     * Returns the name shown to the player.
     *
     * @return name shown to the player
     */
    public String getDisplayName() {
        return displayName;
    }
}
