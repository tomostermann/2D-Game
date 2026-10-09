package com.hallowedblades.entities.player;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.hallowedblades.debug.DummyEnemy;
import com.hallowedblades.debug.DummyWorld;
import com.hallowedblades.events.EventBus;
import com.hallowedblades.events.PlayerAttackedEvent;
import com.hallowedblades.input.GameAction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PlayerAttackTest {

    private static final float EPSILON = 0.001f;
    private static final float ENEMY_HEALTH = DummyEnemy.DEFAULT_STATS.getMaxHealth();

    private EventBus bus;
    private DummyWorld world;
    private ScriptedInput input;

    @BeforeEach
    void setUp() {
        bus = new EventBus();
        world = new DummyWorld(bus, new Rectangle(0, 0, 500, 500));
        input = new ScriptedInput();
    }

    private Player add(Player player) {
        player.setInput(input);
        world.setPlayer(player);
        return player;
    }

    private DummyEnemy enemyAt(float x, float y) {
        DummyEnemy enemy = new DummyEnemy(x, y);
        world.addEntity(enemy);
        return enemy;
    }

    @Test
    void hitsTheEnemyInFrontWithItsDamage() {
        Player warrior = add(new Warrior(100, 100));
        DummyEnemy enemy = enemyAt(112, 100);

        assertTrue(warrior.attack());

        assertEquals(ENEMY_HEALTH - Warrior.BASE_STATS.getDamage(), enemy.getHealth(), EPSILON);
    }

    @Test
    void assassinHitsHarderThanWarrior() {
        Player warrior = add(new Warrior(100, 100));
        DummyEnemy hitByWarrior = enemyAt(112, 100);
        warrior.attack();

        setUp();
        Player assassin = add(new Assassin(100, 100));
        DummyEnemy hitByAssassin = enemyAt(112, 100);
        assassin.attack();

        assertTrue(hitByAssassin.getHealth() < hitByWarrior.getHealth());
    }

    @Test
    void doesNotHitBehind() {
        Player warrior = add(new Warrior(100, 100));
        DummyEnemy behind = enemyAt(88, 100);

        warrior.attack();

        assertEquals(ENEMY_HEALTH, behind.getHealth(), EPSILON);
    }

    @Test
    void hitsInTheAimingDirection() {
        Player warrior = add(new Warrior(100, 100));
        DummyEnemy above = enemyAt(100, 112);
        warrior.setFacing(new Vector2(0, 1));

        warrior.attack();

        assertTrue(above.getHealth() < ENEMY_HEALTH);
    }

    @Test
    void hitsOnlyTheClosestEnemy() {
        Player warrior = add(new Warrior(100, 100));
        DummyEnemy close = enemyAt(108, 100);
        DummyEnemy far = enemyAt(116, 100);

        warrior.attack();

        assertTrue(close.getHealth() < ENEMY_HEALTH);
        assertEquals(ENEMY_HEALTH, far.getHealth(), EPSILON);
    }

    @Test
    void cooldownFollowsAttackSpeed() {
        Player warrior = add(new Warrior(100, 100));
        float cooldown = 1f / Warrior.BASE_STATS.getAttackSpeed();

        assertTrue(warrior.attack());
        assertFalse(warrior.attack());
        assertEquals(cooldown, warrior.getAttackCooldown(), EPSILON);

        warrior.update(cooldown - 0.01f);
        assertFalse(warrior.canAttack());
        warrior.update(0.02f);
        assertTrue(warrior.canAttack());
    }

    @Test
    void holdingAttackAttacksAtAttackSpeed() {
        Player assassin = add(new Assassin(100, 100));
        DummyEnemy enemy = enemyAt(112, 100);
        input.pressed.add(GameAction.ATTACK);

        for (int frame = 0; frame < 60; frame++) {
            assassin.update(1f / 60f);
        }

        // 1 second of holding at 1.6 attacks per second: hits at 0 s and 0.625 s.
        float expected = ENEMY_HEALTH - 2 * Assassin.BASE_STATS.getDamage();
        assertEquals(expected, enemy.getHealth(), EPSILON);
    }

    @Test
    void attackPublishesAnEventAtTheAttackZone() {
        Player warrior = add(new Warrior(100, 100));
        List<PlayerAttackedEvent> events = new ArrayList<>();
        bus.subscribe(PlayerAttackedEvent.class, events::add);

        warrior.attack();

        assertEquals(1, events.size());
        assertEquals(new Vector2(100 + Player.ATTACK_REACH, 100), events.get(0).attackPosition());
    }

    @Test
    void isAttackingRightAfterAnAttackOnly() {
        Player warrior = add(new Warrior(100, 100));

        warrior.attack();
        assertTrue(warrior.isAttacking());

        warrior.update(Player.ATTACK_ANIMATION_TIME + 0.01f);
        assertFalse(warrior.isAttacking());
    }
}
