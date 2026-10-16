package com.hallowedblades.input;

import com.badlogic.gdx.controllers.Controller;
import com.badlogic.gdx.controllers.ControllerMapping;
import com.badlogic.gdx.controllers.Controllers;

/**
 * Gamepad read with the gdx-controllers library. Works with every gamepad SDL knows (Xbox,
 * PlayStation, Switch Pro, generic ones): {@link Controller#getMapping()} gives the button and
 * axis numbers in a standard layout, so this class never deals with a brand. It follows the last
 * gamepad used ({@link Controllers#getCurrent()}), so a gamepad can be plugged in during the game.
 */
public class GdxGamepad implements Gamepad {

    /** Axis numbers of the triggers on desktop (SDL), used when the triggers are not buttons. */
    private static final int LEFT_TRIGGER_AXIS = 4;
    private static final int RIGHT_TRIGGER_AXIS = 5;
    private static final float TRIGGER_THRESHOLD = 0.5f;

    /** Creates a gamepad that reads the current LibGDX controller. */
    public GdxGamepad() {
    }

    @Override
    public boolean isConnected() {
        Controller controller = Controllers.getCurrent();
        return controller != null && controller.isConnected();
    }

    @Override
    public boolean isPressed(GamepadButton button) {
        Controller controller = Controllers.getCurrent();
        if (controller == null) {
            return false;
        }
        ControllerMapping mapping = controller.getMapping();
        return switch (button) {
            case A -> pressed(controller, mapping.buttonA);
            case B -> pressed(controller, mapping.buttonB);
            case X -> pressed(controller, mapping.buttonX);
            case Y -> pressed(controller, mapping.buttonY);
            case START -> pressed(controller, mapping.buttonStart);
            case BACK -> pressed(controller, mapping.buttonBack);
            case LEFT_BUMPER -> pressed(controller, mapping.buttonL1);
            case RIGHT_BUMPER -> pressed(controller, mapping.buttonR1);
            case LEFT_TRIGGER -> pressed(controller, mapping.buttonL2) || trigger(controller, LEFT_TRIGGER_AXIS);
            case RIGHT_TRIGGER -> pressed(controller, mapping.buttonR2) || trigger(controller, RIGHT_TRIGGER_AXIS);
            case DPAD_UP -> pressed(controller, mapping.buttonDpadUp);
            case DPAD_DOWN -> pressed(controller, mapping.buttonDpadDown);
            case DPAD_LEFT -> pressed(controller, mapping.buttonDpadLeft);
            case DPAD_RIGHT -> pressed(controller, mapping.buttonDpadRight);
        };
    }

    @Override
    public float getAxis(GamepadAxis axis) {
        Controller controller = Controllers.getCurrent();
        if (controller == null) {
            return 0f;
        }
        ControllerMapping mapping = controller.getMapping();
        int code = switch (axis) {
            case LEFT_X -> mapping.axisLeftX;
            case LEFT_Y -> mapping.axisLeftY;
            case RIGHT_X -> mapping.axisRightX;
            case RIGHT_Y -> mapping.axisRightY;
        };
        return code == ControllerMapping.UNDEFINED ? 0f : controller.getAxis(code);
    }

    private static boolean pressed(Controller controller, int code) {
        return code != ControllerMapping.UNDEFINED && controller.getButton(code);
    }

    private static boolean trigger(Controller controller, int axis) {
        return controller.getAxisCount() > axis && controller.getAxis(axis) > TRIGGER_THRESHOLD;
    }
}
