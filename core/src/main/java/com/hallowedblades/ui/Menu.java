package com.hallowedblades.ui;

import com.badlogic.gdx.math.Rectangle;
import com.hallowedblades.input.GameAction;
import com.hallowedblades.input.InputController;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.BooleanSupplier;

/**
 * Vertical list of buttons shared by every menu (main menu, pause, class choice, end screen).
 *
 * <p>Each button holds the action to run as a {@link Runnable}: the menu only
 * knows "run the action of the selected button", never what it does. Navigation: up / down
 * actions and confirm (keyboard or gamepad through {@link InputController}), or the mouse
 * (hover then click). A button can be disabled, for example "Options" while that screen does not
 * exist. No drawing here, see {@link MenuRenderer}, so the menu is tested without a window.</p>
 */
public class Menu {

    /** Creates an empty menu. */
    public Menu() {
    }

    /** One button of the menu. */
    public static final class Item {
        private final String label;
        private final Runnable action;
        private final BooleanSupplier enabled;
        private final Rectangle bounds = new Rectangle();

        private Item(String label, Runnable action, BooleanSupplier enabled) {
            this.label = label;
            this.action = action;
            this.enabled = enabled;
        }

        /**
         * Returns the text of the button.
         *
         * @return text of the button
         */
        public String getLabel() {
            return label;
        }

        /**
         * Returns true if the button can be used.
         *
         * @return true if the button can be used
         */
        public boolean isEnabled() {
            return enabled.getAsBoolean();
        }

        /**
         * Returns the position and size of the button, set by {@link Menu#layout}.
         *
         * @return position and size of the button, set by {@link Menu#layout}
         */
        public Rectangle getBounds() {
            return bounds;
        }
    }

    private final List<Item> items = new ArrayList<>();
    private int selected;
    private Runnable backAction;

    /**
     * Adds a button that is always enabled.
     *
     * @param label  text of the button
     * @param action what the button does
     * @return this menu, to chain the calls
     */
    public Menu add(String label, Runnable action) {
        return add(label, action, () -> true);
    }

    /**
     * Adds a button that can be disabled.
     *
     * @param label   text of the button
     * @param action  what the button does
     * @param enabled tells whether the button can be used now
     * @return this menu, to chain the calls
     */
    public Menu add(String label, Runnable action, BooleanSupplier enabled) {
        items.add(new Item(label, action, enabled));
        if (!items.get(selected).isEnabled()) {
            selected = items.size() - 1;
        }
        return this;
    }

    /**
     * Sets what the back action (Escape / B) does, for example going back to the main menu.
     *
     * @param action action run on back, null for nothing
     * @return this menu, to chain the calls
     */
    public Menu onBack(Runnable action) {
        this.backAction = action;
        return this;
    }

    /**
     * Returns the buttons, top to bottom.
     *
     * @return the buttons, top to bottom
     */
    public List<Item> getItems() {
        return Collections.unmodifiableList(items);
    }

    /**
     * Returns the index of the highlighted button.
     *
     * @return index of the highlighted button
     */
    public int getSelectedIndex() {
        return selected;
    }

    /**
     * Highlights a button. Ignored if the index is wrong or the button disabled.
     *
     * @param index index of the button
     */
    public void select(int index) {
        if (index >= 0 && index < items.size() && items.get(index).isEnabled()) {
            selected = index;
        }
    }

    /** Highlights the next enabled button below (wraps around). */
    public void selectNext() {
        move(1);
    }

    /** Highlights the next enabled button above (wraps around). */
    public void selectPrevious() {
        move(-1);
    }

    private void move(int step) {
        for (int i = 1; i <= items.size(); i++) {
            int index = Math.floorMod(selected + i * step, items.size());
            if (items.get(index).isEnabled()) {
                selected = index;
                return;
            }
        }
    }

    /** Runs the action of the highlighted button, if it is enabled. */
    public void confirm() {
        if (!items.isEmpty() && items.get(selected).isEnabled()) {
            items.get(selected).action.run();
        }
    }

    /**
     * Reads the up / down (or left / right), confirm and back actions (keyboard or gamepad).
     *
     * @param input input of the player
     */
    public void handleInput(InputController input) {
        if (input.isJustPressed(GameAction.MOVE_UP) || input.isJustPressed(GameAction.MOVE_LEFT)) {
            selectPrevious();
        }
        if (input.isJustPressed(GameAction.MOVE_DOWN) || input.isJustPressed(GameAction.MOVE_RIGHT)) {
            selectNext();
        }
        if (backAction != null && input.isJustPressed(GameAction.BACK)) {
            backAction.run();
            return;
        }
        if (input.isJustPressed(GameAction.CONFIRM)) {
            confirm();
        }
    }

    /**
     * Mouse in menu coordinates (origin bottom left): hovering a button highlights it, clicking
     * it runs it.
     *
     * @param x       pointer x
     * @param y       pointer y
     * @param clicked true if the button was just pressed
     */
    public void handlePointer(float x, float y, boolean clicked) {
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).bounds.contains(x, y) && items.get(i).isEnabled()) {
                selected = i;
                if (clicked) {
                    confirm();
                }
                return;
            }
        }
    }

    /**
     * Places the buttons side by side, centered on {@code centerX}.
     *
     * @param centerX horizontal center of the row
     * @param bottomY bottom of the buttons
     * @param width   width of a button
     * @param height  height of a button
     * @param gap     space between two buttons
     */
    public void layoutRow(float centerX, float bottomY, float width, float height, float gap) {
        float total = items.size() * width + (items.size() - 1) * gap;
        float x = centerX - total / 2f;
        for (int i = 0; i < items.size(); i++) {
            items.get(i).bounds.set(x + i * (width + gap), bottomY, width, height);
        }
    }

    /**
     * Places the buttons one under the other, centered on {@code centerX}.
     *
     * @param centerX horizontal center of the buttons
     * @param topY    top of the first button
     * @param width   width of a button
     * @param height  height of a button
     * @param gap     space between two buttons
     */
    public void layout(float centerX, float topY, float width, float height, float gap) {
        for (int i = 0; i < items.size(); i++) {
            items.get(i).bounds.set(centerX - width / 2f, topY - height - i * (height + gap), width, height);
        }
    }
}
