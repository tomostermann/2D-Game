package com.hallowedblades.skills;

import com.badlogic.gdx.math.Vector2;
import com.hallowedblades.entities.GameCharacter;
import com.hallowedblades.entities.effects.StatusEffect;
import com.hallowedblades.entities.effects.StatusEffectType;
import com.hallowedblades.entities.player.Player;
import com.hallowedblades.entities.projectiles.CircleShuriken;
import com.hallowedblades.events.EventBus;
import com.hallowedblades.events.EventListener;
import com.hallowedblades.events.PlayerAttackedEvent;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Assassin skill 2 (E / RB), like Talon's R: 8 shurikens fly out and form a circle around the
 * assassin. They hurt and slow (1 s) the enemies they cross. While the assassin stays inside the
 * circle, he is invisible and the enemies lose him. His first basic attack closes the circle:
 * the shurikens fly back to him and hurt and slow again. The circle also closes on its own after
 * {@link #MAX_DURATION}.
 *
 * <p>The basic attack is detected by listening to {@link PlayerAttackedEvent} on the event
 * bus.</p>
 */
public class ShurikenCircleSkill implements Skill {

    /** Cooldown, in seconds, before the cooldown bonuses. */
    public static final float COOLDOWN = 7f;
    /** Time before the circle closes by itself, in seconds. */
    public static final float MAX_DURATION = 2.5f;
    /** Number of shurikens in the circle. */
    public static final int COUNT = 8;
    /** Radius of the circle. */
    public static final float RADIUS = 48f;
    /** Damage of a shuriken, as a part of the assassin damage. */
    public static final float DAMAGE_RATIO = 0.5f;

    private final List<CircleShuriken> shurikens = new ArrayList<>();
    private final EventListener<PlayerAttackedEvent> attackListener = this::onPlayerAttacked;
    private final Vector2 center = new Vector2();
    private Player user;
    private EventBus eventBus;
    private float remainingCooldown;
    private float remainingDuration;
    private boolean open;
    private boolean attacked;

    /** Creates the Shuriken circle skill, ready to use. */
    public ShurikenCircleSkill() {
    }

    @Override
    public String getName() {
        return "Cercle de shurikens";
    }

    @Override
    public boolean activate(Player user) {
        if (!isReady()) {
            return false;
        }
        this.user = user;
        remainingCooldown = COOLDOWN * user.getStats().getCooldownMultiplier();
        remainingDuration = MAX_DURATION;
        center.set(user.getPosition());
        open = true;
        attacked = false;
        shurikens.clear();
        if (user.getWorld() != null) {
            throwShurikens();
            eventBus = user.getWorld().getEventBus();
            eventBus.subscribe(PlayerAttackedEvent.class, attackListener);
        }
        updateInvisibility();
        return true;
    }

    private void throwShurikens() {
        float damage = user.getStats().getDamage() * DAMAGE_RATIO;
        Set<GameCharacter> hitOnTheWayOut = new HashSet<>();
        Set<GameCharacter> hitOnTheWayBack = new HashSet<>();
        for (int i = 0; i < COUNT; i++) {
            Vector2 direction = new Vector2(1, 0).rotateDeg(i * 360f / COUNT);
            CircleShuriken shuriken = new CircleShuriken(center.x, center.y, user, direction, RADIUS, damage,
                hitOnTheWayOut, hitOnTheWayBack);
            shurikens.add(shuriken);
            user.getWorld().addEntity(shuriken);
        }
    }

    private void onPlayerAttacked(PlayerAttackedEvent event) {
        if (event.player() == user) {
            attacked = true;
        }
    }

    @Override
    public void update(float delta) {
        remainingCooldown = Math.max(0f, remainingCooldown - delta);
        if (!open) {
            return;
        }
        remainingDuration -= delta;
        if (attacked || remainingDuration <= 0f) {
            close();
        } else {
            updateInvisibility();
        }
    }

    private void updateInvisibility() {
        if (isInside(user.getPosition())) {
            user.applyEffect(new StatusEffect(StatusEffectType.INVISIBLE, 0f, remainingDuration));
        } else {
            user.removeEffect(StatusEffectType.INVISIBLE);
        }
    }

    private void close() {
        open = false;
        user.removeEffect(StatusEffectType.INVISIBLE);
        for (CircleShuriken shuriken : shurikens) {
            shuriken.recall();
        }
        shurikens.clear();
        if (eventBus != null) {
            eventBus.unsubscribe(PlayerAttackedEvent.class, attackListener);
            eventBus = null;
        }
    }

    /**
     * Tells if a point is inside the circle.
     *
     * @param point point to test
     * @return true if the point is inside the open circle
     */
    public boolean isInside(Vector2 point) {
        return open && point.dst(center) <= RADIUS;
    }

    /**
     * Returns true while the circle is open.
     *
     * @return true while the circle is open
     */
    public boolean isOpen() {
        return open;
    }

    /**
     * Returns the center of the circle, where the skill was used.
     *
     * @return center of the circle, where the skill was used
     */
    public Vector2 getCenter() {
        return center;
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
