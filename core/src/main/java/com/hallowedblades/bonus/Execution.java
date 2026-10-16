package com.hallowedblades.bonus;
import com.hallowedblades.entities.Damageable;
import com.hallowedblades.entities.player.Player;

/** Special bonus: more damage on enemies with low health. */
public class Execution implements Bonus {
    /** Health ratio under which the bonus works. */
    public static final float HEALTH_LIMIT = 0.2f;
    
    /** Damage multiplier on those enemies. */
    public static final float DAMAGE_BONUS = 1.5f;

    /** Creates the Execution bonus. */
    public Execution() {
    }

    @Override
    public String getName() {
        return "Execution";
    }

    @Override
    public String getDescription() {
        return "+50 % de degats sur les ennemis sous 20 % de PV";
    }
    @Override
    public BonusRarity getRarity() {
        return BonusRarity.SPECIAL;
    }

    @Override
    public void apply(Player player) {
    }
    @Override
    public float modifyOutgoingDamage(Player player, Damageable target, float damage) {
        if (target.getHealth() < target.getMaxHealth() * HEALTH_LIMIT) {
            return damage * DAMAGE_BONUS;
        }
        return damage;
    }
}