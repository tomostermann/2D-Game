package com.hallowedblades.skills;

import com.hallowedblades.entities.player.Player;

/**
 * Active skill of a player (Strategy pattern): Charge, Whirlwind, Shurikens, Shuriken circle.
 *
 * <p>The player only knows this interface, so a class gets its skills without knowing how they
 * work. Cooldowns must be multiplied by {@code user.getStats().getCooldownMultiplier()}.</p>
 */
public interface Skill {

    /** @return the name shown in the HUD */
    String getName();

    /**
     * Starts the skill if it is ready.
     *
     * @param user player using the skill, its world is {@code user.getWorld()}
     * @return true if the skill started, false if it was on cooldown
     */
    boolean activate(Player user);

    /**
     * Updates the cooldown and the running effect. Called every frame by the player.
     *
     * @param delta time since the last frame, in seconds
     */
    void update(float delta);

    /**
     * @return true while the skill prevents the basic attack (Whirlwind). False by default.
     */
    default boolean blocksBasicAttack() {
        return false;
    }

    /** @return true if the skill can be used */
    boolean isReady();

    /** @return the full cooldown, in seconds, used by the HUD */
    float getCooldown();

    /** @return the time left before the skill is ready, in seconds, 0 when ready */
    float getRemainingCooldown();
}
