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

public abstract class Enemy extends GameCharacter {
    private EnemyState state = new IdleState();
    private Vector2 home;
    private float attackCooldown = 0f;

    protected Enemy(float x, float y, float width, float height, Stats stats) {
        super(x, y, width, height, stats, Team.ENEMY);
        home = new Vector2(x, y);
    }

    @Override
    protected void updateBehavior(float delta) {
        attackCooldown -= delta;
        state = state.update(this, delta);
    }

    protected float getDetectionRadius() {
        return 80f;
    }

    protected float getAttackRange() {
        return 20f;
    }

    protected float getAttackDelay() {
        return 1f / getStats().getAttackSpeed();
    }

    protected void performAttack(Player target) {
        dealDamage(target, getStats().getDamage());
    }

    public Player getTarget() {
        if (world == null) {
            return null;
        }
        return world.getPlayer();
    }

    public boolean canSeeTarget() {
        return isTargetCloserThan(getDetectionRadius());
    }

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

    public void attackTarget() {
        if (attackCooldown > 0) {
            return;
        }
        performAttack(getTarget());
        attackCooldown = getAttackDelay();
    }

    public boolean isAtHome() {
        return position.dst(home) < 2f;
    }

    public Vector2 getHome() {
        return home;
    }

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