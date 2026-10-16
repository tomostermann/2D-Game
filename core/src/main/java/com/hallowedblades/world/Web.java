package com.hallowedblades.world;
import com.hallowedblades.entities.Entity;
import com.hallowedblades.entities.effects.StatusEffect;
import com.hallowedblades.entities.effects.StatusEffectType;
import com.hallowedblades.entities.player.Player;

/** Web dropped by the spiders. It slows the player while it stands on it. */
public class Web extends Entity {

    /** Size of the web. */
    public static final float SIZE = 32f;
    /** Slow applied to the player: -40 % speed. */
    public static final float SLOW = 0.4f;

    /**
     * Creates a web.
     *
     * @param x center x
     * @param y center y
     */
    public Web(float x, float y) {
        super(x, y, SIZE, SIZE);
    }

    @Override
    public void update(float delta) {
        if (world == null) {
            return;
        }
        Player player = world.getPlayer();
        if (player != null && getBounds().overlaps(player.getBounds())) {
            player.applyEffect(new StatusEffect(StatusEffectType.SLOW, SLOW, 0.2f));
        }
    }
}