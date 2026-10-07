package com.hallowedblades.entities;

import com.badlogic.gdx.math.Rectangle;
import com.hallowedblades.bonus.Bonus;
import com.hallowedblades.bonus.BonusRarity;
import com.hallowedblades.debug.DummyEnemy;
import com.hallowedblades.debug.DummyPlayer;
import com.hallowedblades.debug.DummyWorld;
import com.hallowedblades.entities.effects.StatusEffect;
import com.hallowedblades.entities.effects.StatusEffectType;
import com.hallowedblades.entities.player.Player;
import com.hallowedblades.events.EventBus;
import com.hallowedblades.events.PlayerDiedEvent;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameCharacterTest {

    private static final float EPSILON = 0.001f;

    @Test
    void defenseReducesDamage() {
        DummyEnemy enemy = new DummyEnemy(0, 0, new BaseStats(100f, 0f, 100f, 0f, 1f, 1f));

        float dealt = enemy.takeDamage(20f, null);

        assertEquals(10f, dealt, EPSILON);
        assertEquals(90f, enemy.getHealth(), EPSILON);
    }

    @Test
    void damageNeverGoesBelowZeroAndKills() {
        DummyEnemy enemy = new DummyEnemy(0, 0);

        float dealt = enemy.takeDamage(1000f, null);

        assertEquals(50f, dealt, EPSILON);
        assertEquals(0f, enemy.getHealth(), EPSILON);
        assertTrue(enemy.isDead());
        assertTrue(enemy.isRemoved());
        assertEquals(0f, enemy.takeDamage(10f, null), EPSILON);
    }

    @Test
    void healIsClampedToMaxHealth() {
        DummyEnemy enemy = new DummyEnemy(0, 0);
        enemy.takeDamage(10f, null);

        enemy.heal(1000f);

        assertEquals(50f, enemy.getHealth(), EPSILON);
    }

    @Test
    void slowAndDefenseEffectsChangeEffectiveStats() {
        DummyPlayer player = new DummyPlayer(0, 0, new BaseStats(100f, 10f, 40f, 100f, 1f, 1f));

        player.applyEffect(new StatusEffect(StatusEffectType.SLOW, 0.5f, 1f));
        player.applyEffect(new StatusEffect(StatusEffectType.SHIELD, 0.25f, 1f));

        assertEquals(50f, player.getEffectiveMoveSpeed(), EPSILON);
        assertEquals(50f, player.getEffectiveDefense(), EPSILON);
    }

    @Test
    void sameEffectRefreshesInsteadOfStacking() {
        DummyPlayer player = new DummyPlayer(0, 0);

        player.applyEffect(new StatusEffect(StatusEffectType.SLOW, 0.5f, 1f));
        player.applyEffect(new StatusEffect(StatusEffectType.SLOW, 0.5f, 3f));

        assertEquals(1, player.getEffects().size());
        assertEquals(3f, player.getEffects().get(0).getRemaining(), EPSILON);
    }

    @Test
    void effectsExpire() {
        DummyPlayer player = new DummyPlayer(0, 0);
        player.applyEffect(new StatusEffect(StatusEffectType.INVISIBLE, 0f, 1f));

        player.update(0.5f);
        assertTrue(player.hasEffect(StatusEffectType.INVISIBLE));

        player.update(0.6f);
        assertFalse(player.hasEffect(StatusEffectType.INVISIBLE));
    }

    @Test
    void bonusesModifyPlayerDamageAndSeeDamageDealt() {
        DummyPlayer player = new DummyPlayer(0, 0);
        DummyEnemy enemy = new DummyEnemy(0, 0);
        List<Float> seen = new ArrayList<>();
        player.addBonus(new TestBonus() {
            @Override
            public float modifyOutgoingDamage(Player p, Damageable target, float damage) {
                return damage * 2f;
            }

            @Override
            public void onDamageDealt(Player p, Damageable target, float dealt) {
                seen.add(dealt);
            }
        });

        player.dealDamage(enemy, 10f);

        assertEquals(30f, enemy.getHealth(), EPSILON);
        assertEquals(List.of(20f), seen);
    }

    @Test
    void bonusCanPreventDeath() {
        DummyPlayer player = new DummyPlayer(0, 0);
        player.addBonus(new TestBonus() {
            @Override
            public boolean onLethalDamage(Player p) {
                p.heal(p.getMaxHealth() * 0.3f);
                return true;
            }
        });

        player.takeDamage(1000f, null);

        assertFalse(player.isDead());
        assertEquals(30f, player.getHealth(), EPSILON);
    }

    @Test
    void playerDeathPublishesEventAndKeepsPlayerInWorld() {
        EventBus bus = new EventBus();
        DummyWorld world = new DummyWorld(bus, new Rectangle(0, 0, 100, 100));
        DummyPlayer player = new DummyPlayer(50, 50);
        world.setPlayer(player);
        List<PlayerDiedEvent> events = new ArrayList<>();
        bus.subscribe(PlayerDiedEvent.class, events::add);

        player.takeDamage(1000f, null);

        assertTrue(player.isDead());
        assertFalse(player.isRemoved());
        assertEquals(1, events.size());
    }

    @Test
    void setStatsClampsHealth() {
        DummyEnemy enemy = new DummyEnemy(0, 0);

        enemy.setStats(new BaseStats(20f, 0f, 0f, 0f, 1f, 1f));

        assertEquals(20f, enemy.getHealth(), EPSILON);
    }

    /** Bonus whose methods do nothing, overridden in each test. */
    private abstract static class TestBonus implements Bonus {
        @Override
        public String getName() {
            return "test";
        }

        @Override
        public String getDescription() {
            return "test";
        }

        @Override
        public BonusRarity getRarity() {
            return BonusRarity.SPECIAL;
        }

        @Override
        public void apply(Player player) {
            // Nothing.
        }
    }
}
