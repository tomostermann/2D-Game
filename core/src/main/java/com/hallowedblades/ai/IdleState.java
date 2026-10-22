package com.hallowedblades.ai;

import com.hallowedblades.entities.enemies.Enemy;

/** AI state: the enemy goes back to its home. Starts the chase when it sees the player. */
public class IdleState implements EnemyState {

    /** Creates the idle state. */
    public IdleState() {
    }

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