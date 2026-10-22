package com.hallowedblades.world;

/** Statistics of a run, shown on the end screen: play time and enemies killed. */
public class RunStats {

    private float playTime = 0f;
    private int enemiesKilled = 0;

    /** Creates the statistics of a new run. */
    public RunStats() {
    }

    /**
     * Adds time to the play time.
     *
     * @param delta time to add, in seconds
     */
    public void addTime(float delta) {
        playTime += delta;
    }

    /** Counts one more enemy killed. */
    public void addKill() {
        enemiesKilled++;
    }

    /**
     * Returns the play time.
     *
     * @return the time, in seconds
     */
    public float getPlayTime() {
        return playTime;
    }

    /**
     * Returns the number of enemies killed.
     *
     * @return the number of kills
     */
    public int getEnemiesKilled() {
        return enemiesKilled;
    }

    /**
     * Returns the play time as text.
     *
     * @return the time, for example "03:25"
     */
    public String getTimeText() {
        int seconds = (int) playTime;
        return String.format("%02d:%02d", seconds / 60, seconds % 60);
    }
}