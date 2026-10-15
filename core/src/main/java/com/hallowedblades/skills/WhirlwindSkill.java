package com.hallowedblades.skills;

import com.hallowedblades.entities.GameCharacter;
import com.hallowedblades.entities.effects.StatusEffect;
import com.hallowedblades.entities.effects.StatusEffectType;
import com.hallowedblades.entities.player.Player;

/**
 * Warrior skill 2 (E / RB), like Garen's E: the warrior spins for 2 seconds. Every 0.5 second
 * the enemies around him take 50 % of his damage (4 hits in total), and he gets a shield that
 * raises his defense to 125 %. He can move but not use his basic attack while spinning.
 */
public class WhirlwindSkill implements Skill {

    public static final float COOLDOWN = 5f;
    public static final float DURATION = 2f;
    public static final float SHIELD_BONUS = 0.25f;
    public static final float RADIUS = 24f;
    public static final float TICK_INTERVAL = 0.5f;
    public static final int TICK_COUNT = 4;
    public static final float TICK_DAMAGE_RATIO = 0.5f;

    private Player user;
    private float remainingCooldown;
    private float remainingSpin;
    private float nextTick;
    private int ticksDone;

    @Override
    public String getName() {
        return "Tournoiement";
    }

    @Override
    public boolean activate(Player user) {
        if (!isReady()) {
            return false;
        }
        this.user = user;
        remainingCooldown = COOLDOWN * user.getStats().getCooldownMultiplier();
        remainingSpin = DURATION;
        nextTick = 0f;
        ticksDone = 0;
        user.applyEffect(new StatusEffect(StatusEffectType.SHIELD, SHIELD_BONUS, DURATION));
        return true;
    }

    @Override
    public void update(float delta) {
        remainingCooldown = Math.max(0f, remainingCooldown - delta);
        if (!isSpinning()) {
            return;
        }
        nextTick -= delta;
        if (nextTick <= 0f && ticksDone < TICK_COUNT) {
            hitAround();
            ticksDone++;
            nextTick += TICK_INTERVAL;
        }
        remainingSpin -= delta;
        if (remainingSpin <= 0f) {
            remainingSpin = 0f;
            user.removeEffect(StatusEffectType.SHIELD);
        }
    }

    private void hitAround() {
        if (user.getWorld() == null) {
            return;
        }
        float damage = user.getStats().getDamage() * TICK_DAMAGE_RATIO;
        for (GameCharacter target : user.getWorld().findTargetsInRadius(user.getPosition(), RADIUS,
            user.getTeam().opposite())) {
            user.dealDamage(target, damage);
        }
    }

    /** @return true while the warrior is spinning */
    public boolean isSpinning() {
        return remainingSpin > 0f;
    }

    @Override
    public boolean blocksBasicAttack() {
        return isSpinning();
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
