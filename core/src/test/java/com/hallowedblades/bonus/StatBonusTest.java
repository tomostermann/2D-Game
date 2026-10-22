package com.hallowedblades.bonus;

import com.hallowedblades.entities.player.Player;
import com.hallowedblades.entities.player.PlayerClass;
import com.hallowedblades.entities.player.Warrior;
import com.hallowedblades.skills.ChargeSkill;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StatBonusTest {

    private static final float EPSILON = 0.01f;

    private Player warrior;

    @BeforeEach
    void setUp() {
        warrior = new Warrior(0, 0);
    }

    @Test
    void damageBonusGivesFifteenPercentDamage() {
        warrior.addBonus(new DamageBonus());

        assertEquals(Warrior.BASE_STATS.getDamage() * 1.15f, warrior.getStats().getDamage(), EPSILON);
        assertEquals(Warrior.BASE_STATS.getDefense(), warrior.getStats().getDefense(), EPSILON);
    }

    @Test
    void defenseBonusGivesFifteenPercentDefense() {
        warrior.addBonus(new DefenseBonus());

        assertEquals(Warrior.BASE_STATS.getDefense() * 1.15f, warrior.getStats().getDefense(), EPSILON);
    }

    @Test
    void healthBonusRaisesMaxAndCurrentHealth() {
        warrior.takeDamage(50f, null);
        float before = warrior.getHealth();

        warrior.addBonus(new HealthBonus());

        float max = Warrior.BASE_STATS.getMaxHealth() * 1.15f;
        assertEquals(max, warrior.getMaxHealth(), EPSILON);
        assertEquals(before + max - Warrior.BASE_STATS.getMaxHealth(), warrior.getHealth(), EPSILON);
    }

    @Test
    void cooldownBonusMakesSkillsRechargeFaster() {
        warrior.addBonus(new CooldownBonus());

        assertEquals(0.85f, warrior.getStats().getCooldownMultiplier(), EPSILON);
        warrior.usePrimarySkill();
        assertEquals(ChargeSkill.COOLDOWN * 0.85f, warrior.getPrimarySkill().getRemainingCooldown(), EPSILON);
    }

    @Test
    void statBonusesStack() {
        warrior.addBonus(new DamageBonus());
        warrior.addBonus(new DamageBonus());

        assertEquals(Warrior.BASE_STATS.getDamage() * 1.15f * 1.15f, warrior.getStats().getDamage(), EPSILON);
        assertEquals(2, warrior.getBonuses().size());
    }

    @Test
    void baseStatsAreNeverChanged() {
        warrior.addBonus(new DamageBonus());

        assertEquals(12f, Warrior.BASE_STATS.getDamage(), EPSILON);
        assertEquals(12f, new Warrior(0, 0).getStats().getDamage(), EPSILON);
    }

    @Test
    void healGivesBackAQuarterOfTheHealthWithoutGoingOver() {
        warrior.takeDamage(100f, null);
        float before = warrior.getHealth();

        warrior.addBonus(new HealBonus());
        assertEquals(before + warrior.getMaxHealth() * 0.25f, warrior.getHealth(), EPSILON);

        warrior.addBonus(new HealBonus());
        warrior.addBonus(new HealBonus());
        warrior.addBonus(new HealBonus());
        assertEquals(warrior.getMaxHealth(), warrior.getHealth(), EPSILON);
    }

    @Test
    void healIsNotKeptInTheActiveBonuses() {
        warrior.takeDamage(50f, null);

        warrior.addBonus(new HealBonus());

        assertTrue(warrior.getBonuses().isEmpty());
    }

    @Test
    void runStateKeepsTheChosenBonuses() {
        RunState run = new RunState(PlayerClass.WARRIOR);
        run.setPlayer(warrior);
        DamageBonus damage = new DamageBonus();
        LifeSteal lifeSteal = new LifeSteal();

        run.applyBonus(damage);
        run.applyBonus(lifeSteal);
        run.nextStage();

        List<Bonus> active = run.getActiveBonuses();
        assertEquals(2, active.size());
        assertSame(damage, active.get(0));
        assertSame(lifeSteal, active.get(1));
        assertEquals(Warrior.BASE_STATS.getDamage() * 1.15f, warrior.getStats().getDamage(), EPSILON);
    }
}
