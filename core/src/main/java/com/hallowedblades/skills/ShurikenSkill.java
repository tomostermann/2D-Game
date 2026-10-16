package com.hallowedblades.skills;

import com.badlogic.gdx.math.Vector2;
import com.hallowedblades.entities.GameCharacter;
import com.hallowedblades.entities.player.Player;
import com.hallowedblades.entities.projectiles.Shuriken;

import java.util.HashSet;
import java.util.Set;

/**
 * Assassin skill 1 (A / LB), like Talon's W: throws 3 boomerang shurikens in a tight fan towards
 * the aim. An enemy is hit at most once on the way out and once on the way back, whatever the
 * number of shurikens touching it. Each hit deals 50 % of the assassin's damage, slows for
 * 1 second and lowers the defense for 3 seconds.
 */
public class ShurikenSkill implements Skill {

    /** Cooldown, in seconds, before the cooldown bonuses. */
    public static final float COOLDOWN = 3f;
    /** Number of shurikens thrown. */
    public static final int COUNT = 3;
    /** Angle between two shurikens, in degrees. */
    public static final float SPREAD_ANGLE = 15f;
    /** Damage of a shuriken, as a part of the assassin damage. */
    public static final float DAMAGE_RATIO = 0.5f;

    private Player user;
    private float remainingCooldown;

    /** Creates the Shuriken skill, ready to use. */
    public ShurikenSkill() {
    }

    @Override
    public String getName() {
        return "Shurikens";
    }

    @Override
    public boolean activate(Player user) {
        if (!isReady()) {
            return false;
        }
        this.user = user;
        remainingCooldown = COOLDOWN * user.getStats().getCooldownMultiplier();
        if (user.getWorld() != null) {
            float damage = user.getStats().getDamage() * DAMAGE_RATIO;
            Set<GameCharacter> hitOnTheWayOut = new HashSet<>();
            Set<GameCharacter> hitOnTheWayBack = new HashSet<>();
            for (int i = 0; i < COUNT; i++) {
                float angle = (i - (COUNT - 1) / 2f) * SPREAD_ANGLE;
                Vector2 direction = new Vector2(user.getFacing()).rotateDeg(angle);
                user.getWorld().addEntity(new Shuriken(user.getPosition().x, user.getPosition().y, user,
                    direction, damage, hitOnTheWayOut, hitOnTheWayBack));
            }
        }
        return true;
    }

    @Override
    public void update(float delta) {
        remainingCooldown = Math.max(0f, remainingCooldown - delta);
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
