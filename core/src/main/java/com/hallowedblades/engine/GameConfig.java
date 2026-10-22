package com.hallowedblades.engine;

/**
 * Global constants of the game.
 *
 * <p>World unit: 1 unit = 1 pixel of the original art (Ninja Adventure, 16 x 16 tiles). The
 * camera shows a fixed {@link #VIEWPORT_WIDTH} x {@link #VIEWPORT_HEIGHT} area, scaled to the
 * window (x4 in 1280 x 720, x6 in 1920 x 1080), so the game looks the same at any resolution.</p>
 */
public final class GameConfig {

    /** Width of the visible area, in world units. */
    public static final float VIEWPORT_WIDTH = 320f;
    /** Height of the visible area, in world units (16:9). */
    public static final float VIEWPORT_HEIGHT = 180f;
    /** Size of a map tile, in world units. */
    public static final int TILE_SIZE = 16;
    /** Number of stages in a run. */
    public static final int TOTAL_STAGES = 2;
    /** Number of bonuses proposed after a camp. */
    public static final int BONUS_CHOICES = 3;

    private GameConfig() {
    }
}
