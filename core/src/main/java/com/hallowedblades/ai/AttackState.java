package com.hallowedblades.ai;

import com.hallowedblades.entities.enemies.Enemy;

/**
 * AI state: the player is in range, the enemy attacks. Goes back to {@link ChaseState} when the
 * player moves away.
 */
public class AttackState implements EnemyState {

    /** Creates the attack state. */
    public AttackState() {
    }

    @Override
    public EnemyState update(Enemy enemy, float delta) {
        if (!enemy.isTargetInAttackRange()) {
            return new ChaseState();
        }
        enemy.attackTarget();
        return this;
    }
}