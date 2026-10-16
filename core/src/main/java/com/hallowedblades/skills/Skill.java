package com.hallowedblades.skills;

import com.hallowedblades.entities.player.Player;

/**
 * Active skill of a player (Strategy pattern): Charge, Whirlwind, Shurikens, Shuriken circle.
 *
 * <p>The player only knows this interface, so a class gets its skills without knowing how they
 * work. Cooldowns must be multiplied by {@code user.getStats().getCooldownMultiplier()}.</p>
 */
public interface Skill {

    /**
     * Returns the name shown in the HUD.
     *
     * @return the name shown in the HUD
     */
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
     * Tells if the player cannot use the basic attack right now.
     *
     * @return true while the skill prevents the basic attack (Whirlwind). False by default.
     */
    default boolean blocksBasicAttack() {
        return false;
    }

    /**
     * Returns true if the skill can be used.
     *
     * @return true if the skill can be used
     */
    boolean isReady();

    /**
     * Returns the full cooldown, in seconds, used by the HUD.
     *
     * @return the full cooldown, in seconds, used by the HUD
     */
    float getCooldown();

    /**
     * Returns the time left before the skill is ready, in seconds, 0 when ready.
     *
     * @return the time left before the skill is ready, in seconds, 0 when ready
     */
    float getRemainingCooldown();
}
