package com.hallowedblades.entities.player;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.hallowedblades.bonus.Bonus;
import com.hallowedblades.entities.Damageable;
import com.hallowedblades.entities.GameCharacter;
import com.hallowedblades.entities.Stats;
import com.hallowedblades.entities.Team;
import com.hallowedblades.events.PlayerAttackedEvent;
import com.hallowedblades.events.PlayerDiedEvent;
import com.hallowedblades.input.GameAction;
import com.hallowedblades.input.InputController;
import com.hallowedblades.skills.Skill;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Character controlled by the player. Reads its {@link InputController}, moves, attacks and uses
 * its 2 skills (Strategy). Its bonuses change its stats and its damage.
 */
public abstract class Player extends GameCharacter {
    /** Size of the player hitbox. */
    public static final float HITBOX_SIZE = 12f;
    /** Size of the basic attack area. */
    public static final float ATTACK_SIZE = 14f;
    /** Distance between the player and the center of its attack area. */
    public static final float ATTACK_REACH = 12f;
    /** Duration of the attack animation, in seconds. */
    public static final float ATTACK_ANIMATION_TIME = 0.2f;
    /** Where the commands come from: keyboard, gamepad or both. */
    protected InputController input;
    /** First skill (key A). */
    protected Skill primarySkill;
    /** Second skill (key E). */
    protected Skill secondarySkill;
    private final PlayerClass playerClass;
    private final List<Bonus> bonuses = new ArrayList<>();
    private boolean moving;
    private float attackCooldown;
    private float attackAnimationLeft;
    private float nextAttackMultiplier = 1f;

    /**
     * Creates a player.
     *
     * @param x           center x
     * @param y           center y
     * @param width       hitbox width
     * @param height      hitbox height
     * @param stats       base stats of the class
     * @param playerClass class of the player
     */
    protected Player(float x, float y, float width, float height, Stats stats, PlayerClass playerClass) {
        super(x, y, width, height, stats, Team.PLAYER);
        this.playerClass = playerClass;
    }

    /**
     * Does a basic attack in front of the player and hits the closest enemy in the area.
     *
     * @return true if the attack was done, false during the cooldown or a skill that blocks it
     */
    public boolean attack() {
        if (attackCooldown > 0f || isBasicAttackBlocked()) {
            return false;
        }
        attackCooldown = 1f / Math.max(0.01f, stats.getAttackSpeed());
        attackAnimationLeft = ATTACK_ANIMATION_TIME;
        if (world == null) {
            return true;
        }
        Rectangle area = getAttackArea();
        GameCharacter target = closest(world.findTargetsInArea(area, getTeam().opposite()));
        if (target != null) {
            dealDamage(target, stats.getDamage() * nextAttackMultiplier);
            nextAttackMultiplier = 1f;
        }
        world.getEventBus().publish(new PlayerAttackedEvent(this, area.getCenter(new Vector2())));
        return true;
    }

    /**
     * Makes the next basic attack stronger (Charge skill).
     *
     * @param multiplier damage multiplier of the next attack
     */
    public void empowerNextAttack(float multiplier) {
        nextAttackMultiplier = multiplier;
    }

    /** Cancels the bonus of the next basic attack. */
    public void clearEmpoweredAttack() {
        nextAttackMultiplier = 1f;
    }

    /**
     * Tells if the next basic attack is stronger.
     *
     * @return true after {@link #empowerNextAttack(float)}, until the next hit
     */
    public boolean isNextAttackEmpowered() {
        return nextAttackMultiplier != 1f;
    }

    /**
     * Returns the area hit by the basic attack, in front of the player.
     *
     * @return the area
     */
    public Rectangle getAttackArea() {
        float centerX = position.x + facing.x * ATTACK_REACH;
        float centerY = position.y + facing.y * ATTACK_REACH;
        return new Rectangle(centerX - ATTACK_SIZE / 2f, centerY - ATTACK_SIZE / 2f, ATTACK_SIZE, ATTACK_SIZE);
    }

    /**
     * Tells if a basic attack can be done now.
     *
     * @return true when the cooldown is over and no skill blocks it
     */
    public boolean canAttack() {
        return attackCooldown <= 0f && !isBasicAttackBlocked();
    }

    private boolean isBasicAttackBlocked() {
        return primarySkill != null && primarySkill.blocksBasicAttack()
            || secondarySkill != null && secondarySkill.blocksBasicAttack();
    }

    /**
     * Returns the time before the next basic attack.
     *
     * @return the time, in seconds, 0 when ready
     */
    public float getAttackCooldown() {
        return Math.max(0f, attackCooldown);
    }

    /**
     * Tells if the attack animation is playing.
     *
     * @return true during the animation
     */
    public boolean isAttacking() {
        return attackAnimationLeft > 0f;
    }

    private GameCharacter closest(List<GameCharacter> targets) {
        GameCharacter best = null;
        float bestDistance = Float.MAX_VALUE;
        for (GameCharacter target : targets) {
            float distance = target.getPosition().dst2(position);
            if (distance < bestDistance) {
                bestDistance = distance;
                best = target;
            }
        }
        return best;
    }

    @Override
    protected void updateBehavior(float delta) {
        attackCooldown -= delta;
        attackAnimationLeft -= delta;
        if (input != null) {
            setFacing(input.getAimDirection(position));
            move(input.getMoveDirection(), delta);
            if (input.isJustPressed(GameAction.SKILL_PRIMARY)) {
                usePrimarySkill();
            }
            if (input.isJustPressed(GameAction.SKILL_SECONDARY)) {
                useSecondarySkill();
            }
            if (input.isPressed(GameAction.ATTACK)) {
                attack();
            }
        } else {
            moving = false;
        }
        updateSkills(delta);
    }

    /**
     * Moves the player, axis by axis, so it slides along walls.
     *
     * @param direction direction of the move, zero to stand still
     * @param delta     time since the last frame, in seconds
     */
    protected void move(Vector2 direction, float delta) {
        moving = !direction.isZero();
        if (!moving) {
            return;
        }
        float distance = getEffectiveMoveSpeed() * delta;
        float dx = direction.x * distance;
        float dy = direction.y * distance;
        if (canStandAt(position.x + dx, position.y)) {
            position.x += dx;
        }
        if (canStandAt(position.x, position.y + dy)) {
            position.y += dy;
        }
    }

    /**
     * Tells if the player moved during the last frame.
     *
     * @return true if it moved
     */
    public boolean isMoving() {
        return moving;
    }

    private boolean canStandAt(float x, float y) {
        return world == null || !world.collidesWithMap(getBoundsAt(x, y));
    }

    private void updateSkills(float delta) {
        if (primarySkill != null) {
            primarySkill.update(delta);
        }
        if (secondarySkill != null) {
            secondarySkill.update(delta);
        }
    }

    /**
     * Uses the first skill.
     *
     * @return true if the skill was used
     */
    public boolean usePrimarySkill() {
        return primarySkill != null && primarySkill.activate(this);
    }

    /**
     * Uses the second skill.
     *
     * @return true if the skill was used
     */
    public boolean useSecondarySkill() {
        return secondarySkill != null && secondarySkill.activate(this);
    }

    /**
     * Returns the first skill.
     *
     * @return the skill, may be null
     */
    public Skill getPrimarySkill() {
        return primarySkill;
    }

    /**
     * Returns the second skill.
     *
     * @return the skill, may be null
     */
    public Skill getSecondarySkill() {
        return secondarySkill;
    }

    /**
     * Returns where the commands come from.
     *
     * @return the input controller
     */
    public InputController getInput() {
        return input;
    }

    /**
     * Sets where the commands come from.
     *
     * @param input the input controller
     */
    public void setInput(InputController input) {
        this.input = input;
    }

    /**
     * Returns the class of the player.
     *
     * @return the class
     */
    public PlayerClass getPlayerClass() {
        return playerClass;
    }

    /**
     * Gives a bonus to the player. Instant bonuses are used once and not kept.
     *
     * @param bonus bonus chosen
     */
    public void addBonus(Bonus bonus) {
        if (!bonus.isInstant()) {
            bonuses.add(bonus);
        }
        bonus.apply(this);
    }

    /**
     * Returns the bonuses kept by the player.
     *
     * @return the bonuses, read only
     */
    public List<Bonus> getBonuses() {
        return Collections.unmodifiableList(bonuses);
    }

    @Override
    protected float modifyOutgoingDamage(Damageable target, float damage) {
        float result = damage;
        for (Bonus bonus : bonuses) {
            result = bonus.modifyOutgoingDamage(this, target, result);
        }
        return result;
    }

    @Override
    protected void onDamageDealt(Damageable target, float dealt) {
        for (Bonus bonus : bonuses) {
            bonus.onDamageDealt(this, target, dealt);
        }
    }

    @Override
    protected boolean tryPreventDeath() {
        for (Bonus bonus : bonuses) {
            if (bonus.onLethalDamage(this)) {
                return true;
            }
        }
        return false;
    }

    @Override
    protected void onDeath(GameCharacter killer) {
        if (world != null) {
            world.getEventBus().publish(new PlayerDiedEvent(this));
        }
    }
}
