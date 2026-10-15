package com.hallowedblades.bonus;

import com.hallowedblades.entities.player.Player;
import com.hallowedblades.entities.player.Warrior;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BonusFactoryTest {

    private static final int ROLLS = 10000;

    private BonusFactory factory;
    private Player player;

    @BeforeEach
    void setUp() {
        factory = BonusFactory.createDefault(new Random(42));
        player = new Warrior(0, 0);
    }

    @Test
    void rollsThreeDifferentBonuses() {
        for (int i = 0; i < 200; i++) {
            List<Bonus> choices = factory.rollChoices(3, player);
            assertEquals(3, choices.size());
            Set<Class<?>> classes = new HashSet<>();
            for (Bonus bonus : choices) {
                classes.add(bonus.getClass());
            }
            assertEquals(3, classes.size());
        }
    }

    @Test
    void aboutEightyPercentStatAndTwentyPercentSpecial() {
        int special = 0;
        for (int i = 0; i < ROLLS; i++) {
            if (factory.rollChoices(1, player).get(0).getRarity() == BonusRarity.SPECIAL) {
                special++;
            }
        }
        float ratio = special / (float) ROLLS;
        assertEquals(0.2f, ratio, 0.02f);
    }

    @Test
    void everyStatBonusCanBeRolled() {
        player.takeDamage(50f, null);
        Set<Class<?>> seen = new HashSet<>();
        for (int i = 0; i < 2000; i++) {
            for (Bonus bonus : factory.rollChoices(3, player)) {
                seen.add(bonus.getClass());
            }
        }
        assertTrue(seen.containsAll(List.of(DamageBonus.class, DefenseBonus.class, HealthBonus.class,
            CooldownBonus.class, HealBonus.class, LifeSteal.class, Execution.class, SecondChance.class)));
    }

    @Test
    void healIsNotOfferedAtFullHealth() {
        for (int i = 0; i < 2000; i++) {
            for (Bonus bonus : factory.rollChoices(3, player)) {
                assertFalse(bonus instanceof HealBonus);
            }
        }
    }

    @Test
    void secondChanceIsNeverOfferedTwice() {
        player.addBonus(new SecondChance());

        for (int i = 0; i < 2000; i++) {
            for (Bonus bonus : factory.rollChoices(3, player)) {
                assertFalse(bonus instanceof SecondChance);
            }
        }
    }

    @Test
    void ownedSpecialsAreNotOfferedButStatsAre() {
        player.addBonus(new LifeSteal());
        player.addBonus(new DamageBonus());

        boolean damageSeen = false;
        for (int i = 0; i < 2000; i++) {
            for (Bonus bonus : factory.rollChoices(3, player)) {
                assertFalse(bonus instanceof LifeSteal);
                damageSeen |= bonus instanceof DamageBonus;
            }
        }
        assertTrue(damageSeen);
    }

    @Test
    void stillThreeChoicesWhenEverySpecialIsOwned() {
        player.addBonus(new LifeSteal());
        player.addBonus(new Execution());
        player.addBonus(new SecondChance());

        for (int i = 0; i < 200; i++) {
            List<Bonus> choices = factory.rollChoices(3, player);
            assertEquals(3, choices.size());
            for (Bonus bonus : choices) {
                assertEquals(BonusRarity.STAT, bonus.getRarity());
            }
        }
    }

    @Test
    void sameSeedGivesSameChoices() {
        BonusFactory other = BonusFactory.createDefault(new Random(42));

        for (int i = 0; i < 50; i++) {
            List<Bonus> a = factory.rollChoices(3, player);
            List<Bonus> b = other.rollChoices(3, player);
            for (int j = 0; j < 3; j++) {
                assertEquals(a.get(j).getClass(), b.get(j).getClass());
            }
        }
    }
}
