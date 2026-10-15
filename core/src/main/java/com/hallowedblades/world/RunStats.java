package com.hallowedblades.world;

public class RunStats {

    private float playTime = 0f;
    private int enemiesKilled = 0;

    public void addTime(float delta) {
        playTime += delta;
    }

    public void addKill() {
        enemiesKilled++;
    }

    public float getPlayTime() {
        return playTime;
    }

    public int getEnemiesKilled() {
        return enemiesKilled;
    }

    public String getTimeText() {
        int seconds = (int) playTime;
        return String.format("%02d:%02d", seconds / 60, seconds % 60);
    }
}