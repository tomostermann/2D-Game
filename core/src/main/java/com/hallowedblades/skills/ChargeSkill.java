package com.hallowedblades.skills;

import com.hallowedblades.entities.effects.StatusEffect;
import com.hallowedblades.entities.effects.StatusEffectType;
import com.hallowedblades.entities.player.Player;

/**
 * Warrior skill 1 (A / LB), like Garen's Q: the warrior moves 50 % faster for 2 seconds and
 * his next basic attack deals 150 % damage. The empowered attack is a normal basic attack:
 * it needs a target in the attack zone and starts the usual attack cooldown. Hitting with it
 * ends the charge; if no enemy is hit within 2 seconds, the bonus is lost.
 */
public class ChargeSkill implements Skill {

    /** Cooldown, in seconds, before the cooldown bonuses. */
    public static final float COOLDOWN = 3f;
    /** Duration of the speed boost, in seconds. */
    public static final float DURATION = 2f;
    /** Speed boost: +50 %. */
    public static final float SPEED_BONUS = 0.5f;
    /** Damage multiplier of the next basic attack. */
    public static final float DAMAGE_MULTIPLIER = 1.5f;

    private Player user;
    private float remainingCooldown;
    private float remainingCharge;

    /** Creates the Charge skill, ready to use. */
    public ChargeSkill() {
    }

    @Override
    public String getName() {
        return "Charge";
    }

    @Override
    public boolean activate(Player user) {
        if (!isReady()) {
            return false;
        }
        this.user = user;
        remainingCooldown = COOLDOWN * user.getStats().getCooldownMultiplier();
        remainingCharge = DURATION;
        user.applyEffect(new StatusEffect(StatusEffectType.SPEED_BOOST, SPEED_BONUS, DURATION));
        user.empowerNextAttack(DAMAGE_MULTIPLIER);
        return true;
    }

    @Override
    public void update(float delta) {
        remainingCooldown = Math.max(0f, remainingCooldown - delta);
        if (!isCharging()) {
            return;
        }
        remainingCharge -= delta;
        if (remainingCharge <= 0f || !user.isNextAttackEmpowered()) {
            stopCharge();
        }
    }

    private void stopCharge() {
        remainingCharge = 0f;
        user.removeEffect(StatusEffectType.SPEED_BOOST);
        user.clearEmpoweredAttack();
    }

    /**
     * Returns true while the charge is running.
     *
     * @return true while the charge is running
     */
    public boolean isCharging() {
        return remainingCharge > 0f;
    }

    @Override
    public boolean isReady() {
        return remainingCooldown <= 0f;
    }

    @Override
    public float getCooldown() {
        return user == null ? COOLDOWN : COOLDOWN * user.getStats().getCooldownMultiplier();
    }

    @Override
    public float getRemainingCooldown() {
        return remainingCooldown;
    }
}
