package com.hallowedblades.entities.player;

import com.badlogic.gdx.math.Vector2;
import com.hallowedblades.input.GameAction;
import com.hallowedblades.input.InputController;

import java.util.EnumSet;
import java.util.Set;

/**
 * Input controller driven by the test: the movement and the aim are set by hand.
 */
final class ScriptedInput implements InputController {

    final Vector2 move = new Vector2();
    final Vector2 aim = new Vector2(1, 0);
    final Set<GameAction> pressed = EnumSet.noneOf(GameAction.class);

    @Override
    public void update() {
        // Nothing to read.
    }

    @Override
    public Vector2 getMoveDirection() {
        return new Vector2(move);
    }

    @Override
    public Vector2 getAimDirection(Vector2 playerPosition) {
        return new Vector2(aim);
    }

    @Override
    public boolean isPressed(GameAction action) {
        return pressed.contains(action);
    }

    @Override
    public boolean isJustPressed(GameAction action) {
        return pressed.contains(action);
    }
}
