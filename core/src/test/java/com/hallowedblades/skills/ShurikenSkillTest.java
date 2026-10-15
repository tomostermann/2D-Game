package com.hallowedblades.skills;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.hallowedblades.debug.DummyEnemy;
import com.hallowedblades.debug.DummyWorld;
import com.hallowedblades.entities.Entity;
import com.hallowedblades.entities.StatsDecorator;
import com.hallowedblades.entities.effects.StatusEffectType;
import com.hallowedblades.entities.player.Assassin;
import com.hallowedblades.entities.player.Player;
import com.hallowedblades.entities.projectiles.Shuriken;
import com.hallowedblades.events.EventBus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ShurikenSkillTest {

    private static final float EPSILON = 0.001f;
    private static final float FRAME = 1f / 60f;
    private static final float ENEMY_HEALTH = DummyEnemy.DEFAULT_STATS.getMaxHealth();
    private static final float HIT_DAMAGE = Assassin.BASE_STATS.getDamage() * ShurikenSkill.DAMAGE_RATIO;

    private DummyWorld world;
    private Player assassin;
    private ShurikenSkill shurikens;

    @BeforeEach
    void setUp() {
        world = new DummyWorld(new EventBus(), new Rectangle(0, 0, 500, 500));
        assassin = new Assassin(100, 100);
        world.setPlayer(assassin);
        world.update(0f);
        shurikens = (ShurikenSkill) assassin.getPrimarySkill();
    }

    private DummyEnemy enemyAt(float x, float y) {
        DummyEnemy enemy = new DummyEnemy(x, y);
        world.addEntity(enemy);
        world.update(0f);
        return enemy;
    }

    private void play(float seconds) {
        int frames = Math.round(seconds / FRAME);
        for (int i = 0; i < frames; i++) {
            world.update(FRAME);
        }
    }

    private List<Shuriken> flyingShurikens() {
        List<Shuriken> result = new ArrayList<>();
        for (Entity entity : world.getEntities()) {
            if (entity instanceof Shuriken shuriken) {
                result.add(shuriken);
            }
        }
        return result;
    }

    @Test
    void assassinHasShurikensAsPrimarySkill() {
        assertInstanceOf(ShurikenSkill.class, assassin.getPrimarySkill());
        assertEquals("Shurikens", shurikens.getName());
        assertTrue(shurikens.isReady());
    }

    @Test
    void throwsThreeShurikensInAFanTowardsTheAim() {
        assassin.setFacing(new Vector2(0, 1));

        assassin.usePrimarySkill();
        play(0.1f);

        List<Shuriken> thrown = flyingShurikens();
        assertEquals(ShurikenSkill.COUNT, thrown.size());
        float above = 0;
        for (Shuriken shuriken : thrown) {
            assertTrue(shuriken.getPosition().y > 100);
            above += shuriken.getPosition().x - 100;
        }
        assertEquals(0f, above, 0.01f);
    }

    @Test
    void hitDamagesSlowsAndLowersDefense() {
        DummyEnemy enemy = enemyAt(140, 100);

        assassin.usePrimarySkill();
        play(0.3f);

        assertEquals(ENEMY_HEALTH - HIT_DAMAGE, enemy.getHealth(), EPSILON);
        assertTrue(enemy.hasEffect(StatusEffectType.SLOW));
        assertTrue(enemy.hasEffect(StatusEffectType.DEFENSE_DOWN));
    }

    @Test
    void hitsOnTheWayOutAndOnTheWayBack() {
        DummyEnemy enemy = enemyAt(140, 100);

        assassin.usePrimarySkill();
        play(2f);

        assertEquals(ENEMY_HEALTH - 2 * HIT_DAMAGE, enemy.getHealth(), EPSILON);
    }

    @Test
    void closeEnemyTouchedByAllShurikensTakesOneHitPerWay() {
        DummyEnemy close = enemyAt(118, 100);

        assassin.usePrimarySkill();
        play(0.2f);
        assertEquals(ENEMY_HEALTH - HIT_DAMAGE, close.getHealth(), EPSILON);

        play(1.8f);
        assertEquals(ENEMY_HEALTH - 2 * HIT_DAMAGE, close.getHealth(), EPSILON);
    }

    @Test
    void slowLastsOneSecondAndDefenseDownThreeSeconds() {
        DummyEnemy enemy = enemyAt(140, 100);
        assassin.usePrimarySkill();
        while (enemy.getHealth() == ENEMY_HEALTH) {
            world.update(FRAME);
        }
        enemy.getPosition().set(400, 400);

        play(Shuriken.SLOW_DURATION + 0.1f);
        assertFalse(enemy.hasEffect(StatusEffectType.SLOW));
        assertTrue(enemy.hasEffect(StatusEffectType.DEFENSE_DOWN));

        play(Shuriken.DEFENSE_DOWN_DURATION - Shuriken.SLOW_DURATION);
        assertFalse(enemy.hasEffect(StatusEffectType.DEFENSE_DOWN));
    }

    @Test
    void shurikensComeBackToTheAssassin() {
        assassin.usePrimarySkill();

        play(0.5f);
        for (Shuriken shuriken : flyingShurikens()) {
            assertTrue(shuriken.isReturning());
        }

        play(1f);
        assertTrue(flyingShurikens().isEmpty());
    }

    @Test
    void shurikensFollowTheAssassinOnTheWayBack() {
        assassin.usePrimarySkill();
        play(0.45f);
        assassin.getPosition().set(100, 200);

        play(1.5f);

        assertTrue(flyingShurikens().isEmpty());
    }

    @Test
    void wallMakesThemComeBackEarly() {
        Player nearWall = new Assassin(480, 100);
        DummyWorld small = new DummyWorld(new EventBus(), new Rectangle(0, 0, 500, 500));
        small.setPlayer(nearWall);
        small.update(0f);

        nearWall.usePrimarySkill();
        small.update(0.05f);
        small.update(0.1f);

        boolean anyReturning = false;
        for (Entity entity : small.getEntities()) {
            if (entity instanceof Shuriken shuriken) {
                anyReturning |= shuriken.isReturning();
            }
        }
        assertTrue(anyReturning);
    }

    @Test
    void cooldownIsThreeSeconds() {
        assertTrue(assassin.usePrimarySkill());
        assertFalse(assassin.usePrimarySkill());
        assertEquals(ShurikenSkill.COOLDOWN, shurikens.getRemainingCooldown(), EPSILON);

        play(ShurikenSkill.COOLDOWN - 0.1f);
        assertFalse(shurikens.isReady());

        play(0.2f);
        assertTrue(shurikens.isReady());
    }

    @Test
    void cooldownFollowsTheCooldownMultiplier() {
        assassin.setStats(new StatsDecorator(assassin.getStats()) {
            @Override
            public float getCooldownMultiplier() {
                return 0.5f;
            }
        });

        assassin.usePrimarySkill();

        assertEquals(ShurikenSkill.COOLDOWN * 0.5f, shurikens.getCooldown(), EPSILON);
    }

    @Test
    void worksWithoutWorld() {
        Player alone = new Assassin(0, 0);

        assertTrue(alone.usePrimarySkill());
        assertFalse(alone.getPrimarySkill().isReady());
    }
}
