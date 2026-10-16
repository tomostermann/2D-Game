package com.hallowedblades.world;
import com.hallowedblades.entities.enemies.Enemy;
import java.util.ArrayList;
import java.util.List;

public class Camp {
    private String name;
    private List<Enemy> enemies = new ArrayList<>();
    private boolean cleared = false;

    public Camp(String name) {
        this.name = name;}

    public void addEnemy(Enemy enemy) {
        enemies.add(enemy);
    
    
    }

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

    public boolean isCleared() {
        return cleared;
    }

    public String getName() {
        return name;
    }

    public List<Enemy> getEnemies() {
        return enemies;
    }
}