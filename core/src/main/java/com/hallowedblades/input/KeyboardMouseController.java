package com.hallowedblades.input;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.hallowedblades.settings.Settings;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.UnaryOperator;

/**
 * Reads the keyboard and the mouse (ZQSD + mouse by default).
 *
 * <p>The state of every {@link GameAction} is read once per frame in {@link #update()} and
 * compared with the previous frame, which gives {@link #isJustPressed(GameAction)} for keys and
 * mouse buttons alike. Keys are read from {@link Settings} at each update, so a key changed in
 * the options works immediately.</p>
 */
public class KeyboardMouseController implements InputController {

    private final Input input;
    private final Settings settings;
    private final UnaryOperator<Vector2> screenToWorld;
    private final Map<GameAction, Boolean> current = new EnumMap<>(GameAction.class);
    private final Map<GameAction, Boolean> previous = new EnumMap<>(GameAction.class);
    private final Vector2 lastAim = new Vector2(1, 0);
    /**
     * False until the first update. A key already held when the controller is created (Enter that
     * validated the previous screen, for example) is not seen as "just pressed".
     */
    private boolean started;
    private boolean active;
    private int lastMouseX;
    private int lastMouseY;

    /**
     * Creates the controller used in the game.
     *
     * @param settings options holding the key bindings
     * @param viewport viewport of the game camera, used to convert the mouse position to the world
     */
    public KeyboardMouseController(Settings settings, Viewport viewport) {
        this(Gdx.input, settings, viewport::unproject);
    }

    /**
     * Creates a controller with its dependencies given explicitly, mostly for tests.
     *
     * @param input         source of the keyboard and mouse state
     * @param settings      options holding the key bindings
     * @param screenToWorld converts a screen position (pixels, Y down) to world units; may modify
     *                      and return its argument
     */
    public KeyboardMouseController(Input input, Settings settings, UnaryOperator<Vector2> screenToWorld) {
        this.input = input;
        this.settings = settings;
        this.screenToWorld = screenToWorld;
        for (GameAction action : GameAction.values()) {
            current.put(action, false);
            previous.put(action, false);
        }
    }

    @Override
    public void update() {
        int mouseX = input.getX();
        int mouseY = input.getY();
        active = started && (mouseX != lastMouseX || mouseY != lastMouseY);
        lastMouseX = mouseX;
        lastMouseY = mouseY;
        for (GameAction action : GameAction.values()) {
            boolean pressed = readAction(action);
            active |= pressed;
            previous.put(action, started ? current.get(action) : pressed);
            current.put(action, pressed);
        }
        started = true;
    }

    @Override
    public Vector2 getMoveDirection() {
        float x = axis(GameAction.MOVE_RIGHT, GameAction.MOVE_LEFT);
        float y = axis(GameAction.MOVE_UP, GameAction.MOVE_DOWN);
        Vector2 direction = new Vector2(x, y);
        if (direction.len2() > 1f) {
            direction.nor();
        }
        return direction;
    }

    @Override
    public Vector2 getAimDirection(Vector2 playerPosition) {
        Vector2 mouse = screenToWorld.apply(new Vector2(input.getX(), input.getY()));
        Vector2 direction = mouse.sub(playerPosition);
        if (!direction.isZero()) {
            lastAim.set(direction).nor();
        }
        return new Vector2(lastAim);
    }

    @Override
    public boolean isPressed(GameAction action) {
        return current.get(action);
    }

    @Override
    public boolean isJustPressed(GameAction action) {
        return current.get(action) && !previous.get(action);
    }

    private float axis(GameAction positive, GameAction negative) {
        return (isPressed(positive) ? 1f : 0f) - (isPressed(negative) ? 1f : 0f);
    }

    private boolean readAction(GameAction action) {
        boolean pressed = isKeyDown(settings.getKey(action));
        if (action == GameAction.ATTACK) {
            pressed |= input.isButtonPressed(Input.Buttons.LEFT);
        }
        return pressed;
    }

    private boolean isKeyDown(int keyCode) {
        return keyCode != Input.Keys.UNKNOWN && input.isKeyPressed(keyCode);
    }

    /**
     * Returns true if a key or a mouse button was held, or the mouse moved, during the last update.
     *
     * @return true if a key or a mouse button was held, or the mouse moved, during the last update
     */
    public boolean hasActivity() {
        return active;
    }
}
