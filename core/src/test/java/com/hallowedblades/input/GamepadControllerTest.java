package com.hallowedblades.input;

import com.badlogic.gdx.math.Vector2;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GamepadControllerTest {

    private static final float EPSILON = 0.001f;

    private final FakeGamepad pad = new FakeGamepad();
    private final GamepadController controller = new GamepadController(pad);

    @Test
    void nothingTouchedMeansNoMovementNoActionNoActivity() {
        controller.update();

        assertTrue(controller.getMoveDirection().isZero());
        assertFalse(controller.hasActivity());
        for (GameAction action : GameAction.values()) {
            assertFalse(controller.isPressed(action));
        }
    }

    @Test
    void leftStickMovesWithYUpwards() {
        pad.stick(GamepadAxis.LEFT_X, 0.8f);
        pad.stick(GamepadAxis.LEFT_Y, -0.6f);

        controller.update();

        assertEquals(new Vector2(0.8f, 0.6f).len(), controller.getMoveDirection().len(), EPSILON);
        assertTrue(controller.getMoveDirection().y > 0);
        assertTrue(controller.hasActivity());
    }

    @Test
    void smallStickMovesAreIgnored() {
        pad.stick(GamepadAxis.LEFT_X, 0.1f);
        pad.stick(GamepadAxis.RIGHT_Y, 0.15f);

        controller.update();

        assertTrue(controller.getMoveDirection().isZero());
        assertFalse(controller.isAiming());
        assertFalse(controller.hasActivity());
    }

    @Test
    void dpadMovesAndDiagonalIsNotFaster() {
        pad.press(GamepadButton.DPAD_UP);
        pad.press(GamepadButton.DPAD_RIGHT);

        controller.update();

        assertEquals(1f, controller.getMoveDirection().len(), EPSILON);
    }

    @Test
    void rightStickAimsAndTheAimIsKeptWhenReleased() {
        pad.stick(GamepadAxis.RIGHT_X, -1f);
        controller.update();
        assertEquals(new Vector2(-1, 0), controller.getAimDirection(new Vector2()));

        pad.stick(GamepadAxis.RIGHT_X, 0f);
        controller.update();
        assertEquals(new Vector2(-1, 0), controller.getAimDirection(new Vector2()));
    }

    @Test
    void withoutRightStickThePlayerAimsWhereHeWalks() {
        pad.stick(GamepadAxis.LEFT_Y, 1f);

        controller.update();

        assertEquals(0f, controller.getAimDirection(new Vector2()).x, EPSILON);
        assertEquals(-1f, controller.getAimDirection(new Vector2()).y, EPSILON);
    }

    @Test
    void buttonsGiveTheGameActions() {
        pad.press(GamepadButton.RIGHT_TRIGGER);
        pad.press(GamepadButton.LEFT_BUMPER);
        pad.press(GamepadButton.RIGHT_BUMPER);
        pad.press(GamepadButton.START);
        pad.press(GamepadButton.A);
        pad.press(GamepadButton.B);
        controller.update();
        controller.update();
        pad.buttons.clear();
        controller.update();
        pad.press(GamepadButton.RIGHT_TRIGGER);
        pad.press(GamepadButton.LEFT_BUMPER);
        pad.press(GamepadButton.RIGHT_BUMPER);
        pad.press(GamepadButton.START);
        pad.press(GamepadButton.A);
        pad.press(GamepadButton.B);

        controller.update();

        assertTrue(controller.isJustPressed(GameAction.ATTACK));
        assertTrue(controller.isJustPressed(GameAction.SKILL_PRIMARY));
        assertTrue(controller.isJustPressed(GameAction.SKILL_SECONDARY));
        assertTrue(controller.isJustPressed(GameAction.PAUSE));
        assertTrue(controller.isJustPressed(GameAction.CONFIRM));
        assertTrue(controller.isJustPressed(GameAction.BACK));
    }

    @Test
    void squareAlsoAttacks() {
        pad.press(GamepadButton.X);

        controller.update();

        assertTrue(controller.isPressed(GameAction.ATTACK));
    }

    @Test
    void justPressedLastsOneFrame() {
        controller.update();
        pad.press(GamepadButton.A);

        controller.update();
        assertTrue(controller.isJustPressed(GameAction.CONFIRM));
        controller.update();
        assertFalse(controller.isJustPressed(GameAction.CONFIRM));
        assertTrue(controller.isPressed(GameAction.CONFIRM));
    }

    @Test
    void buttonHeldWhenTheScreenOpensIsNotJustPressed() {
        pad.press(GamepadButton.A);

        controller.update();

        assertFalse(controller.isJustPressed(GameAction.CONFIRM));
    }

    @Test
    void stickPushedCountsAsMenuDirection() {
        controller.update();
        pad.stick(GamepadAxis.LEFT_Y, 0.9f);

        controller.update();

        assertTrue(controller.isJustPressed(GameAction.MOVE_DOWN));
        assertFalse(controller.isPressed(GameAction.MOVE_UP));
    }

    @Test
    void unpluggedGamepadGivesNothing() {
        pad.connected = false;
        pad.press(GamepadButton.A);
        pad.stick(GamepadAxis.LEFT_X, 1f);

        controller.update();

        assertFalse(controller.isPressed(GameAction.CONFIRM));
        assertTrue(controller.getMoveDirection().isZero());
        assertFalse(controller.hasActivity());
    }
}
