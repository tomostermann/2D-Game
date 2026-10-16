package com.hallowedblades;

import com.badlogic.gdx.Game;
import com.hallowedblades.engine.GameStateManager;
import com.hallowedblades.engine.ScreenType;
import com.hallowedblades.entities.player.PlayerClass;
import com.hallowedblades.events.EventBus;
import com.hallowedblades.screens.ClassSelectScreen;
import com.hallowedblades.screens.EndScreen;
import com.hallowedblades.screens.GameScreen;
import com.hallowedblades.screens.MainMenuScreen;
import com.hallowedblades.screens.OptionsScreen;
import com.hallowedblades.settings.Settings;
import com.hallowedblades.world.RunResult;

/**
 * Entry point shared by all platforms. Owns the objects that live as long as the application:
 * settings, event bus and screen manager. Screens receive this object to reach them.
 */
public class HallowedBlades extends Game {

    private Settings settings;
    private EventBus eventBus;
    private GameStateManager screens;
    private PlayerClass selectedClass = PlayerClass.WARRIOR;
    private RunResult lastResult;

    @Override
    public void create() {
        settings = new Settings();
        settings.load();
        eventBus = new EventBus();
        screens = new GameStateManager(this);

        // Uncomment your line when your screen exists (one line each = no merge conflict).
        screens.register(ScreenType.MAIN_MENU, () -> new MainMenuScreen(this));
        screens.register(ScreenType.CLASS_SELECT, () -> new ClassSelectScreen(this));
        screens.register(ScreenType.OPTIONS, () -> new OptionsScreen(this));
        screens.register(ScreenType.GAME, () -> new GameScreen(selectedClass));
        screens.register(ScreenType.END, () -> new EndScreen(this));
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

    /** @return class chosen on the class choice screen, used when the game starts */
    public PlayerClass getSelectedClass() {
        return selectedClass;
    }

    /**
     * @param selectedClass class chosen by the player
     */
    public void setSelectedClass(PlayerClass selectedClass) {
        this.selectedClass = selectedClass;
    }

    /** @return summary of the last finished run, shown by the end screen */
    public RunResult getLastResult() {
        return lastResult;
    }

    /**
     * @param lastResult summary of the run that just ended
     */
    public void setLastResult(RunResult lastResult) {
        this.lastResult = lastResult;
    }
}