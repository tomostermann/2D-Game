package com.hallowedblades.input;

import com.badlogic.gdx.Input;

import java.lang.reflect.Proxy;
import java.util.HashSet;
import java.util.Set;

/**
 * Fake keyboard and mouse for tests: keys and buttons are pressed by hand, no window needed.
 * {@link #asInput()} returns a LibGDX {@link Input} that answers from this state.
 */
final class FakeInput {

    private final Set<Integer> keys = new HashSet<>();
    private final Set<Integer> buttons = new HashSet<>();
    private int mouseX;
    private int mouseY;

    void press(int keyCode) {
        keys.add(keyCode);
    }

    void release(int keyCode) {
        keys.remove(keyCode);
    }

    void pressButton(int button) {
        buttons.add(button);
    }

    void moveMouse(int x, int y) {
        mouseX = x;
        mouseY = y;
    }

    Input asInput() {
        return (Input) Proxy.newProxyInstance(Input.class.getClassLoader(), new Class<?>[]{Input.class},
            (proxy, method, args) -> switch (method.getName()) {
                case "isKeyPressed" -> keys.contains((Integer) args[0]);
                case "isButtonPressed" -> buttons.contains((Integer) args[0]);
                case "getX" -> mouseX;
                case "getY" -> mouseY;
                default -> throw new UnsupportedOperationException(method.getName());
            });
    }
}
