package com.hallowedblades.input;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.math.Vector2;
import com.hallowedblades.settings.Settings;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class KeyboardMouseControllerTest {

    private static final float EPSILON = 0.001f;

    private final FakeInput fake = new FakeInput();
    private final Settings settings = new Settings();
    // Screen = world in tests, so mouse positions are easy to read.
    private final KeyboardMouseController controller =
        new KeyboardMouseController(fake.asInput(), settings, screen -> screen);

    @Test
    void nothingPressedMeansNoMovementAndNoAction() {
        controller.update();

        assertTrue(controller.getMoveDirection().isZero());
        for (GameAction action : GameAction.values()) {
            assertFalse(controller.isPressed(action));
        }
    }

    @Test
    void defaultKeysMoveInTheRightDirection() {
        fake.press(Input.Keys.W);
        controller.update();
        assertEquals(1f, controller.getMoveDirection().y, EPSILON);

        fake.release(Input.Keys.W);
        fake.press(Input.Keys.A);
        controller.update();
        assertEquals(-1f, controller.getMoveDirection().x, EPSILON);
    }

    @Test
    void diagonalIsNotFasterThanStraight() {
        fake.press(Input.Keys.W);
        fake.press(Input.Keys.D);
        controller.update();

        Vector2 direction = controller.getMoveDirection();
        assertEquals(1f, direction.len(), EPSILON);
        assertEquals(direction.x, direction.y, EPSILON);
    }

    @Test
    void oppositeKeysCancelEachOther() {
        fake.press(Input.Keys.A);
        fake.press(Input.Keys.D);
        controller.update();

        assertTrue(controller.getMoveDirection().isZero());
    }

    @Test
    void justPressedLastsOneFrame() {
        controller.update();
        fake.press(Input.Keys.Q);

        controller.update();
        assertTrue(controller.isJustPressed(GameAction.SKILL_PRIMARY));
        assertTrue(controller.isPressed(GameAction.SKILL_PRIMARY));

        controller.update();
        assertFalse(controller.isJustPressed(GameAction.SKILL_PRIMARY));
        assertTrue(controller.isPressed(GameAction.SKILL_PRIMARY));
    }

    @Test
    void keyHeldBeforeTheFirstUpdateIsNotJustPressed() {
        fake.press(Input.Keys.ENTER);

        controller.update();
        assertTrue(controller.isPressed(GameAction.CONFIRM));
        assertFalse(controller.isJustPressed(GameAction.CONFIRM));

        fake.release(Input.Keys.ENTER);
        controller.update();
        fake.press(Input.Keys.ENTER);
        controller.update();
        assertTrue(controller.isJustPressed(GameAction.CONFIRM));
    }

    @Test
    void activityMeansAKeyOrTheMouseWasUsed() {
        controller.update();
        assertFalse(controller.hasActivity());

        fake.press(Input.Keys.W);
        controller.update();
        assertTrue(controller.hasActivity());

        fake.release(Input.Keys.W);
        controller.update();
        assertFalse(controller.hasActivity());

        fake.moveMouse(10, 20);
        controller.update();
        assertTrue(controller.hasActivity());
    }

    @Test
    void leftClickAttacks() {
        controller.update();
        fake.pressButton(Input.Buttons.LEFT);
        controller.update();

        assertTrue(controller.isJustPressed(GameAction.ATTACK));
    }

    @Test
    void reboundKeyWorksImmediately() {
        settings.setKey(GameAction.SKILL_PRIMARY, Input.Keys.F);
        fake.press(Input.Keys.Q);
        controller.update();
        assertFalse(controller.isPressed(GameAction.SKILL_PRIMARY));

        fake.press(Input.Keys.F);
        controller.update();
        assertTrue(controller.isPressed(GameAction.SKILL_PRIMARY));
    }

    @Test
    void aimPointsFromPlayerToMouse() {
        fake.moveMouse(110, 100);

        Vector2 aim = controller.getAimDirection(new Vector2(100, 100));

        assertEquals(1f, aim.x, EPSILON);
        assertEquals(0f, aim.y, EPSILON);
    }

    @Test
    void mouseOnPlayerKeepsLastAim() {
        fake.moveMouse(100, 110);
        controller.getAimDirection(new Vector2(100, 100));

        fake.moveMouse(100, 100);
        Vector2 aim = controller.getAimDirection(new Vector2(100, 100));

        assertEquals(0f, aim.x, EPSILON);
        assertEquals(1f, aim.y, EPSILON);
    }
}
