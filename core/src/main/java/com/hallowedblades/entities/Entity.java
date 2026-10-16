package com.hallowedblades.entities;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.hallowedblades.world.GameWorld;

/**
 * Anything placed in the game world: characters, projectiles, webs. Its position is the center of
 * its hitbox.
 */
public abstract class Entity {
    /** Center of the entity, in world units. */
    protected final Vector2 position;
    /** Width of the hitbox. */
    protected final float width;
    /** Height of the hitbox. */
    protected final float height;
    /** World the entity lives in, null until it is added to one. */
    protected GameWorld world;
    private boolean removed;

    /**
     * Creates an entity.
     *
     * @param x      center x
     * @param y      center y
     * @param width  hitbox width
     * @param height hitbox height
     */
    protected Entity(float x, float y, float width, float height) {
        this.position = new Vector2(x, y);
        this.width = width;
        this.height = height;
    }

    /**
     * Updates the entity, called once per frame.
     *
     * @param delta time since the last frame, in seconds
     */
    public abstract void update(float delta);

    /**
     * Returns the center of the entity.
     *
     * @return the position, in world units
     */
    public Vector2 getPosition() {
        return position;
    }

    /**
     * Returns the hitbox width.
     *
     * @return the width
     */
    public float getWidth() {
        return width;
    }

    /**
     * Returns the hitbox height.
     *
     * @return the height
     */
    public float getHeight() {
        return height;
    }

    /**
     * Returns the hitbox at the current position.
     *
     * @return the hitbox
     */
    public Rectangle getBounds() {
        return getBoundsAt(position.x, position.y);
    }

    /**
     * Returns the hitbox the entity would have at another position, used to test a move before
     * doing it.
     *
     * @param centerX center x to test
     * @param centerY center y to test
     * @return the hitbox at that position
     */
    public Rectangle getBoundsAt(float centerX, float centerY) {
        return new Rectangle(centerX - width / 2f, centerY - height / 2f, width, height);
    }

    /**
     * Returns the world of the entity.
     *
     * @return the world, or null
     */
    public GameWorld getWorld() {
        return world;
    }

    /**
     * Sets the world of the entity. Called when it is added to the world.
     *
     * @param world the world
     */
    public void setWorld(GameWorld world) {
        this.world = world;
    }

    /**
     * Tells if the entity must be removed from the world.
     *
     * @return true once {@link #markForRemoval()} was called
     */
    public boolean isRemoved() {
        return removed;
    }

    /** Asks the world to remove the entity at the end of the frame. */
    public void markForRemoval() {
        removed = true;
    }
}
