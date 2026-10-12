package com.hallowedblades.ai;

import com.hallowedblades.entities.enemies.Enemy;

public interface EnemyState {

    EnemyState update(Enemy enemy, float delta);
}