package com.hallowedblades.input;

import com.badlogic.gdx.math.Vector2;

import java.util.EnumMap;
import java.util.Map;

/**
 * Gamepad controls (Strategy pattern, like {@link KeyboardMouseController}):
 * left stick or d-pad to move, right stick to aim (or the walking direction when it is released),
 * RT (R2) or X (Square) to attack, LB / RB (L1 /
 * R1) for the skills, Start to pause, A (Cross) to confirm and B (Circle) to go back.
 *
 * <p>The gamepad is read once per frame and compared with the previous frame, which gives
 * {@link #isJustPressed(GameAction)}. A dead zone ignores the small moves of a worn stick.</p>
 */
public class GamepadController implements InputController {

    /** Stick moves under this value are ignored. */
    public static final float DEAD_ZONE = 0.25f;
    /** Stick position counted as a direction press in the menus. */
    public static final float MENU_THRESHOLD = 0.5f;

    private final Gamepad gamepad;
    private final Map<GameAction, Boolean> current = new EnumMap<>(GameAction.class);
    private final Map<GameAction, Boolean> previous = new EnumMap<>(GameAction.class);
    private final Vector2 move = new Vector2();
    private final Vector2 aim = new Vector2();
    private final Vector2 lastAim = new Vector2(1, 0);
    private boolean started;
    private boolean active;

    /**
     * Creates the Gamepad controller.
     *
     * @param gamepad gamepad to read
     */
    public GamepadController(Gamepad gamepad) {
        this.gamepad = gamepad;
        for (GameAction action : GameAction.values()) {
            current.put(action, false);
            previous.put(action, false);
        }
    }

    @Override
    public void update() {
        boolean connected = gamepad.isConnected();
        readStick(move, connected, GamepadAxis.LEFT_X, GamepadAxis.LEFT_Y);
        readStick(aim, connected, GamepadAxis.RIGHT_X, GamepadAxis.RIGHT_Y);
        if (connected) {
            addDpad();
        }
        if (move.len2() > 1f) {
            move.nor();
        }
        if (!aim.isZero()) {
            lastAim.set(aim).nor();
        } else if (!move.isZero()) {
            lastAim.set(move).nor();
        }
        active = !move.isZero() || !aim.isZero();
        for (GameAction action : GameAction.values()) {
            boolean pressed = connected && read(action);
            active |= pressed;
            previous.put(action, started ? current.get(action) : pressed);
            current.put(action, pressed);
        }
        started = true;
    }

    private void readStick(Vector2 stick, boolean connected, GamepadAxis xAxis, GamepadAxis yAxis) {
        if (!connected) {
            stick.setZero();
            return;
        }
        stick.set(gamepad.getAxis(xAxis), 0f - gamepad.getAxis(yAxis));
        if (stick.len() < DEAD_ZONE) {
            stick.setZero();
        }
    }

    private void addDpad() {
        if (gamepad.isPressed(GamepadButton.DPAD_UP)) {
            move.y += 1f;
        }
        if (gamepad.isPressed(GamepadButton.DPAD_DOWN)) {
            move.y -= 1f;
        }
        if (gamepad.isPressed(GamepadButton.DPAD_LEFT)) {
            move.x -= 1f;
        }
        if (gamepad.isPressed(GamepadButton.DPAD_RIGHT)) {
            move.x += 1f;
        }
    }

    private boolean read(GameAction action) {
        return switch (action) {
            case MOVE_UP -> move.y > MENU_THRESHOLD;
            case MOVE_DOWN -> move.y < -MENU_THRESHOLD;
            case MOVE_LEFT -> move.x < -MENU_THRESHOLD;
            case MOVE_RIGHT -> move.x > MENU_THRESHOLD;
            case ATTACK -> gamepad.isPressed(GamepadButton.RIGHT_TRIGGER) || gamepad.isPressed(GamepadButton.X);
            case SKILL_PRIMARY -> gamepad.isPressed(GamepadButton.LEFT_BUMPER);
            case SKILL_SECONDARY -> gamepad.isPressed(GamepadButton.RIGHT_BUMPER);
            case PAUSE -> gamepad.isPressed(GamepadButton.START);
            case CONFIRM -> gamepad.isPressed(GamepadButton.A);
            case BACK -> gamepad.isPressed(GamepadButton.B);
            case DEBUG_KILL_BOSS, DEBUG_DIE -> false;
        };
    }

    @Override
    public Vector2 getMoveDirection() {
        return new Vector2(move);
    }

    /**
     * Aims with the right stick. When it is released, the player aims where he walks, and the
     * last direction is kept when he stops.
     *
     * @param playerPosition not used: the stick gives a direction, not a point
     * @return unit vector of the aim
     */
    @Override
    public Vector2 getAimDirection(Vector2 playerPosition) {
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

    /**
     * Returns true if a stick or a button was used during the last update.
     *
     * @return true if a stick or a button was used during the last update
     */
    public boolean hasActivity() {
        return active;
    }

    /**
     * Returns true if the right stick is pushed during the last update.
     *
     * @return true if the right stick is pushed during the last update
     */
    public boolean isAiming() {
        return !aim.isZero();
    }
}
