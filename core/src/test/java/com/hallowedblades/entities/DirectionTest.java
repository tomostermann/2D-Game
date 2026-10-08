package com.hallowedblades.entities;

import com.badlogic.gdx.math.Vector2;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DirectionTest {

    @Test
    void mainAxesGiveTheirDirection() {
        assertEquals(Direction.RIGHT, Direction.fromVector(new Vector2(1, 0)));
        assertEquals(Direction.LEFT, Direction.fromVector(new Vector2(-1, 0)));
        assertEquals(Direction.UP, Direction.fromVector(new Vector2(0, 1)));
        assertEquals(Direction.DOWN, Direction.fromVector(new Vector2(0, -1)));
    }

    @Test
    void closestAxisWins() {
        assertEquals(Direction.UP, Direction.fromVector(new Vector2(0.3f, 0.9f)));
        assertEquals(Direction.LEFT, Direction.fromVector(new Vector2(-0.9f, -0.3f)));
    }

    @Test
    void zeroVectorFacesDown() {
        assertEquals(Direction.DOWN, Direction.fromVector(new Vector2()));
    }

    @Test
    void atlasNameIsLowerCase() {
        assertEquals("right", Direction.RIGHT.atlasName());
    }
}
