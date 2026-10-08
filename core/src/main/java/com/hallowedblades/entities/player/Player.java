package com.hallowedblades.entities.player;

import com.badlogic.gdx.math.Vector2;
import com.hallowedblades.bonus.Bonus;
import com.hallowedblades.entities.Damageable;
import com.hallowedblades.entities.GameCharacter;
import com.hallowedblades.entities.Stats;
import com.hallowedblades.entities.Team;
import com.hallowedblades.events.PlayerDiedEvent;
import com.hallowedblades.input.InputController;
import com.hallowedblades.skills.Skill;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Character controlled by the player. {@code Warrior} and {@code Assassin} extend it.
 *
 * <p>The same instance is kept from one stage to the next, so its bonuses follow it. A game
 * over creates a new player.</p>
 *
 * <p>Each frame the player looks at the mouse (or the right stick), moves with the effective
 * movement speed and updates its skills. The input controller itself is updated by the screen,
 * once per frame, before the entities.</p>
 */
public abstract class Player extends GameCharacter {

    /** Side of the square hitbox of both classes, in world units (sprites are 16 x 16). */
    public static final float HITBOX_SIZE = 12f;

    /** Source of the player's commands, keyboard/mouse or gamepad. */
    protected InputController input;
    /** Skill bound to A / LB. */
    protected Skill primarySkill;
    /** Skill bound to E / RB. */
    protected Skill secondarySkill;

    private final PlayerClass playerClass;
    private final List<Bonus> bonuses = new ArrayList<>();
    private boolean moving;

    /**
     * Creates a player.
     *
     * @param x           x coordinate of the center
     * @param y           y coordinate of the center
     * @param width       hitbox width
     * @param height      hitbox height
     * @param stats       base stats of the class
     * @param playerClass chosen class
     */
    protected Player(float x, float y, float width, float height, Stats stats, PlayerClass playerClass) {
        super(x, y, width, height, stats, Team.PLAYER);
        this.playerClass = playerClass;
    }

    /** Performs a basic attack in the aiming direction (left click / RT). */
    public abstract void attack();

    // ---------------------------------------------------------------- Movement

    /**
     * Aims, moves and updates the skills. A subclass that overrides this method must call
     * {@code super.updateBehavior(delta)} to keep them.
     *
     * @param delta time since the last frame, in seconds
     */
    @Override
    protected void updateBehavior(float delta) {
        if (input != null) {
            setFacing(input.getAimDirection(position));
            move(input.getMoveDirection(), delta);
        } else {
            moving = false;
        }
        updateSkills(delta);
    }

    /**
     * Moves the player, at most {@code effective speed * delta} world units.
     *
     * <p>X and Y are tested separately against the map: when one axis is blocked the other one
     * still moves, so the player slides along walls instead of sticking to them.</p>
     *
     * @param direction wanted direction, of length between 0 and 1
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

    /** @return true if the player moved during the last frame, used to pick the walk animation */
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

    /** @return the skill bound to A / LB */
    public Skill getPrimarySkill() {
        return primarySkill;
    }

    /** @return the skill bound to E / RB */
    public Skill getSecondarySkill() {
        return secondarySkill;
    }

    /** @return the current input controller, may be null in tests */
    public InputController getInput() {
        return input;
    }

    /**
     * Changes the input controller, for example when the control mode changes in the options.
     *
     * @param input new controller
     */
    public void setInput(InputController input) {
        this.input = input;
    }

    /** @return the class of this player */
    public PlayerClass getPlayerClass() {
        return playerClass;
    }

    // ---------------------------------------------------------------- Bonuses

    /**
     * Gives a bonus to the player and applies its immediate effect.
     *
     * @param bonus chosen bonus
     */
    public void addBonus(Bonus bonus) {
        bonuses.add(bonus);
        bonus.apply(this);
    }

    /** @return the bonuses obtained during this run, read only */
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

    /**
     * The player is not removed from the world: a {@link PlayerDiedEvent} is published and the
     * game decides what happens next.
     *
     * @param killer character that dealt the last hit, or null
     */
    @Override
    protected void onDeath(GameCharacter killer) {
        if (world != null) {
            world.getEventBus().publish(new PlayerDiedEvent(this));
        }
    }
}
