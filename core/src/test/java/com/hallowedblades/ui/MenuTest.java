package com.hallowedblades.ui;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.hallowedblades.input.GameAction;
import com.hallowedblades.input.InputController;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MenuTest {

    private final List<String> clicked = new ArrayList<>();
    private final Set<GameAction> justPressed = EnumSet.noneOf(GameAction.class);
    private boolean optionsAvailable;
    private Menu menu;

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
        menu = new Menu()
            .add("Jouer", () -> clicked.add("Jouer"))
            .add("Options", () -> clicked.add("Options"), () -> optionsAvailable)
            .add("Quitter", () -> clicked.add("Quitter"));
        menu.layout(400, 500, 200, 40, 10);
    }

    private void press(GameAction action) {
        justPressed.clear();
        justPressed.add(action);
        menu.handleInput(input);
        justPressed.clear();
    }

    @Test
    void firstButtonIsSelectedAtTheStart() {
        assertEquals(3, menu.getItems().size());
        assertEquals(0, menu.getSelectedIndex());
        assertEquals("Jouer", menu.getItems().get(0).getLabel());
    }

    @Test
    void confirmRunsTheActionOfTheSelectedButton() {
        press(GameAction.CONFIRM);

        assertEquals(List.of("Jouer"), clicked);
    }

    @Test
    void downAndUpSkipTheDisabledButtonAndWrapAround() {
        press(GameAction.MOVE_DOWN);
        assertEquals(2, menu.getSelectedIndex());
        press(GameAction.MOVE_DOWN);
        assertEquals(0, menu.getSelectedIndex());
        press(GameAction.MOVE_UP);
        assertEquals(2, menu.getSelectedIndex());
    }

    @Test
    void enabledButtonIsReachableAgain() {
        optionsAvailable = true;

        press(GameAction.MOVE_DOWN);
        assertEquals(1, menu.getSelectedIndex());
        press(GameAction.CONFIRM);

        assertEquals(List.of("Options"), clicked);
    }

    @Test
    void disabledButtonCanNotBeSelectedNorRun() {
        menu.select(1);
        assertEquals(0, menu.getSelectedIndex());
        assertFalse(menu.getItems().get(1).isEnabled());

        Rectangle options = menu.getItems().get(1).getBounds();
        menu.handlePointer(options.x + 5, options.y + 5, true);

        assertTrue(clicked.isEmpty());
    }

    @Test
    void hoverSelectsAndClickRuns() {
        Rectangle quit = menu.getItems().get(2).getBounds();

        menu.handlePointer(quit.x + 5, quit.y + 5, false);
        assertEquals(2, menu.getSelectedIndex());
        assertTrue(clicked.isEmpty());

        menu.handlePointer(quit.x + 5, quit.y + 5, true);
        assertEquals(List.of("Quitter"), clicked);
    }

    @Test
    void clickOutsideDoesNothing() {
        menu.handlePointer(0, 0, true);

        assertTrue(clicked.isEmpty());
        assertEquals(0, menu.getSelectedIndex());
    }

    @Test
    void buttonsAreStackedAndCentered() {
        Rectangle first = menu.getItems().get(0).getBounds();
        Rectangle second = menu.getItems().get(1).getBounds();

        assertEquals(300, first.x, 0.01f);
        assertEquals(460, first.y, 0.01f);
        assertEquals(410, second.y, 0.01f);
        assertEquals(200, second.width, 0.01f);
    }

    @Test
    void firstEnabledButtonIsSelectedWhenTheFirstOneIsDisabled() {
        Menu other = new Menu().add("Options", () -> { }, () -> false).add("Retour", () -> { });

        assertEquals(1, other.getSelectedIndex());
    }

    @Test
    void leftAndRightAlsoMoveTheSelection() {
        press(GameAction.MOVE_RIGHT);
        assertEquals(2, menu.getSelectedIndex());
        press(GameAction.MOVE_LEFT);
        assertEquals(0, menu.getSelectedIndex());
    }

    @Test
    void backRunsTheBackAction() {
        menu.onBack(() -> clicked.add("Retour"));

        press(GameAction.BACK);

        assertEquals(List.of("Retour"), clicked);
    }

    @Test
    void backDoesNothingWithoutBackAction() {
        press(GameAction.BACK);

        assertTrue(clicked.isEmpty());
    }

    @Test
    void rowLayoutPutsTheButtonsSideBySide() {
        menu.layoutRow(400, 100, 100, 50, 20);

        assertEquals(230, menu.getItems().get(0).getBounds().x, 0.01f);
        assertEquals(350, menu.getItems().get(1).getBounds().x, 0.01f);
        assertEquals(470, menu.getItems().get(2).getBounds().x, 0.01f);
        assertEquals(100, menu.getItems().get(2).getBounds().y, 0.01f);
    }

    @Test
    void emptyMenuDoesNothing() {
        Menu empty = new Menu();

        empty.confirm();
        empty.selectNext();

        assertEquals(0, empty.getSelectedIndex());
    }
}
