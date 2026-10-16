package com.hallowedblades.screens;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.ScreenAdapter;
import com.hallowedblades.engine.GameStateManager;
import com.hallowedblades.engine.ScreenType;
import com.hallowedblades.ui.Menu;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MainMenuScreenTest {

    private static final class TestGame extends Game {
        @Override
        public void create() {
        }

        @Override
        public void setScreen(Screen screen) {
            this.screen = screen;
        }
    }

    private GameStateManager screens;

    @BeforeEach
    void setUp() {
        screens = new GameStateManager(new TestGame());
        screens.register(ScreenType.GAME, ScreenAdapter::new);
    }

    @Test
    void menuHasPlayOptionsQuit() {
        Menu menu = MainMenuScreen.createMenu(screens);

        assertEquals("Jouer", menu.getItems().get(0).getLabel());
        assertEquals("Options", menu.getItems().get(1).getLabel());
        assertEquals("Quitter", menu.getItems().get(2).getLabel());
    }

    @Test
    void playStartsTheGameWhileThereIsNoClassChoice() {
        Menu menu = MainMenuScreen.createMenu(screens);

        menu.confirm();

        assertEquals(ScreenType.GAME, screens.getCurrent());
    }

    @Test
    void playOpensTheClassChoiceOnceItExists() {
        screens.register(ScreenType.CLASS_SELECT, ScreenAdapter::new);
        Menu menu = MainMenuScreen.createMenu(screens);

        menu.confirm();

        assertEquals(ScreenType.CLASS_SELECT, screens.getCurrent());
    }

    @Test
    void optionsIsGreyedUntilTheOptionsScreenExists() {
        Menu menu = MainMenuScreen.createMenu(screens);
        assertFalse(menu.getItems().get(1).isEnabled());

        screens.register(ScreenType.OPTIONS, ScreenAdapter::new);
        assertTrue(menu.getItems().get(1).isEnabled());

        menu.select(1);
        menu.confirm();
        assertEquals(ScreenType.OPTIONS, screens.getCurrent());
    }
}
