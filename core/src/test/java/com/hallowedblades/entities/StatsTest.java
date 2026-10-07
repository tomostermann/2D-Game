package com.hallowedblades.entities;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class StatsTest {

    private static final Stats BASE = new BaseStats(100f, 10f, 20f, 120f, 1.5f, 1f);

    @Test
    void baseStatsReturnsGivenValues() {
        assertEquals(100f, BASE.getMaxHealth());
        assertEquals(10f, BASE.getDamage());
        assertEquals(20f, BASE.getDefense());
        assertEquals(120f, BASE.getMoveSpeed());
        assertEquals(1.5f, BASE.getAttackSpeed());
        assertEquals(1f, BASE.getCooldownMultiplier());
    }

    @Test
    void decoratorForwardsEverythingItDoesNotOverride() {
        Stats decorated = new StatsDecorator(BASE) {
            @Override
            public float getDamage() {
                return wrapped.getDamage() * 2f;
            }
        };

        assertEquals(20f, decorated.getDamage());
        assertEquals(100f, decorated.getMaxHealth());
        assertEquals(20f, decorated.getDefense());
        assertEquals(120f, decorated.getMoveSpeed());
        assertEquals(1.5f, decorated.getAttackSpeed());
        assertEquals(1f, decorated.getCooldownMultiplier());
    }

    @Test
    void decoratorsStack() {
        Stats once = new StatsDecorator(BASE) {
            @Override
            public float getDamage() {
                return wrapped.getDamage() + 5f;
            }
        };
        Stats twice = new StatsDecorator(once) {
            @Override
            public float getDamage() {
                return wrapped.getDamage() + 5f;
            }
        };

        assertEquals(20f, twice.getDamage());
    }
}
