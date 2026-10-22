package com.hallowedblades.debug;

import com.badlogic.gdx.math.Circle;
import com.badlogic.gdx.math.Intersector;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.hallowedblades.entities.Entity;
import com.hallowedblades.entities.GameCharacter;
import com.hallowedblades.entities.Team;
import com.hallowedblades.entities.player.Player;
import com.hallowedblades.events.EventBus;
import com.hallowedblades.world.GameWorld;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Minimal world without map: an empty rectangle and a list of entities. Used in tests and to try
 * the player or the enemies before the real stage exists.
 */
public class DummyWorld implements GameWorld {

    private final EventBus eventBus;
    private final Rectangle limits;
    private final List<Entity> entities = new ArrayList<>();
    private final List<Entity> pending = new ArrayList<>();
    private Player player;

    /**
     * Creates an empty world.
     *
     * @param eventBus event bus to use
     * @param limits   area the characters cannot leave
     */
    public DummyWorld(EventBus eventBus, Rectangle limits) {
        this.eventBus = eventBus;
        this.limits = new Rectangle(limits);
    }

    /**
     * Sets the player and adds it to the world.
     *
     * @param player the player
     */
    public void setPlayer(Player player) {
        this.player = player;
        addEntity(player);
    }

    /**
     * Updates every entity, then adds the new ones and removes the removed ones.
     *
     * @param delta time since the last frame, in seconds
     */
    public void update(float delta) {
        flushPending();
        for (Entity entity : entities) {
            if (!entity.isRemoved()) {
                entity.update(delta);
            }
        }
        entities.removeIf(Entity::isRemoved);
        flushPending();
    }

    /**
     * Returns the entities of the world, read only.
     *
     * @return the entities of the world, read only
     */
    public List<Entity> getEntities() {
        return Collections.unmodifiableList(entities);
    }

    @Override
    public Player getPlayer() {
        return player;
    }

    @Override
    public void addEntity(Entity entity) {
        entity.setWorld(this);
        pending.add(entity);
    }

    @Override
    public List<GameCharacter> findTargetsInArea(Rectangle area, Team targetTeam) {
        List<GameCharacter> result = new ArrayList<>();
        for (GameCharacter character : livingCharacters(targetTeam)) {
            if (character.getBounds().overlaps(area)) {
                result.add(character);
            }
        }
        return result;
    }

    @Override
    public List<GameCharacter> findTargetsInRadius(Vector2 center, float radius, Team targetTeam) {
        Circle circle = new Circle(center, radius);
        List<GameCharacter> result = new ArrayList<>();
        for (GameCharacter character : livingCharacters(targetTeam)) {
            if (Intersector.overlaps(circle, character.getBounds())) {
                result.add(character);
            }
        }
        return result;
    }

    @Override
    public boolean collidesWithMap(Rectangle bounds) {
        return !limits.contains(bounds);
    }

    @Override
    public EventBus getEventBus() {
        return eventBus;
    }

    private List<GameCharacter> livingCharacters(Team team) {
        List<GameCharacter> result = new ArrayList<>();
        for (Entity entity : entities) {
            if (entity instanceof GameCharacter character
                && character.getTeam() == team && !character.isDead() && !character.isRemoved()) {
                result.add(character);
            }
        }
        for (Entity entity : pending) {
            if (entity instanceof GameCharacter character
                && character.getTeam() == team && !character.isDead() && !character.isRemoved()) {
                result.add(character);
            }
        }
        return result;
    }

    private void flushPending() {
        entities.addAll(pending);
        pending.clear();
    }
}
