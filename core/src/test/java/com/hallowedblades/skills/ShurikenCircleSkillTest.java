package com.hallowedblades.skills;

import com.badlogic.gdx.math.Rectangle;
import com.hallowedblades.debug.DummyEnemy;
import com.hallowedblades.debug.DummyWorld;
import com.hallowedblades.entities.Entity;
import com.hallowedblades.entities.StatsDecorator;
import com.hallowedblades.entities.effects.StatusEffectType;
import com.hallowedblades.entities.enemies.Skeleton;
import com.hallowedblades.entities.player.Assassin;
import com.hallowedblades.entities.player.Player;
import com.hallowedblades.entities.projectiles.CircleShuriken;
import com.hallowedblades.events.EventBus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ShurikenCircleSkillTest {

    private static final float EPSILON = 0.001f;
    private static final float FRAME = 1f / 60f;
    private static final float ENEMY_HEALTH = DummyEnemy.DEFAULT_STATS.getMaxHealth();
    private static final float HIT_DAMAGE = Assassin.BASE_STATS.getDamage() * ShurikenCircleSkill.DAMAGE_RATIO;

    private DummyWorld world;
    private Player assassin;
    private ShurikenCircleSkill circle;

    @BeforeEach
    void setUp() {
        world = new DummyWorld(new EventBus(), new Rectangle(0, 0, 500, 500));
        assassin = new Assassin(100, 100);
        world.setPlayer(assassin);
        world.update(0f);
        circle = (ShurikenCircleSkill) assassin.getSecondarySkill();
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

    private List<CircleShuriken> shurikens() {
        List<CircleShuriken> result = new ArrayList<>();
        for (Entity entity : world.getEntities()) {
            if (entity instanceof CircleShuriken shuriken) {
                result.add(shuriken);
            }
        }
        return result;
    }

    @Test
    void assassinHasTheCircleAsSecondarySkill() {
        assertInstanceOf(ShurikenCircleSkill.class, assassin.getSecondarySkill());
        assertEquals("Cercle de shurikens", circle.getName());
        assertTrue(circle.isReady());
    }

    @Test
    void shurikensFormACircleAndWait() {
        assassin.useSecondarySkill();
        play(0.5f);

        List<CircleShuriken> thrown = shurikens();
        assertEquals(ShurikenCircleSkill.COUNT, thrown.size());
        for (CircleShuriken shuriken : thrown) {
            assertTrue(shuriken.isHolding());
            assertEquals(ShurikenCircleSkill.RADIUS, shuriken.getPosition().dst(100, 100), 3f);
        }
    }

    @Test
    void crossedEnemiesAreHurtAndSlowedForOneSecond() {
        DummyEnemy enemy = enemyAt(130, 100);

        assassin.useSecondarySkill();
        play(0.5f);
        assertEquals(ENEMY_HEALTH - HIT_DAMAGE, enemy.getHealth(), EPSILON);
        assertTrue(enemy.hasEffect(StatusEffectType.SLOW));

        play(1f);
        assertFalse(enemy.hasEffect(StatusEffectType.SLOW));
        assertEquals(ENEMY_HEALTH - HIT_DAMAGE, enemy.getHealth(), EPSILON);
    }

    @Test
    void assassinIsInvisibleOnlyInsideTheCircle() {
        assassin.useSecondarySkill();
        play(0.1f);
        assertTrue(assassin.hasEffect(StatusEffectType.INVISIBLE));

        assassin.getPosition().set(100 + ShurikenCircleSkill.RADIUS + 10, 100);
        play(0.05f);
        assertFalse(assassin.hasEffect(StatusEffectType.INVISIBLE));

        assassin.getPosition().set(110, 100);
        play(0.05f);
        assertTrue(assassin.hasEffect(StatusEffectType.INVISIBLE));
    }

    @Test
    void enemiesLoseTheInvisibleAssassin() {
        Skeleton skeleton = new Skeleton(140, 100);
        world.addEntity(skeleton);
        world.update(0f);
        assertTrue(skeleton.canSeeTarget());

        assassin.useSecondarySkill();
        play(0.1f);

        assertFalse(skeleton.canSeeTarget());
    }

    @Test
    void firstAttackClosesTheCircle() {
        assassin.useSecondarySkill();
        play(0.5f);

        assassin.attack();
        world.update(FRAME);

        assertFalse(circle.isOpen());
        assertFalse(assassin.hasEffect(StatusEffectType.INVISIBLE));
        for (CircleShuriken shuriken : shurikens()) {
            assertTrue(shuriken.isReturning());
        }
        play(1f);
        assertTrue(shurikens().isEmpty());
    }

    @Test
    void closingShurikensHurtAndSlowAgain() {
        DummyEnemy enemy = enemyAt(130, 100);
        assassin.useSecondarySkill();
        play(0.5f);
        play(1.1f);
        assertFalse(enemy.hasEffect(StatusEffectType.SLOW));

        assassin.attack();
        play(0.3f);

        assertEquals(ENEMY_HEALTH - 2 * HIT_DAMAGE, enemy.getHealth(), EPSILON);
        assertTrue(enemy.hasEffect(StatusEffectType.SLOW));
    }

    @Test
    void circleClosesOnItsOwnAfterItsDuration() {
        assassin.useSecondarySkill();

        play(ShurikenCircleSkill.MAX_DURATION + 0.1f);

        assertFalse(circle.isOpen());
        assertFalse(assassin.hasEffect(StatusEffectType.INVISIBLE));
        for (CircleShuriken shuriken : shurikens()) {
            assertTrue(shuriken.isReturning());
        }
    }

    @Test
    void cooldownIsSevenSeconds() {
        assertTrue(assassin.useSecondarySkill());
        assertFalse(assassin.useSecondarySkill());
        assertEquals(ShurikenCircleSkill.COOLDOWN, circle.getRemainingCooldown(), EPSILON);

        play(ShurikenCircleSkill.COOLDOWN - 0.1f);
        assertFalse(circle.isReady());

        play(0.2f);
        assertTrue(circle.isReady());
    }

    @Test
    void cooldownFollowsTheCooldownMultiplier() {
        assassin.setStats(new StatsDecorator(assassin.getStats()) {
            @Override
            public float getCooldownMultiplier() {
                return 0.5f;
            }
        });

        assassin.useSecondarySkill();

        assertEquals(ShurikenCircleSkill.COOLDOWN * 0.5f, circle.getCooldown(), EPSILON);
    }

    @Test
    void worksWithoutWorld() {
        Player alone = new Assassin(0, 0);

        assertTrue(alone.useSecondarySkill());
        alone.update(0.1f);

        assertTrue(alone.hasEffect(StatusEffectType.INVISIBLE));
    }
}
