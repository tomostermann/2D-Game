package com.hallowedblades.events;
import com.hallowedblades.entities.enemies.Enemy;

/**
 * Published when an enemy dies, used to count the kills.
 *
 * @param enemy enemy killed
 */
public record EnemyKilledEvent(Enemy enemy) implements GameEvent {
}