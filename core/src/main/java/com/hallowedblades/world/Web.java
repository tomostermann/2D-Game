package com.hallowedblades.world;
import com.hallowedblades.entities.Entity;
import com.hallowedblades.entities.effects.StatusEffect;
import com.hallowedblades.entities.effects.StatusEffectType;
import com.hallowedblades.entities.player.Player;

public class Web extends Entity {

    public static final float SIZE = 32f;
    public static final float SLOW = 0.4f;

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