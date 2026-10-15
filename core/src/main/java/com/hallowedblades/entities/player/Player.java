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

public abstract class Player extends GameCharacter {
    public static final float HITBOX_SIZE = 12f;
    public static final float ATTACK_SIZE = 14f;
    public static final float ATTACK_REACH = 12f;
    public static final float ATTACK_ANIMATION_TIME = 0.2f;
    protected InputController input;
    protected Skill primarySkill;
    protected Skill secondarySkill;
    private final PlayerClass playerClass;
    private final List<Bonus> bonuses = new ArrayList<>();
    private boolean moving;
    private float attackCooldown;
    private float attackAnimationLeft;
    private float nextAttackMultiplier = 1f;

    protected Player(float x, float y, float width, float height, Stats stats, PlayerClass playerClass) {
        super(x, y, width, height, stats, Team.PLAYER);
        this.playerClass = playerClass;
    }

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

    public void empowerNextAttack(float multiplier) {
        nextAttackMultiplier = multiplier;
    }

    public void clearEmpoweredAttack() {
        nextAttackMultiplier = 1f;
    }

    public boolean isNextAttackEmpowered() {
        return nextAttackMultiplier != 1f;
    }

    public Rectangle getAttackArea() {
        float centerX = position.x + facing.x * ATTACK_REACH;
        float centerY = position.y + facing.y * ATTACK_REACH;
        return new Rectangle(centerX - ATTACK_SIZE / 2f, centerY - ATTACK_SIZE / 2f, ATTACK_SIZE, ATTACK_SIZE);
    }

    public boolean canAttack() {
        return attackCooldown <= 0f && !isBasicAttackBlocked();
    }

    private boolean isBasicAttackBlocked() {
        return primarySkill != null && primarySkill.blocksBasicAttack()
            || secondarySkill != null && secondarySkill.blocksBasicAttack();
    }

    public float getAttackCooldown() {
        return Math.max(0f, attackCooldown);
    }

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

    public boolean usePrimarySkill() {
        return primarySkill != null && primarySkill.activate(this);
    }

    public boolean useSecondarySkill() {
        return secondarySkill != null && secondarySkill.activate(this);
    }

    public Skill getPrimarySkill() {
        return primarySkill;
    }

    public Skill getSecondarySkill() {
        return secondarySkill;
    }

    public InputController getInput() {
        return input;
    }

    public void setInput(InputController input) {
        this.input = input;
    }

    public PlayerClass getPlayerClass() {
        return playerClass;
    }

    public void addBonus(Bonus bonus) {
        if (!bonus.isInstant()) {
            bonuses.add(bonus);
        }
        bonus.apply(this);
    }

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
