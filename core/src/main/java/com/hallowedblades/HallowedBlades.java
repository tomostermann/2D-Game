package com.hallowedblades;

import com.badlogic.gdx.Game;

/** {@link com.badlogic.gdx.ApplicationListener} implementation shared by all platforms. */
public class HallowedBlades extends Game {
    @Override
    public void create() {
        setScreen(new FirstScreen());
    }
}