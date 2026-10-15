package com.hallowedblades.events;
import com.hallowedblades.entities.enemies.Enemy;

public record EnemyKilledEvent(Enemy enemy) implements GameEvent {
}