package com.hallowedblades.world;

import com.badlogic.gdx.graphics.OrthographicCamera;
import com.hallowedblades.engine.GameConfig;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;

/** Camera that follows the player without showing outside the map. */
public class CameraController{
    private OrthographicCamera camera;
    private float mapWidth;
    private float mapHeight;

    /**
     * Creates the camera.
     *
     * @param mapWidth  width of the map
     * @param mapHeight height of the map
     */
    public CameraController(float mapWidth, float mapHeight){
        this.camera = new OrthographicCamera(GameConfig.VIEWPORT_WIDTH,GameConfig.VIEWPORT_HEIGHT);
        this.mapWidth = mapWidth;
        this.mapHeight = mapHeight;

    }
    /**
     * Returns the camera.
     *
     * @return the camera
     */
    public OrthographicCamera getCamera(){
        return camera;
    }

    /**
     * Centers the camera on a point, kept inside the map.
     *
     * @param target point to follow
     */
    public void follow(Vector2 target){
        float halfWidth = camera.viewportWidth / 2f;
        float halfHeight = camera.viewportHeight / 2f;

        float x = MathUtils.clamp(target.x, halfWidth, mapWidth - halfWidth);
        float y = MathUtils.clamp(target.y, halfHeight, mapHeight - halfHeight);

        camera.position.set(x, y, 0);
        camera.update();

    }

}
