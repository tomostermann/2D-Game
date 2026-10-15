package com.hallowedblades.bonus;
import com.hallowedblades.entities.player.Player;

public class SecondChance implements Bonus {
    public static final float HEALTH_RESTORED = 0.3f;
    private boolean used = false;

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

    public boolean isUsed() {
        return used;
    }
}