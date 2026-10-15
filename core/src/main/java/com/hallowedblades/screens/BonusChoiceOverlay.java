package com.hallowedblades.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.hallowedblades.bonus.Bonus;
import com.hallowedblades.bonus.BonusFactory;
import com.hallowedblades.bonus.BonusRarity;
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
 * a {@link CampClearedEvent} is published (Observer pattern) and draws its 3 bonuses from the
 * {@link BonusFactory}. Navigation: left / right actions (keyboard or gamepad) and confirm, or
 * the mouse (hover then click). The logic needs no window and is tested.</p>
 */
public class BonusChoiceOverlay {

    public static final int CHOICE_COUNT = 3;
    public static final float CARD_WIDTH = 210f;
    public static final float CARD_HEIGHT = 150f;
    public static final float CARD_GAP = 24f;

    private static final Color SHADE = new Color(0f, 0f, 0f, 0.7f);
    private static final Color CARD = new Color(0.16f, 0.12f, 0.22f, 1f);
    private static final Color SELECTED = new Color(1f, 0.75f, 0.2f, 1f);
    private static final Color SPECIAL = new Color(0.75f, 0.45f, 1f, 1f);

    private final BonusFactory factory;
    private final RunState run;
    private final ScreenViewport viewport = new ScreenViewport();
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

    /** @return true while the player must choose (the game is paused) */
    public boolean isOpen() {
        return open;
    }

    /** @return the bonuses proposed */
    public List<Bonus> getChoices() {
        return choices;
    }

    /** @return index of the highlighted card */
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
        Vector2 point = viewport.unproject(new Vector2(screenX, screenY));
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
        viewport.update(screenWidth, screenHeight, true);
        layout(viewport.getWorldWidth(), viewport.getWorldHeight());
    }

    /**
     * Draws the overlay over the game. Does nothing when closed.
     *
     * @param batch  batch used for the texts
     * @param shapes shape renderer used for the cards
     * @param font   font of the texts
     */
    public void draw(SpriteBatch batch, ShapeRenderer shapes, BitmapFont font) {
        if (!open) {
            return;
        }
        viewport.apply();
        Gdx.gl.glEnable(GL20.GL_BLEND);
        shapes.setProjectionMatrix(viewport.getCamera().combined);
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        shapes.setColor(SHADE);
        shapes.rect(0, 0, width, height);
        for (int i = 0; i < choices.size(); i++) {
            Rectangle card = cards.get(i);
            shapes.setColor(i == selected ? SELECTED : rarityColor(choices.get(i)));
            shapes.rect(card.x - 3f, card.y - 3f, card.width + 6f, card.height + 6f);
            shapes.setColor(CARD);
            shapes.rect(card.x, card.y, card.width, card.height);
        }
        shapes.end();

        batch.setProjectionMatrix(viewport.getCamera().combined);
        batch.begin();
        float top = cards.get(0).y + CARD_HEIGHT;
        font.setColor(Color.WHITE);
        font.draw(batch, "Camp vaincu ! Choisis un bonus", 0, top + 50f, width, Align.center, false);
        for (int i = 0; i < choices.size(); i++) {
            Bonus bonus = choices.get(i);
            Rectangle card = cards.get(i);
            font.setColor(rarityColor(bonus));
            font.draw(batch, bonus.getRarity() == BonusRarity.SPECIAL ? "SPECIAL" : "STAT",
                card.x, card.y + card.height - 12f, card.width, Align.center, false);
            font.setColor(Color.WHITE);
            font.draw(batch, bonus.getName(), card.x, card.y + card.height - 40f, card.width, Align.center, false);
            font.draw(batch, bonus.getDescription(), card.x + 12f, card.y + card.height - 72f,
                card.width - 24f, Align.center, true);
        }
        font.draw(batch, getTakenText(), 0, cards.get(0).y - 30f, width, Align.center, true);
        font.draw(batch, "Q / D (ou stick) pour choisir, Entree pour valider, ou clic sur une carte",
            0, cards.get(0).y - 60f, width, Align.center, false);
        batch.end();
    }

    /** @return text listing the bonuses already taken during the run */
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

    private static Color rarityColor(Bonus bonus) {
        return bonus.getRarity() == BonusRarity.SPECIAL ? SPECIAL : Color.GRAY;
    }
}
