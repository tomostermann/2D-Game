package com.hallowedblades.ai;

import com.hallowedblades.entities.enemies.Enemy;

/**
 * AI state: the enemy runs to the player. Attacks when in range, goes back to {@link IdleState}
 * when the player is lost.
 */
public class ChaseState implements EnemyState {

    /** Creates the chase state. */
    public ChaseState() {
    }

    @Override
    public EnemyState update(Enemy enemy, float delta) {
        if (!enemy.canSeeTarget()) {
            return new IdleState();
        }
        if (enemy.isTargetInAttackRange()) {
            return new AttackState();
        }
        enemy.moveTowards(enemy.getTarget().getPosition(), delta);
        return this;
    }
}