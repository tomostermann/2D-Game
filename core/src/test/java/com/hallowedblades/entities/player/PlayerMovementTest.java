package com.hallowedblades.entities.player;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.hallowedblades.debug.DummyWorld;
import com.hallowedblades.entities.effects.StatusEffect;
import com.hallowedblades.entities.effects.StatusEffectType;
import com.hallowedblades.events.EventBus;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PlayerMovementTest {

    private static final float EPSILON = 0.001f;

    private final ScriptedInput input = new ScriptedInput();

    private Player warriorAt(float x, float y) {
        Player warrior = new Warrior(x, y);
        warrior.setInput(input);
        return warrior;
    }

    @Test
    void movesAtItsSpeedInOneSecond() {
        Player warrior = warriorAt(0, 0);
        input.move.set(1, 0);

        warrior.update(1f);

        assertEquals(Warrior.BASE_STATS.getMoveSpeed(), warrior.getPosition().x, EPSILON);
        assertTrue(warrior.isMoving());
    }

    @Test
    void diagonalCoversTheSameDistanceAsStraight() {
        Player warrior = warriorAt(0, 0);
        input.move.set(1, 1).nor();

        warrior.update(1f);

        assertEquals(Warrior.BASE_STATS.getMoveSpeed(), warrior.getPosition().len(), EPSILON);
    }

    @Test
    void assassinIsFasterThanWarrior() {
        Player warrior = warriorAt(0, 0);
        Player assassin = new Assassin(0, 0);
        assassin.setInput(input);
        input.move.set(1, 0);

        warrior.update(1f);
        assassin.update(1f);

        assertTrue(assassin.getPosition().x > warrior.getPosition().x);
    }

    @Test
    void slowEffectReducesTheDistance() {
        Player warrior = warriorAt(0, 0);
        warrior.applyEffect(new StatusEffect(StatusEffectType.SLOW, 0.5f, 10f));
        input.move.set(1, 0);

        warrior.update(1f);

        assertEquals(Warrior.BASE_STATS.getMoveSpeed() / 2f, warrior.getPosition().x, EPSILON);
    }

    @Test
    void noInputMeansNoMovement() {
        Player warrior = warriorAt(5, 5);

        warrior.update(1f);

        assertEquals(new Vector2(5, 5), warrior.getPosition());
        assertFalse(warrior.isMoving());
    }

    @Test
    void wallBlocksOneAxisAndLetsTheOtherSlide() {
        DummyWorld world = new DummyWorld(new EventBus(), new Rectangle(0, 0, 100, 1000));
        Player warrior = warriorAt(80, 100);
        world.setPlayer(warrior);
        input.move.set(1, 1).nor();

        warrior.update(1f);

        assertEquals(80f, warrior.getPosition().x, EPSILON);
        assertTrue(warrior.getPosition().y > 100f);
    }

    @Test
    void facesTheAimDirection() {
        Player warrior = warriorAt(0, 0);
        input.aim.set(0, -1);

        warrior.update(0.016f);

        assertEquals(new Vector2(0, -1), warrior.getFacing());
    }

    @Test
    void factoryCreatesTheChosenClass() {
        assertInstanceOf(Warrior.class, PlayerFactory.create(PlayerClass.WARRIOR, 0, 0));
        assertInstanceOf(Assassin.class, PlayerFactory.create(PlayerClass.ASSASSIN, 0, 0));
    }
}
