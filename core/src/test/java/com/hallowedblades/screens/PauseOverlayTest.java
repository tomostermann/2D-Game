package com.hallowedblades.screens;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.hallowedblades.input.GameAction;
import com.hallowedblades.input.InputController;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.EnumSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PauseOverlayTest {

    private final Set<GameAction> justPressed = EnumSet.noneOf(GameAction.class);
    private int quits;
    private int options;
    private boolean optionsAvailable;
    private PauseOverlay pause;

    private final InputController input = new InputController() {
        @Override
        public void update() {
        }

        @Override
        public Vector2 getMoveDirection() {
            return new Vector2();
        }

        @Override
        public Vector2 getAimDirection(Vector2 playerPosition) {
            return new Vector2(1, 0);
        }

        @Override
        public boolean isPressed(GameAction action) {
            return justPressed.contains(action);
        }

        @Override
        public boolean isJustPressed(GameAction action) {
            return justPressed.contains(action);
        }
    };

    @BeforeEach
    void setUp() {
        pause = new PauseOverlay(() -> quits++, () -> options++, () -> optionsAvailable);
    }

    private void press(GameAction action) {
        justPressed.clear();
        justPressed.add(action);
        pause.handleInput(input);
        justPressed.clear();
    }

    @Test
    void closedAtTheStart() {
        assertFalse(pause.isOpen());
    }

    @Test
    void hasResumeOptionsQuit() {
        assertEquals("Reprendre", pause.getMenu().getItems().get(0).getLabel());
        assertEquals("Options", pause.getMenu().getItems().get(1).getLabel());
        assertEquals("Quitter la partie", pause.getMenu().getItems().get(2).getLabel());
    }

    @Test
    void resumeClosesThePause() {
        pause.open();

        press(GameAction.CONFIRM);

        assertFalse(pause.isOpen());
        assertEquals(0, quits);
    }

    @Test
    void backClosesThePause() {
        pause.open();

        press(GameAction.BACK);

        assertFalse(pause.isOpen());
    }

    @Test
    void quitLeavesTheGame() {
        pause.open();
        press(GameAction.MOVE_DOWN);

        press(GameAction.CONFIRM);

        assertEquals(1, quits);
    }

    @Test
    void optionsAreSkippedWhileUnavailable() {
        pause.open();
        press(GameAction.MOVE_DOWN);

        assertEquals(2, pause.getMenu().getSelectedIndex());
    }

    @Test
    void optionsOpenWhenAvailable() {
        optionsAvailable = true;
        pause.open();
        press(GameAction.MOVE_DOWN);

        press(GameAction.CONFIRM);

        assertEquals(1, options);
    }

    @Test
    void reopeningHighlightsResumeAgain() {
        pause.open();
        press(GameAction.MOVE_DOWN);
        press(GameAction.BACK);

        pause.open();

        assertEquals(0, pause.getMenu().getSelectedIndex());
    }

    @Test
    void inputIsIgnoredWhenClosed() {
        press(GameAction.MOVE_DOWN);
        press(GameAction.CONFIRM);

        assertEquals(0, quits);
        assertFalse(pause.isOpen());
    }

    @Test
    void buttonsAreCentered() {
        pause.layout(1000, 500);
        Rectangle resume = pause.getMenu().getItems().get(0).getBounds();

        assertEquals(500 - PauseOverlay.BUTTON_WIDTH / 2f, resume.x, 0.01f);
        assertTrue(pause.getMenu().getItems().get(1).getBounds().y < resume.y);
    }
}
