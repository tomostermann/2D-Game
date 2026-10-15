package com.hallowedblades.world;

import com.badlogic.gdx.math.Rectangle;
import com.hallowedblades.events.CampClearedEvent;
import com.hallowedblades.events.EventBus;

public class BossGate {
    private Rectangle bounds;
    private boolean open = false;
    
    public BossGate(Rectangle bounds, EventBus eventBus) {
        this.bounds = bounds;
        eventBus.subscribe(CampClearedEvent.class, event -> onCampCleared(event));
    }
    private void onCampCleared(CampClearedEvent event) {
        if (event.allCampsCleared()) {
            open = true;
        }
    }

    public boolean blocks(Rectangle other) {
        return !open && bounds.overlaps(other);
    }

    public boolean isOpen() {
        return open;
    }

    public Rectangle getBounds() {
        return bounds;
    }
}