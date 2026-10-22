package com.hallowedblades.world;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.hallowedblades.entities.Entity;
import com.hallowedblades.entities.GameCharacter;
import com.hallowedblades.entities.Team;
import com.hallowedblades.entities.player.Player;
import com.hallowedblades.events.EventBus;

import java.util.List;

/**
 * What an entity can ask the world it lives in. Implemented by {@code GameStage} in the game and
 * by {@link com.hallowedblades.debug.DummyWorld} in tests.
 *
 * <p>The player, its attacks and its skills only use this interface, so they work without the
 * real map and enemies.</p>
 */
public interface GameWorld {

    /**
     * Returns the player of this stage.
     *
     * @return the player of this stage
     */
    Player getPlayer();

    /**
     * Adds an entity (projectile, summoned spider...) and sets its world. It is updated from the
     * next frame.
     *
     * @param entity entity to add
     */
    void addEntity(Entity entity);

    /**
     * Finds living characters of a team whose hitbox overlaps a rectangle.
     *
     * @param area       zone to test, in world units
     * @param targetTeam team of the characters to find
     * @return the characters found, possibly empty
     */
    List<GameCharacter> findTargetsInArea(Rectangle area, Team targetTeam);

    /**
     * Finds living characters of a team whose hitbox overlaps a circle.
     *
     * @param center     center of the circle
     * @param radius     radius of the circle
     * @param targetTeam team of the characters to find
     * @return the characters found, possibly empty
     */
    List<GameCharacter> findTargetsInRadius(Vector2 center, float radius, Team targetTeam);

    /**
     * Tells if a hitbox overlaps a wall, an obstacle or the edge of the map. Movement code moves
     * on X then on Y and cancels the axis that collides, which lets characters slide along walls.
     *
     * @param bounds hitbox to test
     * @return true if the hitbox cannot be there
     */
    boolean collidesWithMap(Rectangle bounds);

    /**
     * Returns the event bus of the game.
     *
     * @return the event bus of the game
     */
    EventBus getEventBus();
}
