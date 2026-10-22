package com.hallowedblades.engine;

import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.hallowedblades.entities.Direction;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Reads the atlas file without a window (no texture is created) and checks that every region
 * the game asks for exists.
 */
class GameAssetsTest {

    private static final File ASSETS = new File("../assets");

    private Map<String, Integer> frameCounts() {
        FileHandle atlasFile = new FileHandle(new File(ASSETS, GameAssets.CHARACTERS_ATLAS));
        TextureAtlas.TextureAtlasData data =
            new TextureAtlas.TextureAtlasData(atlasFile, atlasFile.parent(), false);
        Map<String, Integer> counts = new HashMap<>();
        for (TextureAtlas.TextureAtlasData.Region region : data.getRegions()) {
            counts.merge(region.name, 1, Integer::sum);
        }
        return counts;
    }

    @Test
    void everyCharacterHasItsAnimationsInEveryDirection() {
        Map<String, Integer> counts = frameCounts();
        for (String character : new String[]{"warrior", "assassin", "skeleton"}) {
            for (Direction direction : Direction.values()) {
                assertEquals(4, counts.get(GameAssets.regionName(character, "walk", direction)));
                assertEquals(1, counts.get(GameAssets.regionName(character, "idle", direction)));
                assertEquals(1, counts.get(GameAssets.regionName(character, "attack", direction)));
            }
            assertEquals(1, counts.get(GameAssets.regionName(character, "dead", null)));
        }
        for (String monster : new String[]{"ghost", "wolf", "pumpkin", "giantspider", "smallspider"}) {
            for (Direction direction : Direction.values()) {
                assertEquals(4, counts.get(GameAssets.regionName(monster, "walk", direction)));
                assertEquals(1, counts.get(GameAssets.regionName(monster, "idle", direction)));
            }
        }
        assertEquals(5, counts.get(GameAssets.regionName("pumpkinboss", "idle", null)));
    }

    @Test
    void everySkillEffectIsInTheAtlas() {
        Map<String, Integer> counts = frameCounts();
        assertEquals(2, counts.get("shuriken-fly"));
        assertEquals(2, counts.get("circleshuriken-fly"));
        assertEquals(4, counts.get("ghostbolt-fly"));
        assertEquals(7, counts.get("whirlwind-spin"));
        assertEquals(5, counts.get("charge-aura"));
        assertEquals(5, counts.get("slash-hit"));
    }

    @Test
    void atlasImageExists() {
        assertTrue(new File(ASSETS, "sprites/characters.png").isFile());
    }

    @Test
    void tilesetsExist() {
        for (String name : new String[]{"floor", "floor-detail", "nature", "element", "village-abandoned"}) {
            assertTrue(new File(ASSETS, GameAssets.TILESETS_FOLDER + name + ".png").isFile(), name);
            assertTrue(new File(ASSETS, GameAssets.TILESETS_FOLDER + name + ".tsx").isFile(), name);
        }
    }

    @Test
    void regionNamesFollowTheConvention() {
        assertEquals("warrior-walk-down", GameAssets.regionName("warrior", "walk", Direction.DOWN));
        assertEquals("skeleton-dead", GameAssets.regionName("skeleton", "dead", null));
    }
}
