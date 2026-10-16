package com.hallowedblades.bonus;
import com.hallowedblades.entities.player.Player;

/** Special bonus: once per run, the player survives a lethal hit with part of its health. */
public class SecondChance implements Bonus {
    /** Part of the maximum health given back. */
    public static final float HEALTH_RESTORED = 0.3f;
    private boolean used = false;

    /** Creates the Second chance bonus. */
    public SecondChance() {
    }

    @Override
    public String getName() {
        return "Seconde chance";
    }

    @Override
    public String getDescription() {
        return "Revient a 30 % de PV une seule fois";
    }

    @Override
    public BonusRarity getRarity() {
        return BonusRarity.SPECIAL;
    }

    @Override
    public void apply(Player player) {
    }

    @Override
    public boolean onLethalDamage(Player player) {
        if (used) {
            return false;
        }
        used = true;
        player.heal(player.getMaxHealth() * HEALTH_RESTORED);
        return true;
    }

    /**
     * Tells if the second chance was already used.
     *
     * @return true once used
     */
    public boolean isUsed() {
        return used;
    }
}