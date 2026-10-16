package com.hallowedblades.ai;

import com.hallowedblades.entities.enemies.Enemy;

/** State of the enemy AI (State pattern). Each state does its action and chooses the next state. */
public interface EnemyState {

    /**
     * Makes the enemy act for one frame.
     *
     * @param enemy enemy controlled
     * @param delta time since the last frame, in seconds
     * @return the state for the next frame, this one to stay
     */
    EnemyState update(Enemy enemy, float delta);
}