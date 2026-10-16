package com.hallowedblades.engine;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.ScreenAdapter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameStateManagerTest {

    /** Screen that remembers if it was disposed. */
    private static final class TestScreen extends ScreenAdapter {
        boolean disposed;

        @Override
        public void dispose() {
            disposed = true;
        }
    }

    /** Game without window: setScreen only stores the screen. */
    private static final class TestGame extends Game {
        @Override
        public void create() {
        }

        @Override
        public void setScreen(Screen screen) {
            this.screen = screen;
        }
    }

    private TestGame game;
    private GameStateManager screens;

    @BeforeEach
    void setUp() {
        game = new TestGame();
        screens = new GameStateManager(game);
        screens.register(ScreenType.MAIN_MENU, TestScreen::new);
        screens.register(ScreenType.GAME, TestScreen::new);
    }

    @Test
    void noScreenAtTheStart() {
        assertNull(screens.getCurrent());
    }

    @Test
    void goToShowsTheRegisteredScreen() {
        screens.goTo(ScreenType.MAIN_MENU);

        assertEquals(ScreenType.MAIN_MENU, screens.getCurrent());
        assertTrue(game.getScreen() instanceof TestScreen);
    }

    @Test
    void changingScreenDisposesThePreviousOne() {
        screens.goTo(ScreenType.MAIN_MENU);
        TestScreen menu = (TestScreen) game.getScreen();

        screens.goTo(ScreenType.GAME);

        assertTrue(menu.disposed);
        assertNotSame(menu, game.getScreen());
        assertFalse(((TestScreen) game.getScreen()).disposed);
        assertEquals(ScreenType.GAME, screens.getCurrent());
    }

    @Test
    void eachVisitCreatesANewScreen() {
        screens.goTo(ScreenType.GAME);
        Screen first = game.getScreen();
        screens.goTo(ScreenType.GAME);

        assertNotSame(first, game.getScreen());
    }

    @Test
    void unknownScreenIsRefused() {
        IllegalStateException error = assertThrows(IllegalStateException.class,
            () -> screens.goTo(ScreenType.OPTIONS));

        assertTrue(error.getMessage().contains("OPTIONS"));
        assertSame(null, screens.getCurrent());
    }

    @Test
    void knowsWhichScreensAreRegistered() {
        assertTrue(screens.isRegistered(ScreenType.GAME));
        assertFalse(screens.isRegistered(ScreenType.OPTIONS));
    }

    @Test
    void everyScreenTypeHasAName() {
        for (ScreenType type : ScreenType.values()) {
            assertEquals(type, ScreenType.valueOf(type.name()));
        }
    }
}
