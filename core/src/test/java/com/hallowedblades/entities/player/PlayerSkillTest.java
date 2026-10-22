package com.hallowedblades.entities.player;

import com.badlogic.gdx.math.Rectangle;
import com.hallowedblades.debug.DummyEnemy;
import com.hallowedblades.debug.DummyWorld;
import com.hallowedblades.events.EventBus;
import com.hallowedblades.input.GameAction;
import com.hallowedblades.skills.ChargeSkill;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PlayerSkillTest {

    private static final float EPSILON = 0.001f;

    private final ScriptedInput input = new ScriptedInput();

    @Test
    void primarySkillKeyActivatesTheSkill() {
        Player warrior = new Warrior(0, 0);
        warrior.setInput(input);
        input.pressed.add(GameAction.SKILL_PRIMARY);

        warrior.update(0.01f);

        assertFalse(warrior.getPrimarySkill().isReady());
    }

    @Test
    void chargingWarriorMovesFaster() {
        Player warrior = new Warrior(0, 0);
        warrior.setInput(input);
        input.move.set(1, 0);
        warrior.usePrimarySkill();

        warrior.update(1f);

        assertEquals(Warrior.BASE_STATS.getMoveSpeed() * 1.5f, warrior.getPosition().x, EPSILON);
    }

    @Test
    void chargeAndAttackInTheSameFrameHitOnceAtOneHundredFiftyPercent() {
        DummyWorld world = new DummyWorld(new EventBus(), new Rectangle(0, 0, 500, 500));
        Player warrior = new Warrior(100, 100);
        warrior.setInput(input);
        world.setPlayer(warrior);
        DummyEnemy enemy = new DummyEnemy(112, 100);
        world.addEntity(enemy);
        world.update(0f);
        input.pressed.add(GameAction.SKILL_PRIMARY);
        input.pressed.add(GameAction.ATTACK);

        world.update(0.01f);

        float expected = DummyEnemy.DEFAULT_STATS.getMaxHealth()
            - Warrior.BASE_STATS.getDamage() * ChargeSkill.DAMAGE_MULTIPLIER;
        assertEquals(expected, enemy.getHealth(), EPSILON);
    }

    @Test
    void noSkillMeansNothingHappens() {
        Player noSkills = new Player(0, 0, Player.HITBOX_SIZE, Player.HITBOX_SIZE, Warrior.BASE_STATS,
            PlayerClass.WARRIOR) {
        };

        assertNull(noSkills.getSecondarySkill());
        assertFalse(noSkills.usePrimarySkill());
        assertFalse(noSkills.useSecondarySkill());
    }

    @Test
    void secondarySkillKeyActivatesTheSkill() {
        Player warrior = new Warrior(0, 0);
        warrior.setInput(input);
        input.pressed.add(GameAction.SKILL_SECONDARY);

        warrior.update(0.01f);

        assertFalse(warrior.getSecondarySkill().isReady());
        assertTrue(warrior.getPrimarySkill().isReady());
    }
}
