package com.hallowedblades.entities;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.hallowedblades.world.GameWorld;

/**
 * Base class of every object that lives in the game world (characters, projectiles...).
 *
 * <p>Conventions shared by the whole project:</p>
 * <ul>
 *     <li>{@link #position} is the <b>center</b> of the entity, in world units (see
 *     {@link com.hallowedblades.engine.GameConfig}).</li>
 *     <li>An entity only holds logic. Drawing is done by classes outside the entities package,
 *     so every entity can be tested without a window.</li>
 *     <li>An entity is never removed directly from a list: call {@link #markForRemoval()} and the
 *     world removes it at the end of the frame.</li>
 * </ul>
 */
public abstract class Entity {

    /** Center of the entity, in world units. */
    protected final Vector2 position;
    /** Width of the hitbox, in world units. */
    protected final float width;
    /** Height of the hitbox, in world units. */
    protected final float height;
    /** World the entity belongs to, set by {@link GameWorld#addEntity(Entity)}. May be null in tests. */
    protected GameWorld world;

    private boolean removed;

    /**
     * Creates an entity.
     *
     * @param x      x coordinate of the center
     * @param y      y coordinate of the center
     * @param width  hitbox width
     * @param height hitbox height
     */
    protected Entity(float x, float y, float width, float height) {
        this.position = new Vector2(x, y);
        this.width = width;
        this.height = height;
    }

    /**
     * Updates the entity logic. Called once per frame by the world.
     *
     * @param delta time since the last frame, in seconds
     */
    public abstract void update(float delta);

    /**
     * Returns the center of the entity. The returned vector is the internal one: modify it to move
     * the entity, copy it ({@code cpy()}) to keep a value.
     *
     * @return the center position
     */
    public Vector2 getPosition() {
        return position;
    }

    /** @return the hitbox width */
    public float getWidth() {
        return width;
    }

    /** @return the hitbox height */
    public float getHeight() {
        return height;
    }

    /**
     * Returns a new rectangle matching the current hitbox.
     *
     * @return the hitbox in world coordinates
     */
    public Rectangle getBounds() {
        return getBoundsAt(position.x, position.y);
    }

    /**
     * Returns the hitbox the entity would have if its center was at the given position.
     * Useful to test a move against the map before applying it.
     *
     * @param centerX x coordinate of the tested center
     * @param centerY y coordinate of the tested center
     * @return the hitbox at that position
     */
    public Rectangle getBoundsAt(float centerX, float centerY) {
        return new Rectangle(centerX - width / 2f, centerY - height / 2f, width, height);
    }

    /** @return the world this entity belongs to, or null if it was not added to one */
    public GameWorld getWorld() {
        return world;
    }

    /**
     * Sets the world of this entity. Called by {@link GameWorld#addEntity(Entity)}.
     *
     * @param world the world
     */
    public void setWorld(GameWorld world) {
        this.world = world;
    }

    /** @return true if the entity must be removed from the world at the end of the frame */
    public boolean isRemoved() {
        return removed;
    }

    /** Asks the world to remove this entity at the end of the frame. */
    public void markForRemoval() {
        removed = true;
    }
}
