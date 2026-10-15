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

class ChargeSkillTest {

    private static final float EPSILON = 0.001f;
    private static final float ENEMY_HEALTH = DummyEnemy.DEFAULT_STATS.getMaxHealth();
    private static final float DAMAGE = Warrior.BASE_STATS.getDamage();
    private static final float ATTACK_COOLDOWN = 1f / Warrior.BASE_STATS.getAttackSpeed();

    private DummyWorld world;
    private Player warrior;
    private ChargeSkill charge;

    @BeforeEach
    void setUp() {
        world = new DummyWorld(new EventBus(), new Rectangle(0, 0, 500, 500));
        warrior = new Warrior(100, 100);
        world.setPlayer(warrior);
        world.update(0f);
        charge = (ChargeSkill) warrior.getPrimarySkill();
    }

    private DummyEnemy enemyAt(float x, float y) {
        DummyEnemy enemy = new DummyEnemy(x, y);
        world.addEntity(enemy);
        world.update(0f);
        return enemy;
    }

    @Test
    void warriorHasChargeAsPrimarySkill() {
        assertInstanceOf(ChargeSkill.class, warrior.getPrimarySkill());
        assertEquals("Charge", charge.getName());
        assertTrue(charge.isReady());
    }

    @Test
    void chargeGivesFiftyPercentMoreSpeed() {
        assertTrue(warrior.usePrimarySkill());

        assertTrue(charge.isCharging());
        assertEquals(Warrior.BASE_STATS.getMoveSpeed() * 1.5f, warrior.getEffectiveMoveSpeed(), EPSILON);
    }

    @Test
    void chargeDealsNoDamageByItself() {
        DummyEnemy enemy = enemyAt(112, 100);

        warrior.usePrimarySkill();
        warrior.update(0.5f);

        assertEquals(ENEMY_HEALTH, enemy.getHealth(), EPSILON);
    }

    @Test
    void nextAttackDealsOneHundredFiftyPercentDamage() {
        DummyEnemy enemy = enemyAt(112, 100);

        warrior.usePrimarySkill();
        warrior.attack();

        assertEquals(ENEMY_HEALTH - DAMAGE * ChargeSkill.DAMAGE_MULTIPLIER, enemy.getHealth(), EPSILON);
    }

    @Test
    void onlyTheNextAttackIsEmpowered() {
        DummyEnemy enemy = enemyAt(112, 100);

        warrior.usePrimarySkill();
        warrior.attack();
        warrior.update(ATTACK_COOLDOWN + 0.01f);
        warrior.attack();

        assertEquals(ENEMY_HEALTH - DAMAGE * ChargeSkill.DAMAGE_MULTIPLIER - DAMAGE, enemy.getHealth(), EPSILON);
    }

    @Test
    void empoweredAttackStartsTheNormalAttackCooldown() {
        enemyAt(112, 100);

        warrior.usePrimarySkill();
        assertTrue(warrior.attack());

        assertFalse(warrior.attack());
        assertEquals(ATTACK_COOLDOWN, warrior.getAttackCooldown(), EPSILON);
    }

    @Test
    void hittingWithTheEmpoweredAttackEndsTheCharge() {
        enemyAt(112, 100);

        warrior.usePrimarySkill();
        warrior.attack();
        warrior.update(0.01f);

        assertFalse(charge.isCharging());
        assertFalse(warrior.hasEffect(StatusEffectType.SPEED_BOOST));
    }

    @Test
    void missingKeepsTheBonus() {
        DummyEnemy behind = enemyAt(88, 100);

        warrior.usePrimarySkill();
        warrior.attack();
        warrior.update(0.01f);

        assertEquals(ENEMY_HEALTH, behind.getHealth(), EPSILON);
        assertTrue(warrior.isNextAttackEmpowered());
        assertTrue(charge.isCharging());
    }

    @Test
    void bonusIsLostAfterTwoSeconds() {
        DummyEnemy enemy = enemyAt(112, 100);

        warrior.usePrimarySkill();
        warrior.update(ChargeSkill.DURATION - 0.05f);
        assertTrue(charge.isCharging());
        warrior.update(0.1f);

        assertFalse(charge.isCharging());
        assertFalse(warrior.isNextAttackEmpowered());
        assertEquals(Warrior.BASE_STATS.getMoveSpeed(), warrior.getEffectiveMoveSpeed(), EPSILON);
        warrior.attack();
        assertEquals(ENEMY_HEALTH - DAMAGE, enemy.getHealth(), EPSILON);
    }

    @Test
    void cooldownIsThreeSeconds() {
        assertTrue(warrior.usePrimarySkill());
        assertFalse(charge.isReady());
        assertFalse(warrior.usePrimarySkill());
        assertEquals(ChargeSkill.COOLDOWN, charge.getRemainingCooldown(), EPSILON);

        warrior.update(ChargeSkill.COOLDOWN - 0.05f);
        assertFalse(charge.isReady());

        warrior.update(0.1f);
        assertTrue(charge.isReady());
        assertEquals(0f, charge.getRemainingCooldown(), EPSILON);
        assertTrue(warrior.usePrimarySkill());
    }

    @Test
    void cooldownFollowsTheCooldownMultiplier() {
        warrior.setStats(new StatsDecorator(warrior.getStats()) {
            @Override
            public float getCooldownMultiplier() {
                return 0.5f;
            }
        });

        warrior.usePrimarySkill();

        assertEquals(ChargeSkill.COOLDOWN * 0.5f, charge.getRemainingCooldown(), EPSILON);
        assertEquals(ChargeSkill.COOLDOWN * 0.5f, charge.getCooldown(), EPSILON);
    }
}
