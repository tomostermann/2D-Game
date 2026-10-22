package com.hallowedblades.debug;

import com.badlogic.gdx.Game;

/**
 * Application that only shows the {@link SandboxScreen}. Started by {@code ./gradlew sandbox},
 * independently from the real game.
 */
public class SandboxGame extends Game {

    /** Creates the sandbox game. */
    public SandboxGame() {
    }

    @Override
    public void create() {
        setScreen(new SandboxScreen());
    }

    @Override
    public void dispose() {
        super.dispose();
        if (getScreen() != null) {
            getScreen().dispose();
        }
    }
}
