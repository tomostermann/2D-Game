package com.hallowedblades.entities.enemies;
import com.badlogic.gdx.math.Vector2;
import com.hallowedblades.ai.EnemyState;
import com.hallowedblades.ai.IdleState;
import com.hallowedblades.entities.GameCharacter;
import com.hallowedblades.entities.Stats;
import com.hallowedblades.entities.Team;
import com.hallowedblades.entities.effects.StatusEffectType;
import com.hallowedblades.entities.player.Player;
import com.hallowedblades.events.EnemyKilledEvent;

/**
 * Enemy controlled by the AI. Its behavior is a state machine (State pattern): {@link EnemyState}
 * gives the next state every frame (idle, chase, attack). Subclasses change the ranges and the
 * attack.
 */
public abstract class Enemy extends GameCharacter {
    private EnemyState state = new IdleState();
    private Vector2 home;
    private float attackCooldown = 0f;

    /**
     * Creates an enemy, idle at its home position.
     *
     * @param x      center x, also its home
     * @param y      center y, also its home
     * @param width  hitbox width
     * @param height hitbox height
     * @param stats  base stats
     */
    protected Enemy(float x, float y, float width, float height, Stats stats) {
        super(x, y, width, height, stats, Team.ENEMY);
        home = new Vector2(x, y);
    }

    @Override
    protected void updateBehavior(float delta) {
        attackCooldown -= delta;
        state = state.update(this, delta);
    }

    /**
     * Returns the distance at which the enemy sees the player.
     *
     * @return the radius, in world units
     */
    protected float getDetectionRadius() {
        return 80f;
    }

    /**
     * Returns the distance at which the enemy can attack.
     *
     * @return the range, in world units
     */
    protected float getAttackRange() {
        return 20f;
    }

    /**
     * Returns the time between two attacks.
     *
     * @return the delay, in seconds
     */
    protected float getAttackDelay() {
        return 1f / getStats().getAttackSpeed();
    }

    /**
     * Attack of the enemy. Deals its damage to the target by default.
     *
     * @param target player attacked
     */
    protected void performAttack(Player target) {
        dealDamage(target, getStats().getDamage());
    }

    /**
     * Returns the player the enemy goes after.
     *
     * @return the player, or null without world
     */
    public Player getTarget() {
        if (world == null) {
            return null;
        }
        return world.getPlayer();
    }

    /**
     * Tells if the player is close enough to be seen. A dead or invisible player is never seen.
     *
     * @return true if the player is in the detection radius
     */
    public boolean canSeeTarget() {
        return isTargetCloserThan(getDetectionRadius());
    }

    /**
     * Tells if the player can be attacked.
     *
     * @return true if the player is in the attack range
     */
    public boolean isTargetInAttackRange() {
        return isTargetCloserThan(getAttackRange());
    }

    private boolean isTargetCloserThan(float distance) {
        Player target = getTarget();
        if (target == null || target.isDead() || target.hasEffect(StatusEffectType.INVISIBLE)) {
            return false;
        }
        return position.dst(target.getPosition()) <= distance;
    }

    /**
     * Moves towards a point, axis by axis, without going through walls.
     *
     * @param destination point to reach
     * @param delta       time since the last frame, in seconds
     */
    public void moveTowards(Vector2 destination, float delta) {
        Vector2 direction = new Vector2(destination).sub(position).nor();
        float step = getEffectiveMoveSpeed() * delta;

        float nextX = position.x + direction.x * step;
        float nextY = position.y + direction.y * step;

        if (canStandAt(nextX, position.y)) {
            position.x = nextX;
        }
        if (canStandAt(position.x, nextY)) {
            position.y = nextY;
        }
    }

    /** Attacks the player if the attack delay is over. */
    public void attackTarget() {
        if (attackCooldown > 0) {
            return;
        }
        performAttack(getTarget());
        attackCooldown = getAttackDelay();
    }

    /**
     * Tells if the enemy is back at its starting point.
     *
     * @return true if it is at home
     */
    public boolean isAtHome() {
        return position.dst(home) < 2f;
    }

    /**
     * Returns the starting point of the enemy, in its camp.
     *
     * @return the home position
     */
    public Vector2 getHome() {
        return home;
    }

    /**
     * Returns the current state of the AI.
     *
     * @return the state
     */
    public EnemyState getState() {
        return state;
    }

    private boolean canStandAt(float x, float y) {
        return world == null || !world.collidesWithMap(getBoundsAt(x, y));
    }

    @Override
    protected void onDeath(GameCharacter killer) {
        if (world != null) {
            world.getEventBus().publish(new EnemyKilledEvent(this));
        }
        super.onDeath(killer);
    }
}