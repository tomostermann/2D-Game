package com.hallowedblades.ai;

import com.hallowedblades.entities.enemies.Enemy;

public class ChaseState implements EnemyState {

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