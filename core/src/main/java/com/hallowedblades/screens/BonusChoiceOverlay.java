package com.hallowedblades.screens;

import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.hallowedblades.bonus.Bonus;
import com.hallowedblades.bonus.BonusFactory;
import com.hallowedblades.bonus.RunState;
import com.hallowedblades.events.CampClearedEvent;
import com.hallowedblades.events.EventBus;
import com.hallowedblades.input.GameAction;
import com.hallowedblades.input.InputController;

import java.util.ArrayList;
import java.util.List;

/**
 * Bonus choice drawn over the game after each camp: 3 cards, the player picks one.
 *
 * <p>It is an overlay and not a screen: changing screen would destroy the game. While it is
 * open, the game screen stops updating the world (the game is paused). It opens by itself when
 * a {@link CampClearedEvent} is published and draws its 3 bonuses from the
 * {@link BonusFactory}. Navigation: left / right actions (keyboard or gamepad) and confirm, or
 * the mouse (hover then click). This class holds the logic and is tested without a window; the
 * drawing is in {@link BonusChoiceRenderer}.</p>
 */
public class BonusChoiceOverlay {

    /** Number of bonuses proposed. */
    public static final int CHOICE_COUNT = 3;
    /** Width of a bonus card. */
    public static final float CARD_WIDTH = 210f;
    /** Height of a bonus card. */
    public static final float CARD_HEIGHT = 150f;
    /** Space between two cards. */
    public static final float CARD_GAP = 24f;

    private final BonusFactory factory;
    private final RunState run;
    private final BonusChoiceRenderer renderer = new BonusChoiceRenderer(this);
    private final List<Rectangle> cards = new ArrayList<>();
    private List<Bonus> choices = List.of();
    private int selected;
    private boolean open;
    private int pending;
    private float width;
    private float height;

    /**
     * Creates the overlay and listens to the cleared camps.
     *
     * @param factory  factory drawing the bonuses
     * @param run      current run, which receives the chosen bonus
     * @param eventBus event bus of the stage
     */
    public BonusChoiceOverlay(BonusFactory factory, RunState run, EventBus eventBus) {
        this.factory = factory;
        this.run = run;
        eventBus.subscribe(CampClearedEvent.class, event -> open());
        layout(1280, 720);
    }

    /** Draws 3 bonuses and shows them. If a choice is already open, the next one waits. */
    public void open() {
        if (open) {
            pending++;
            return;
        }
        choices = factory.rollChoices(CHOICE_COUNT, run.getPlayer());
        selected = 0;
        open = !choices.isEmpty();
    }

    /**
     * Returns true while the player must choose (the game is paused).
     *
     * @return true while the player must choose (the game is paused)
     */
    public boolean isOpen() {
        return open;
    }

    /**
     * Returns the bonuses proposed.
     *
     * @return the bonuses proposed
     */
    public List<Bonus> getChoices() {
        return choices;
    }

    /**
     * Returns the index of the highlighted card.
     *
     * @return index of the highlighted card
     */
    public int getSelectedIndex() {
        return selected;
    }

    /** Highlights the card on the right (wraps around). */
    public void selectNext() {
        selected = (selected + 1) % choices.size();
    }

    /** Highlights the card on the left (wraps around). */
    public void selectPrevious() {
        selected = (selected + choices.size() - 1) % choices.size();
    }

    /**
     * Gives the highlighted bonus to the player and closes the overlay, or opens the next
     * waiting choice.
     *
     * @return the bonus chosen
     */
    public Bonus confirm() {
        Bonus bonus = choices.get(selected);
        run.applyBonus(bonus);
        open = false;
        if (pending > 0) {
            pending--;
            open();
        }
        return bonus;
    }

    /**
     * Reads the keyboard / gamepad actions. Does nothing when closed.
     *
     * @param input input of the player
     */
    public void handleInput(InputController input) {
        if (!open) {
            return;
        }
        if (input.isJustPressed(GameAction.MOVE_LEFT)) {
            selectPrevious();
        }
        if (input.isJustPressed(GameAction.MOVE_RIGHT)) {
            selectNext();
        }
        if (input.isJustPressed(GameAction.CONFIRM)) {
            confirm();
        }
    }

    /**
     * Mouse in screen pixels (origin top left, like {@code Gdx.input.getX/getY}).
     *
     * @param screenX mouse x
     * @param screenY mouse y
     * @param clicked true if the left button was just pressed
     */
    public void handleMouse(int screenX, int screenY, boolean clicked) {
        Vector2 point = renderer.toOverlay(screenX, screenY);
        handlePointer(point.x, point.y, clicked);
    }

    /**
     * Mouse in overlay coordinates (origin bottom left): hovering a card highlights it, clicking
     * it chooses it.
     *
     * @param x       pointer x
     * @param y       pointer y
     * @param clicked true if the button was just pressed
     */
    public void handlePointer(float x, float y, boolean clicked) {
        if (!open) {
            return;
        }
        for (int i = 0; i < choices.size(); i++) {
            if (cards.get(i).contains(x, y)) {
                selected = i;
                if (clicked) {
                    confirm();
                }
                return;
            }
        }
    }

    /**
     * Places the 3 cards in the middle of an area of this size.
     *
     * @param width  width of the area
     * @param height height of the area
     */
    public void layout(float width, float height) {
        this.width = width;
        this.height = height;
        cards.clear();
        float total = CHOICE_COUNT * CARD_WIDTH + (CHOICE_COUNT - 1) * CARD_GAP;
        float x = (width - total) / 2f;
        float y = (height - CARD_HEIGHT) / 2f;
        for (int i = 0; i < CHOICE_COUNT; i++) {
            cards.add(new Rectangle(x + i * (CARD_WIDTH + CARD_GAP), y, CARD_WIDTH, CARD_HEIGHT));
        }
    }

    /**
     * Gives where a bonus card is drawn.
     *
     * @param index index of the card
     * @return position and size of the card
     */
    public Rectangle getCardBounds(int index) {
        return cards.get(index);
    }

    /**
     * Updates the camera to the new window size.
     *
     * @param screenWidth  window width in pixels
     * @param screenHeight window height in pixels
     */
    public void resize(int screenWidth, int screenHeight) {
        renderer.resize(screenWidth, screenHeight);
        layout(screenWidth, screenHeight);
    }

    /**
     * Draws the overlay over the game. Does nothing when closed. The drawing itself is in
     * {@link BonusChoiceRenderer}.
     *
     * @param batch  batch used for the texts
     * @param shapes shape renderer used for the cards
     * @param font   font of the texts
     */
    public void draw(SpriteBatch batch, ShapeRenderer shapes, BitmapFont font) {
        if (open) {
            renderer.draw(batch, shapes, font);
        }
    }

    /**
     * Returns the width of the area used by the overlay.
     *
     * @return width of the area used by the overlay
     */
    public float getWidth() {
        return width;
    }

    /**
     * Returns the height of the area used by the overlay.
     *
     * @return height of the area used by the overlay
     */
    public float getHeight() {
        return height;
    }

    /**
     * Returns the text listing the bonuses already taken during the run.
     *
     * @return text listing the bonuses already taken during the run
     */
    public String getTakenText() {
        List<Bonus> taken = run.getActiveBonuses();
        if (taken.isEmpty()) {
            return "Bonus deja pris : aucun";
        }
        StringBuilder text = new StringBuilder("Bonus deja pris : ");
        for (int i = 0; i < taken.size(); i++) {
            if (i > 0) {
                text.append(", ");
            }
            text.append(taken.get(i).getName());
        }
        return text.toString();
    }
}
