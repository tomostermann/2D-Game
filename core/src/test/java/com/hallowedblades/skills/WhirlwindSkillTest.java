package com.hallowedblades.skills;

import com.badlogic.gdx.math.Rectangle;
import com.hallowedblades.debug.DummyEnemy;
import com.hallowedblades.debug.DummyWorld;
import com.hallowedblades.entities.StatsDecorator;
import com.hallowedblades.entities.effects.StatusEffectType;
import com.hallowedblades.entities.player.Player;
import com.hallowedblades.entities.player.Warrior;
import com.hallowedblades.events.EventBus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WhirlwindSkillTest {

    private static final float EPSILON = 0.001f;
    private static final float FRAME = 1f / 60f;
    private static final float ENEMY_HEALTH = DummyEnemy.DEFAULT_STATS.getMaxHealth();
    private static final float TICK_DAMAGE = Warrior.BASE_STATS.getDamage() * WhirlwindSkill.TICK_DAMAGE_RATIO;

    private DummyWorld world;
    private Player warrior;
    private WhirlwindSkill whirlwind;

    @BeforeEach
    void setUp() {
        world = new DummyWorld(new EventBus(), new Rectangle(0, 0, 500, 500));
        warrior = new Warrior(100, 100);
        world.setPlayer(warrior);
        world.update(0f);
        whirlwind = (WhirlwindSkill) warrior.getSecondarySkill();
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
            warrior.update(FRAME);
        }
    }

    @Test
    void warriorHasWhirlwindAsSecondarySkill() {
        assertInstanceOf(WhirlwindSkill.class, warrior.getSecondarySkill());
        assertEquals("Tournoiement", whirlwind.getName());
        assertTrue(whirlwind.isReady());
    }

    @Test
    void shieldRaisesDefenseTo125Percent() {
        warrior.useSecondarySkill();

        assertTrue(warrior.hasEffect(StatusEffectType.SHIELD));
        assertEquals(Warrior.BASE_STATS.getDefense() * 1.25f, warrior.getEffectiveDefense(), EPSILON);
    }

    @Test
    void shieldReducesDamageTaken() {
        DummyEnemy enemy = enemyAt(300, 300);
        Player other = new Warrior(0, 0);
        float normal = other.takeDamage(20f, enemy);

        warrior.useSecondarySkill();
        float shielded = warrior.takeDamage(20f, enemy);

        assertTrue(shielded < normal);
    }

    @Test
    void hitsEveryEnemyAroundRightAway() {
        DummyEnemy right = enemyAt(118, 100);
        DummyEnemy left = enemyAt(82, 100);
        DummyEnemy above = enemyAt(100, 118);

        warrior.useSecondarySkill();
        warrior.update(FRAME);

        assertEquals(ENEMY_HEALTH - TICK_DAMAGE, right.getHealth(), EPSILON);
        assertEquals(ENEMY_HEALTH - TICK_DAMAGE, left.getHealth(), EPSILON);
        assertEquals(ENEMY_HEALTH - TICK_DAMAGE, above.getHealth(), EPSILON);
    }

    @Test
    void doesNotHitFarEnemies() {
        DummyEnemy far = enemyAt(200, 100);

        warrior.useSecondarySkill();
        play(WhirlwindSkill.DURATION);

        assertEquals(ENEMY_HEALTH, far.getHealth(), EPSILON);
    }

    @Test
    void hitsFourTimesInTwoSeconds() {
        DummyEnemy enemy = enemyAt(115, 100);

        warrior.useSecondarySkill();
        play(WhirlwindSkill.DURATION + 0.5f);

        assertEquals(ENEMY_HEALTH - WhirlwindSkill.TICK_COUNT * TICK_DAMAGE, enemy.getHealth(), EPSILON);
    }

    @Test
    void spinAndShieldEndAfterTwoSeconds() {
        warrior.useSecondarySkill();

        play(WhirlwindSkill.DURATION - 0.1f);
        assertTrue(whirlwind.isSpinning());

        play(0.2f);
        assertFalse(whirlwind.isSpinning());
        assertFalse(warrior.hasEffect(StatusEffectType.SHIELD));
        assertEquals(Warrior.BASE_STATS.getDefense(), warrior.getEffectiveDefense(), EPSILON);
    }

    @Test
    void noBasicAttackWhileSpinning() {
        DummyEnemy enemy = enemyAt(112, 100);

        warrior.useSecondarySkill();

        assertFalse(warrior.canAttack());
        assertFalse(warrior.attack());
        play(WhirlwindSkill.DURATION + 0.1f);
        float afterSpin = enemy.getHealth();
        assertTrue(warrior.attack());
        assertEquals(afterSpin - Warrior.BASE_STATS.getDamage(), enemy.getHealth(), EPSILON);
    }

    @Test
    void canStillMoveWhileSpinning() {
        warrior.useSecondarySkill();

        assertEquals(Warrior.BASE_STATS.getMoveSpeed(), warrior.getEffectiveMoveSpeed(), EPSILON);
    }

    @Test
    void cooldownIsFiveSeconds() {
        assertTrue(warrior.useSecondarySkill());
        assertFalse(warrior.useSecondarySkill());
        assertEquals(WhirlwindSkill.COOLDOWN, whirlwind.getRemainingCooldown(), EPSILON);

        play(WhirlwindSkill.COOLDOWN - 0.1f);
        assertFalse(whirlwind.isReady());

        play(0.2f);
        assertTrue(whirlwind.isReady());
        assertTrue(warrior.useSecondarySkill());
    }

    @Test
    void cooldownFollowsTheCooldownMultiplier() {
        warrior.setStats(new StatsDecorator(warrior.getStats()) {
            @Override
            public float getCooldownMultiplier() {
                return 0.5f;
            }
        });

        warrior.useSecondarySkill();

        assertEquals(WhirlwindSkill.COOLDOWN * 0.5f, whirlwind.getCooldown(), EPSILON);
    }

    @Test
    void worksWithoutWorld() {
        Player alone = new Warrior(0, 0);

        assertTrue(alone.useSecondarySkill());
        alone.update(1f);

        assertTrue(((WhirlwindSkill) alone.getSecondarySkill()).isSpinning());
    }
}
