package com.hallowedblades;

import com.badlogic.gdx.Game;
import com.hallowedblades.engine.GameStateManager;
import com.hallowedblades.engine.ScreenType;
import com.hallowedblades.events.EventBus;
import com.hallowedblades.screens.GameScreen;
import com.hallowedblades.screens.MainMenuScreen;
import com.hallowedblades.settings.Settings;

/**
 * Entry point shared by all platforms. Owns the objects that live as long as the application:
 * settings, event bus and screen manager. Screens receive this object to reach them.
 */
public class HallowedBlades extends Game {

    private Settings settings;
    private EventBus eventBus;
    private GameStateManager screens;

    @Override
    public void create() {
        settings = new Settings();
        eventBus = new EventBus();
        screens = new GameStateManager(this);

        // Uncomment your line when your screen exists (one line each = no merge conflict).
        screens.register(ScreenType.MAIN_MENU, () -> new MainMenuScreen(this));
        // screens.register(ScreenType.CLASS_SELECT, () -> new ClassSelectScreen(this));
        // screens.register(ScreenType.OPTIONS, () -> new OptionsScreen(this));
        screens.register(ScreenType.GAME, GameScreen::new);
        // screens.register(ScreenType.END, () -> new EndScreen(this));
        screens.goTo(ScreenType.MAIN_MENU);
    }

    /** @return the options of the game */
    public Settings getSettings() {
        return settings;
    }

    /** @return the event bus of the game */
    public EventBus getEventBus() {
        return eventBus;
    }

    /** @return the screen manager */
    public GameStateManager getScreens() {
        return screens;
    }
}