package com.hallowedblades.entities.player;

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
 */
public abstract class Player extends GameCharacter {

    /** Source of the player's commands, keyboard/mouse or gamepad. */
    protected InputController input;
    /** Skill bound to A / LB. */
    protected Skill primarySkill;
    /** Skill bound to E / RB. */
    protected Skill secondarySkill;

    private final PlayerClass playerClass;
    private final List<Bonus> bonuses = new ArrayList<>();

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
