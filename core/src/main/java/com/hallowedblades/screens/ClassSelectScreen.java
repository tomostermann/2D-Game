package com.hallowedblades.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.hallowedblades.HallowedBlades;
import com.hallowedblades.engine.GameStateManager;
import com.hallowedblades.engine.ScreenType;
import com.hallowedblades.entities.player.PlayerClass;
import com.hallowedblades.input.AutoInputController;
import com.hallowedblades.ui.ClassDescription;
import com.hallowedblades.ui.Menu;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Class choice before a run: one card per class with its stats and skills, read from the code
 * ({@link ClassDescription}). Choosing a card stores the class in the game and starts it; Escape
 * goes back to the main menu.
 */
public class ClassSelectScreen extends ScreenAdapter {

    /** Width of a class card. */
    public static final float CARD_WIDTH = 240f;
    /** Height of a class card. */
    public static final float CARD_HEIGHT = 260f;
    /** Space between the two cards. */
    public static final float CARD_GAP = 40f;

    private static final Color CARD = new Color(0.16f, 0.12f, 0.22f, 1f);
    private static final Color SELECTED = new Color(1f, 0.55f, 0.1f, 1f);
    private static final Color BORDER = new Color(0.35f, 0.3f, 0.45f, 1f);

    private final HallowedBlades game;
    private final Menu menu;
    private final List<List<String>> descriptions = new ArrayList<>();
    private final ScreenViewport viewport = new ScreenViewport();
    private SpriteBatch batch;
    private ShapeRenderer shapes;
    private BitmapFont font;
    private BitmapFont titleFont;
    private AutoInputController input;
    private boolean disposed;

    /**
     * Creates the Class select screen.
     *
     * @param game the game, which keeps the chosen class and the screen manager
     */
    public ClassSelectScreen(HallowedBlades game) {
        this.game = game;
        this.menu = createMenu(game.getScreens(), game::setSelectedClass);
        for (PlayerClass playerClass : PlayerClass.values()) {
            descriptions.add(ClassDescription.lines(playerClass));
        }
    }

    /**
     * Builds one card per class. Kept apart from the drawing so it can be tested.
     *
     * @param screens screen manager
     * @param chooser receives the chosen class before the game starts
     * @return the menu of the classes, Escape going back to the main menu
     */
    public static Menu createMenu(GameStateManager screens, Consumer<PlayerClass> chooser) {
        Menu menu = new Menu();
        for (PlayerClass playerClass : PlayerClass.values()) {
            menu.add(playerClass.getDisplayName(), () -> {
                chooser.accept(playerClass);
                screens.goTo(ScreenType.GAME);
            });
        }
        return menu.onBack(() -> screens.goTo(ScreenType.MAIN_MENU));
    }

    @Override
    public void show() {
        batch = new SpriteBatch();
        shapes = new ShapeRenderer();
        font = new BitmapFont();
        font.getData().setScale(1.3f);
        titleFont = new BitmapFont();
        titleFont.getData().setScale(2.5f);
        input = AutoInputController.create(game.getSettings(), viewport);
    }

    @Override
    public void render(float delta) {
        input.update();
        menu.handleInput(input);
        if (!disposed) {
            Vector2 mouse = viewport.unproject(new Vector2(Gdx.input.getX(), Gdx.input.getY()));
            menu.handlePointer(mouse.x, mouse.y, Gdx.input.isButtonJustPressed(Input.Buttons.LEFT));
        }
        if (disposed) {
            return;
        }

        ScreenUtils.clear(0.06f, 0.04f, 0.09f, 1f);
        viewport.apply();
        float width = viewport.getWorldWidth();
        float height = viewport.getWorldHeight();
        List<Menu.Item> items = menu.getItems();

        Gdx.gl.glEnable(GL20.GL_BLEND);
        shapes.setProjectionMatrix(viewport.getCamera().combined);
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        for (int i = 0; i < items.size(); i++) {
            Rectangle card = items.get(i).getBounds();
            shapes.setColor(i == menu.getSelectedIndex() ? SELECTED : BORDER);
            shapes.rect(card.x - 3f, card.y - 3f, card.width + 6f, card.height + 6f);
            shapes.setColor(CARD);
            shapes.rect(card.x, card.y, card.width, card.height);
        }
        shapes.end();

        batch.setProjectionMatrix(viewport.getCamera().combined);
        batch.begin();
        titleFont.setColor(1f, 0.55f, 0.1f, 1f);
        titleFont.draw(batch, "Choisis ta classe", 0, height * 0.88f, width, Align.center, false);
        for (int i = 0; i < items.size(); i++) {
            Rectangle card = items.get(i).getBounds();
            font.setColor(i == menu.getSelectedIndex() ? SELECTED : Color.WHITE);
            font.draw(batch, items.get(i).getLabel(), card.x, card.y + card.height - 16f, card.width,
                Align.center, false);
            font.setColor(Color.WHITE);
            float y = card.y + card.height - 60f;
            for (String line : descriptions.get(i)) {
                font.draw(batch, line, card.x + 24f, y);
                y -= 26f;
            }
        }
        font.setColor(Color.LIGHT_GRAY);
        font.draw(batch, "Q / D ou souris pour choisir, Entree ou clic pour jouer, Echap pour revenir", 0, 40f,
            width, Align.center, false);
        batch.end();
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
        menu.layoutRow(viewport.getWorldWidth() / 2f, (viewport.getWorldHeight() - CARD_HEIGHT) / 2f - 20f,
            CARD_WIDTH, CARD_HEIGHT, CARD_GAP);
    }

    @Override
    public void dispose() {
        disposed = true;
        if (batch != null) {
            batch.dispose();
            shapes.dispose();
            font.dispose();
            titleFont.dispose();
        }
    }
}
