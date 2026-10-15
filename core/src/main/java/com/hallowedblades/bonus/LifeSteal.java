package com.hallowedblades.bonus;
import com.hallowedblades.entities.Damageable;
import com.hallowedblades.entities.player.Player;

public class LifeSteal implements Bonus {
    public static final float PERCENT = 0.05f;

    @Override
    public String getName() {
        return "Vol de vie";}

    @Override
    public String getDescription() {
        return "Rend 5 % des degats infliges en PV";
    }
    @Override
    public BonusRarity getRarity() {
        return BonusRarity.SPECIAL;
    }

    @Override
    public void apply(Player player) {
    }

    @Override
    public void onDamageDealt(Player player, Damageable target, float dealt) {
        player.heal(dealt * PERCENT);
    }
}