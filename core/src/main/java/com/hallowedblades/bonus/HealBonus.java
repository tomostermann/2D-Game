package com.hallowedblades.bonus;

import com.hallowedblades.entities.player.Player;

/**
 * Instant heal of 25 % of the maximum health. It is used right away and not kept in the active
 * bonuses. Only offered when the player is hurt.
 */
public class HealBonus implements Bonus {

    /** Part of the maximum health healed. */
    public static final float PERCENT = 0.25f;

    /** Creates the heal bonus. */
    public HealBonus() {
    }

    @Override
    public String getName() {
        return "Soin";
    }

    @Override
    public String getDescription() {
        return "Rend 25 % des PV max";
    }

    @Override
    public BonusRarity getRarity() {
        return BonusRarity.STAT;
    }

    @Override
    public void apply(Player player) {
        player.heal(player.getMaxHealth() * PERCENT);
    }

    @Override
    public boolean isInstant() {
        return true;
    }

    @Override
    public boolean canBeOfferedTo(Player player) {
        return player.getHealth() < player.getMaxHealth();
    }
}
