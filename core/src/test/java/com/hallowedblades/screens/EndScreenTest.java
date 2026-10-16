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

class EndScreenTest {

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
    private Menu menu;

    @BeforeEach
    void setUp() {
        screens = new GameStateManager(new TestGame());
        screens.register(ScreenType.GAME, ScreenAdapter::new);
        screens.register(ScreenType.MAIN_MENU, ScreenAdapter::new);
        menu = EndScreen.createMenu(screens);
    }

    @Test
    void hasReplayAndMainMenu() {
        assertEquals("Rejouer", menu.getItems().get(0).getLabel());
        assertEquals("Menu principal", menu.getItems().get(1).getLabel());
    }

    @Test
    void replayStartsANewGame() {
        menu.confirm();

        assertEquals(ScreenType.GAME, screens.getCurrent());
    }

    @Test
    void mainMenuGoesBackToTheMenu() {
        menu.selectNext();
        menu.confirm();

        assertEquals(ScreenType.MAIN_MENU, screens.getCurrent());
    }
}
