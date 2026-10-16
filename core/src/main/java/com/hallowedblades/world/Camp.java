package com.hallowedblades.world;
import com.hallowedblades.entities.enemies.Enemy;
import java.util.ArrayList;
import java.util.List;

/** Group of enemies in one zone of the map. A cleared camp gives a bonus choice. */
public class Camp {
    private String name;
    private List<Enemy> enemies = new ArrayList<>();
    private boolean cleared = false;

    /**
     * Creates an empty camp.
     *
     * @param name name of the zone in the map
     */
    public Camp(String name) {
        this.name = name;}

    /**
     * Adds an enemy to the camp.
     *
     * @param enemy enemy to add
     */
    public void addEnemy(Enemy enemy) {
        enemies.add(enemy);
    
    
    }

    /**
     * Tells if the camp has just been cleared. Returns true only once.
     *
     * @return true the first time all its enemies are dead or removed
     */
    public boolean justCleared() {
        if (cleared) {
            return false;
        }
        for (Enemy enemy : enemies) {
            if (!enemy.isDead() && !enemy.isRemoved()) {
                return false;
            }
        }
        cleared = true;
        return true;
    }

    /**
     * Tells if the camp was cleared.
     *
     * @return true once cleared
     */
    public boolean isCleared() {
        return cleared;
    }

    /**
     * Returns the name of the camp.
     *
     * @return the name of its zone
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the enemies of the camp.
     *
     * @return the enemies
     */
    public List<Enemy> getEnemies() {
        return enemies;
    }
}