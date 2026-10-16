package com.hallowedblades.screens;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.ScreenAdapter;
import com.hallowedblades.engine.GameStateManager;
import com.hallowedblades.engine.ScreenType;
import com.hallowedblades.entities.player.PlayerClass;
import com.hallowedblades.ui.Menu;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ClassSelectScreenTest {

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
    private final List<PlayerClass> chosen = new ArrayList<>();
    private Menu menu;

    @BeforeEach
    void setUp() {
        screens = new GameStateManager(new TestGame());
        screens.register(ScreenType.GAME, ScreenAdapter::new);
        screens.register(ScreenType.MAIN_MENU, ScreenAdapter::new);
        menu = ClassSelectScreen.createMenu(screens, chosen::add);
    }

    @Test
    void oneCardPerClass() {
        assertEquals(PlayerClass.values().length, menu.getItems().size());
        assertEquals("Guerrier", menu.getItems().get(0).getLabel());
        assertEquals("Assassin", menu.getItems().get(1).getLabel());
    }

    @Test
    void choosingTheWarriorStartsTheGameAsWarrior() {
        menu.confirm();

        assertEquals(List.of(PlayerClass.WARRIOR), chosen);
        assertEquals(ScreenType.GAME, screens.getCurrent());
    }

    @Test
    void choosingTheAssassinStartsTheGameAsAssassin() {
        menu.selectNext();
        menu.confirm();

        assertEquals(List.of(PlayerClass.ASSASSIN), chosen);
        assertEquals(ScreenType.GAME, screens.getCurrent());
    }
}
