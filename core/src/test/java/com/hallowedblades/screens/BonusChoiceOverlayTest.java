package com.hallowedblades.screens;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.hallowedblades.bonus.Bonus;
import com.hallowedblades.bonus.BonusFactory;
import com.hallowedblades.bonus.RunState;
import com.hallowedblades.entities.player.Player;
import com.hallowedblades.entities.player.PlayerClass;
import com.hallowedblades.entities.player.Warrior;
import com.hallowedblades.events.CampClearedEvent;
import com.hallowedblades.events.EventBus;
import com.hallowedblades.input.GameAction;
import com.hallowedblades.input.InputController;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.EnumSet;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BonusChoiceOverlayTest {

    private EventBus bus;
    private RunState run;
    private Player player;
    private BonusChoiceOverlay overlay;
    private final Set<GameAction> justPressed = EnumSet.noneOf(GameAction.class);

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
        bus = new EventBus();
        run = new RunState(PlayerClass.WARRIOR);
        player = new Warrior(0, 0);
        run.setPlayer(player);
        overlay = new BonusChoiceOverlay(BonusFactory.createDefault(new Random(7)), run, bus);
        overlay.layout(1280, 720);
    }

    private void press(GameAction action) {
        justPressed.clear();
        justPressed.add(action);
        overlay.handleInput(input);
        justPressed.clear();
    }

    @Test
    void closedAtTheStart() {
        assertFalse(overlay.isOpen());
    }

    @Test
    void clearedCampOpensThreeChoices() {
        bus.publish(new CampClearedEvent(1, 3));

        assertTrue(overlay.isOpen());
        assertEquals(BonusChoiceOverlay.CHOICE_COUNT, overlay.getChoices().size());
        assertEquals(0, overlay.getSelectedIndex());
    }

    @Test
    void leftAndRightMoveTheSelectionAndWrapAround() {
        bus.publish(new CampClearedEvent(1, 3));

        press(GameAction.MOVE_RIGHT);
        assertEquals(1, overlay.getSelectedIndex());
        press(GameAction.MOVE_RIGHT);
        press(GameAction.MOVE_RIGHT);
        assertEquals(0, overlay.getSelectedIndex());
        press(GameAction.MOVE_LEFT);
        assertEquals(2, overlay.getSelectedIndex());
    }

    @Test
    void confirmGivesTheSelectedBonusAndCloses() {
        bus.publish(new CampClearedEvent(1, 3));
        press(GameAction.MOVE_RIGHT);
        Bonus expected = overlay.getChoices().get(1);

        press(GameAction.CONFIRM);

        assertFalse(overlay.isOpen());
        assertSame(expected, run.getActiveBonuses().get(0));
        assertSame(expected, player.getBonuses().get(0));
    }

    @Test
    void inputIsIgnoredWhenClosed() {
        press(GameAction.CONFIRM);

        assertTrue(run.getActiveBonuses().isEmpty());
    }

    @Test
    void hoveringACardSelectsItAndClickingChoosesIt() {
        bus.publish(new CampClearedEvent(1, 3));
        Rectangle third = overlay.getCardBounds(2);
        Bonus expected = overlay.getChoices().get(2);

        overlay.handlePointer(third.x + 10, third.y + 10, false);
        assertEquals(2, overlay.getSelectedIndex());
        assertTrue(overlay.isOpen());

        overlay.handlePointer(third.x + 10, third.y + 10, true);
        assertFalse(overlay.isOpen());
        assertSame(expected, run.getActiveBonuses().get(0));
    }

    @Test
    void clickOutsideTheCardsDoesNothing() {
        bus.publish(new CampClearedEvent(1, 3));

        overlay.handlePointer(5, 5, true);

        assertTrue(overlay.isOpen());
        assertTrue(run.getActiveBonuses().isEmpty());
    }

    @Test
    void cardsAreCenteredSideBySide() {
        Rectangle first = overlay.getCardBounds(0);
        Rectangle last = overlay.getCardBounds(2);

        assertEquals(1280 - (last.x + last.width), first.x, 0.01f);
        assertTrue(overlay.getCardBounds(1).x > first.x + first.width);
    }

    @Test
    void secondCampClearedWhileOpenWaitsForTheFirstChoice() {
        bus.publish(new CampClearedEvent(1, 3));
        bus.publish(new CampClearedEvent(2, 3));

        overlay.confirm();
        assertTrue(overlay.isOpen());

        overlay.confirm();
        assertFalse(overlay.isOpen());
        assertEquals(2, run.getActiveBonuses().size());
    }

    @Test
    void takenBonusesAreListed() {
        assertEquals("Bonus deja pris : aucun", overlay.getTakenText());

        bus.publish(new CampClearedEvent(1, 3));
        Bonus chosen = overlay.confirm();

        assertEquals("Bonus deja pris : " + chosen.getName(), overlay.getTakenText());
    }
}
