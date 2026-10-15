package com.hallowedblades.entities;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.hallowedblades.world.GameWorld;

public abstract class Entity {
    protected final Vector2 position;
    protected final float width;
    protected final float height;
    protected GameWorld world;
    private boolean removed;

    protected Entity(float x, float y, float width, float height) {
        this.position = new Vector2(x, y);
        this.width = width;
        this.height = height;
    }

    public abstract void update(float delta);

    public Vector2 getPosition() {
        return position;
    }

    public float getWidth() {
        return width;
    }

    public float getHeight() {
        return height;
    }

    public Rectangle getBounds() {
        return getBoundsAt(position.x, position.y);
    }

    public Rectangle getBoundsAt(float centerX, float centerY) {
        return new Rectangle(centerX - width / 2f, centerY - height / 2f, width, height);
    }

    public GameWorld getWorld() {
        return world;
    }

    public void setWorld(GameWorld world) {
        this.world = world;
    }

    public boolean isRemoved() {
        return removed;
    }

    public void markForRemoval() {
        removed = true;
    }
}
