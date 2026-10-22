package com.hallowedblades.world;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.math.Circle;
import com.badlogic.gdx.math.Intersector;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.hallowedblades.entities.Entity;
import com.hallowedblades.entities.GameCharacter;
import com.hallowedblades.entities.Team;
import com.hallowedblades.entities.effects.StatusEffect;
import com.hallowedblades.entities.effects.StatusEffectType;
import com.hallowedblades.entities.enemies.Enemy;
import com.hallowedblades.entities.player.Player;
import com.hallowedblades.events.CampClearedEvent;
import com.hallowedblades.events.EventBus;
import java.util.ArrayList;
import java.util.List;

/**
 * Stage of a run: the Tiled map, its obstacles, the camps, the boss gate and every entity. It is
 * the {@link GameWorld} of the entities and publishes {@link CampClearedEvent}.
 */
public class GameStage implements GameWorld {

    public static final int[] BUSH_TILES = {873, 893, 894, 895};

    private TiledMap map;
    private Rectangle mapBounds;
    private List<Rectangle> obstacles = new ArrayList<>();
    private List<Rectangle> bushes = new ArrayList<>();
    private Vector2 spawnPoint;

    private EventBus eventBus;
    private Player player;
    private List<Entity> entities = new ArrayList<>();

    private List<Camp> camps = new ArrayList<>();
    private int campsCleared = 0;
    private BossGate bossGate;

    /**
     * Loads a stage from a Tiled map.
     *
     * @param mapPath  path of the map in the assets
     * @param eventBus bus of the game events
     */
    public GameStage(String mapPath, EventBus eventBus) {
        this.eventBus = eventBus;
        map = new TmxMapLoader().load(mapPath);

        int tilesWide = map.getProperties().get("width", Integer.class);
        int tilesHigh = map.getProperties().get("height", Integer.class);
        int tileSize = map.getProperties().get("tilewidth", Integer.class);
        mapBounds = new Rectangle(0, 0, tilesWide * tileSize, tilesHigh * tileSize);

        loadObstacles();
        loadSpawnPoint();
        loadBossGate();
        loadBushes();
    }

    private void loadObstacles() {
        for (MapObject object : map.getLayers().get("collisions").getObjects()) {
            if (object instanceof RectangleMapObject) {
                RectangleMapObject rectangleObject = (RectangleMapObject) object;
                obstacles.add(rectangleObject.getRectangle());
            }}
    }

    private void loadSpawnPoint() {
        MapObject spawn = map.getLayers().get("objets").getObjects().get("spawn");
        if (spawn instanceof RectangleMapObject) {
            Rectangle rect = ((RectangleMapObject) spawn).getRectangle();
            spawnPoint = new Vector2(rect.x, rect.y);
        } else {
            spawnPoint = new Vector2(mapBounds.width / 2, mapBounds.height / 2);
        }
    }

    private void loadBossGate() {
        MapObject gate = map.getLayers().get("objets").getObjects().get("boss_gate");
        Rectangle rect = ((RectangleMapObject) gate).getRectangle();
        bossGate = new BossGate(rect, eventBus);
    }

    private void loadBushes() {
        TiledMapTileLayer decor = (TiledMapTileLayer) map.getLayers().get("decor");
        float size = decor.getTileWidth();
        for (int x = 0; x < decor.getWidth(); x++) {
            for (int y = 0; y < decor.getHeight(); y++) {
                TiledMapTileLayer.Cell cell = decor.getCell(x, y);
                if (cell != null && isBushTile(cell.getTile().getId())) {
                    bushes.add(new Rectangle(x * size, y * size, size, size));
                }
            }
        }
    }

    private boolean isBushTile(int id) {
        for (int bush : BUSH_TILES) {
            if (bush == id) {
                return true;
            }
        }
        return false;
    }

    public boolean isInBush(Vector2 point) {
        for (Rectangle bush : bushes) {
            if (bush.contains(point)) {
                return true;
            }
        }
        return false;
    }

    private void hidePlayerInBush() {
        if (player == null || player.hasEffect(StatusEffectType.INVISIBLE)) {
            return;
        }
        if (isInBush(player.getPosition())) {
            player.applyEffect(new StatusEffect(StatusEffectType.INVISIBLE, 1f, 0.1f));
        }
    }

    /**
     * Adds the player to the stage.
     *
     * @param player the player
     */
    public void setPlayer(Player player) {
        this.player = player;
        addEntity(player);
    }

    /**
     * Updates every entity, removes the dead ones and checks the camps.
     *
     * @param delta time since the last frame, in seconds
     */
    public void update(float delta) {
        for (Entity entity : new ArrayList<>(entities)) {
            entity.update(delta);
            if (entity.isRemoved()) {
                entities.remove(entity);
            }
        }
        hidePlayerInBush();
        checkCamps();
    }

    /**
     * Adds a camp and its enemies to the stage.
     *
     * @param camp camp to add
     */
    public void addCamp(Camp camp) {
        camps.add(camp);
        for (Enemy enemy : camp.getEnemies()) {
            addEntity(enemy);
        }
    }

    private void checkCamps() {
        for (Camp camp : camps) {
            if (camp.justCleared()) {
                campsCleared++;
                eventBus.publish(new CampClearedEvent(campsCleared, camps.size()));
            }
        }
    }

    @Override
    public Player getPlayer() {
        return player;
    }

    @Override
    public void addEntity(Entity entity) {
        entity.setWorld(this);
        entities.add(entity);
    }

    @Override
    public boolean collidesWithMap(Rectangle bounds) {
        if (!mapBounds.contains(bounds)) {
            return true;
        }
        if (bossGate.blocks(bounds)) {
            return true;
        }
        for (Rectangle obstacle : obstacles) {
            if (obstacle.overlaps(bounds)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public List<GameCharacter> findTargetsInArea(Rectangle area, Team targetTeam) {
        List<GameCharacter> targets = new ArrayList<>();
        for (Entity entity : entities) {
            if (isLivingTarget(entity, targetTeam) && entity.getBounds().overlaps(area)) {
                targets.add((GameCharacter) entity);
            }
        }
        return targets;
    }

    @Override
    public List<GameCharacter> findTargetsInRadius(Vector2 center, float radius, Team targetTeam) {
        Circle circle = new Circle(center, radius);
        List<GameCharacter> targets = new ArrayList<>();
        for (Entity entity : entities) {
            if (isLivingTarget(entity, targetTeam) && Intersector.overlaps(circle, entity.getBounds())) {
                targets.add((GameCharacter) entity);
            }
        }
        return targets;
    }

    private boolean isLivingTarget(Entity entity, Team team) {
        if (!(entity instanceof GameCharacter)) {
            return false;
        }
        GameCharacter character = (GameCharacter) entity;
        return character.getTeam() == team && !character.isDead();
    }
    @Override
    public EventBus getEventBus() {
        return eventBus;
    }

    /**
     * Returns the Tiled map.
     *
     * @return the map
     */
    public TiledMap getMap() {
        return map;
    }

    /**
     * Returns the width of the map.
     *
     * @return the width, in world units
     */
    public float getWidth() {
        return mapBounds.width;
    }

    /**
     * Returns the height of the map.
     *
     * @return the height, in world units
     */
    public float getHeight() {
        return mapBounds.height;
    }

    /**
     * Returns the obstacles of the map.
     *
     * @return the obstacles
     */
    public List<Rectangle> getObstacles() {
        return obstacles;
    }

    /**
     * Returns where the player starts.
     *
     * @return the spawn point
     */
    public Vector2 getSpawnPoint() {
        return spawnPoint;
    }

    /**
     * Returns the center of a zone of the map.
     *
     * @param name name of the zone in the Tiled map
     * @return the center of the zone
     */
    public Vector2 getZoneCenter(String name) {
        MapObject zone = map.getLayers().get("objets").getObjects().get(name);
        Rectangle rectangle = ((RectangleMapObject) zone).getRectangle();
        return new Vector2(rectangle.x + rectangle.width / 2, rectangle.y + rectangle.height / 2);
    }

    /**
     * Returns every entity of the stage.
     *
     * @return the entities
     */
    public List<Entity> getEntities() {
        return entities;
    }

    /**
     * Returns the camps of the stage.
     *
     * @return the camps
     */
    public List<Camp> getCamps() {
        return camps;
    }

    /**
     * Returns the gate of the boss arena.
     *
     * @return the gate
     */
    public BossGate getBossGate() {
        return bossGate;
    }
}