package com.hallowedblades.engine;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Screen;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Switches between the screens of the game.
 *
 * <p>Each screen is registered once with a constructor, then any code changes screen with
 * {@code goTo(ScreenType.X)} without knowing the screen classes.</p>
 */
public class GameStateManager {

    private final Game game;
    private final Map<ScreenType, Supplier<Screen>> factories = new EnumMap<>(ScreenType.class);
    private ScreenType current;

    /**
     * Creates the manager.
     *
     * @param game LibGDX game whose screen is changed
     */
    public GameStateManager(Game game) {
        this.game = game;
    }

    /**
     * Registers how to build a screen.
     *
     * @param type    screen type
     * @param factory creates a new instance of the screen
     */
    public void register(ScreenType type, Supplier<Screen> factory) {
        factories.put(type, factory);
    }

    /**
     * Shows a new instance of a screen and disposes the previous one.
     *
     * @param type screen to show
     * @throws IllegalStateException if no screen was registered for this type
     */
    public void goTo(ScreenType type) {
        Supplier<Screen> factory = factories.get(type);
        if (factory == null) {
            throw new IllegalStateException("No screen registered for " + type);
        }
        Screen previous = game.getScreen();
        game.setScreen(factory.get());
        if (previous != null) {
            previous.dispose();
        }
        current = type;
    }

    /**
     * Tells if a screen can be shown.
     *
     * @param type screen to check
     * @return true if a screen was registered for this type (used to grey out a menu button)
     */
    public boolean isRegistered(ScreenType type) {
        return factories.containsKey(type);
    }

    /**
     * Returns the screen currently shown, or null before the first {@link #goTo(ScreenType)}.
     *
     * @return the screen currently shown, or null before the first {@link #goTo(ScreenType)}
     */
    public ScreenType getCurrent() {
        return current;
    }
}
