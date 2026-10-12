package com.hallowedblades.ai;

import com.hallowedblades.entities.enemies.Enemy;

public class IdleState implements EnemyState {

    @Override
    public EnemyState update(Enemy enemy, float delta) {
        if (enemy.canSeeTarget()) {
            return new ChaseState();
        }
        if (!enemy.isAtHome()) {
            enemy.moveTowards(enemy.getHome(), delta);
        }
        return this;
    }
}