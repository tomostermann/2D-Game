package com.hallowedblades.ai;

import com.hallowedblades.entities.enemies.Enemy;

public class AttackState implements EnemyState {

    @Override
    public EnemyState update(Enemy enemy, float delta) {
        if (!enemy.isTargetInAttackRange()) {
            return new ChaseState();
        }
        enemy.attackTarget();
        return this;
    }
}