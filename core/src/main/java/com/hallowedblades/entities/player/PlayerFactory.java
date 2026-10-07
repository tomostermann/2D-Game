package com.hallowedblades.entities.player;

/**
 * Creates the player of the chosen class (Factory pattern). The class choice screen and the
 * stage only know {@link PlayerClass}, never {@link Warrior} or {@link Assassin} directly.
 */
public final class PlayerFactory {

    private PlayerFactory() {
    }

    /**
     * Creates a player.
     *
     * @param playerClass chosen class
     * @param x           x coordinate of the center
     * @param y           y coordinate of the center
     * @return a new player of that class
     */
    public static Player create(PlayerClass playerClass, float x, float y) {
        return switch (playerClass) {
            case WARRIOR -> new Warrior(x, y);
            case ASSASSIN -> new Assassin(x, y);
        };
    }
}
