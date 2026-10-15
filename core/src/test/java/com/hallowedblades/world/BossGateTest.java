package com.hallowedblades.world;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import com.badlogic.gdx.math.Rectangle;
import com.hallowedblades.events.CampClearedEvent;
import com.hallowedblades.events.EventBus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class BossGateTest {
    private EventBus eventBus;
    
    private BossGate gate;
    
    private Rectangle player;

    @BeforeEach
    void setUp() {
        eventBus = new EventBus();
        gate = new BossGate(new Rectangle(100, 100, 32, 64), eventBus);
        player = new Rectangle(110, 120, 14, 14);
    }

    @Test
    void gateIsClosedAtStart() {
        assertFalse(gate.isOpen());
        assertTrue(gate.blocks(player));
    }

    @Test
    void gateStaysClosedBeforeLastCamp() {
        eventBus.publish(new CampClearedEvent(1, 3));
        eventBus.publish(new CampClearedEvent(2, 3));
        assertFalse(gate.isOpen());
        assertTrue(gate.blocks(player));
    }

    @Test
    void gateOpensAfterLastCamp() {
        eventBus.publish(new CampClearedEvent(1, 3));
        eventBus.publish(new CampClearedEvent(2, 3));
        eventBus.publish(new CampClearedEvent(3, 3));
        assertTrue(gate.isOpen());
        assertFalse(gate.blocks(player));
    }
}