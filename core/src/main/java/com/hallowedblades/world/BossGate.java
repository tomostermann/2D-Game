package com.hallowedblades.world;

import com.badlogic.gdx.math.Rectangle;
import com.hallowedblades.events.CampClearedEvent;
import com.hallowedblades.events.EventBus;

/**
 * Gate in front of the boss arena. It blocks the way until every camp is cleared (it listens to
 * {@link CampClearedEvent}).
 */
public class BossGate {
    private Rectangle bounds;
    private boolean open = false;
    
    /**
     * Creates a closed gate.
     *
     * @param bounds   area of the gate
     * @param eventBus bus to listen to
     */
    public BossGate(Rectangle bounds, EventBus eventBus) {
        this.bounds = bounds;
        eventBus.subscribe(CampClearedEvent.class, event -> onCampCleared(event));
    }
    private void onCampCleared(CampClearedEvent event) {
        if (event.allCampsCleared()) {
            open = true;
        }
    }

    /**
     * Tells if the gate stops a hitbox.
     *
     * @param other hitbox to test
     * @return true if the gate is closed and touches it
     */
    public boolean blocks(Rectangle other) {
        return !open && bounds.overlaps(other);
    }

    /**
     * Tells if the gate is open.
     *
     * @return true once all the camps are cleared
     */
    public boolean isOpen() {
        return open;
    }

    /**
     * Returns the area of the gate.
     *
     * @return the area
     */
    public Rectangle getBounds() {
        return bounds;
    }
}