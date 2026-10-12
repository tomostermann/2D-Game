package com.hallowedblades.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.badlogic.gdx.math.Rectangle;
import com.hallowedblades.debug.DummyWorld;
import com.hallowedblades.entities.BaseStats;
import com.hallowedblades.entities.enemies.Enemy;
import com.hallowedblades.entities.player.Player;
import com.hallowedblades.entities.player.PlayerClass;
import com.hallowedblades.entities.player.PlayerFactory;
import com.hallowedblades.events.EventBus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class EnemyStateTest {

    private Player player;
    private Enemy enemy;

    @BeforeEach
    void setUp() {
        DummyWorld world = new DummyWorld(new EventBus(), new Rectangle(0, 0, 1000, 1000));
        player = PlayerFactory.create(PlayerClass.WARRIOR, 500, 500);
        world.setPlayer(player);
        enemy = new Enemy(100, 100, 16, 16, new BaseStats(50, 5, 0, 40, 1, 1)) { };
        world.addEntity(enemy);
    }

    @Test
    void staysIdleWhenPlayerIsFar() {
        enemy.update(0.1f);
        assertInstanceOf(IdleState.class, enemy.getState());
        assertEquals(100, enemy.getPosition().x, 0.01f);
    }

    @Test
    void idleBecomesChaseWhenPlayerIsDetected() {
        player.getPosition().set(150, 100);
        enemy.update(0.1f);
        assertInstanceOf(ChaseState.class, enemy.getState());
    }

    @Test
    void chaseMovesTowardsPlayer() {
        player.getPosition().set(150, 100);
        enemy.update(0.1f);
        enemy.update(0.1f);
        assertTrue(enemy.getPosition().x > 100);
    }

    @Test
    void chaseBecomesAttackWhenPlayerIsInRange() {
        player.getPosition().set(110, 100);
        enemy.update(0.1f);
        enemy.update(0.1f);
        assertInstanceOf(AttackState.class, enemy.getState());
    }

    @Test
    void attackDamagesPlayer() {
        player.getPosition().set(110, 100);
        enemy.update(0.1f);
        enemy.update(0.1f);
        enemy.update(0.1f);
        assertTrue(player.getHealth() < player.getMaxHealth());
    }

    @Test
    void attackBecomesChaseWhenPlayerMovesAway() {
        player.getPosition().set(110, 100);
        enemy.update(0.1f);
        enemy.update(0.1f);
        player.getPosition().set(160, 100);
        enemy.update(0.1f);
        assertInstanceOf(ChaseState.class, enemy.getState());
    }

    @Test
    void chaseBecomesIdleWhenPlayerIsLost() {
        player.getPosition().set(150, 100);
        enemy.update(0.1f);
        player.getPosition().set(900, 900);
        enemy.update(0.1f);
        assertInstanceOf(IdleState.class, enemy.getState());
    }

    @Test
    void idleReturnsHome() {
        player.getPosition().set(150, 100);
        enemy.update(0.1f);
        enemy.update(0.5f);
        player.getPosition().set(900, 900);
        enemy.update(0.1f);
        float distanceBefore = enemy.getPosition().dst(enemy.getHome());
        enemy.update(0.1f);
        assertTrue(enemy.getPosition().dst(enemy.getHome()) < distanceBefore);
    }
}