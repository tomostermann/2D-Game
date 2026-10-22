package com.hallowedblades.world;

import com.hallowedblades.entities.player.PlayerClass;

import java.util.ArrayList;
import java.util.List;

/**
 * Summary of a finished run, given to the end screen.
 *
 * @param victory       true if the last boss was killed, false if the player died
 * @param playerClass   class played
 * @param time          play time as "mm:ss"
 * @param enemiesKilled number of enemies killed
 * @param bonusNames    names of the bonuses taken, in order
 */
public record RunResult(boolean victory, PlayerClass playerClass, String time, int enemiesKilled,
                        List<String> bonusNames) {

    /**
     * Copies the list so the result can not change afterwards.
     */
    public RunResult {
        bonusNames = List.copyOf(bonusNames);
    }

    /**
     * Returns "VICTOIRE !" or "GAME OVER".
     *
     * @return "VICTOIRE !" or "GAME OVER"
     */
    public String getTitle() {
        return victory ? "VICTOIRE !" : "GAME OVER";
    }

    /**
     * Returns the lines of the summary shown under the title.
     *
     * @return the lines of the summary shown under the title
     */
    public List<String> getSummaryLines() {
        List<String> lines = new ArrayList<>();
        lines.add("Classe : " + playerClass.getDisplayName());
        lines.add("Temps : " + time);
        lines.add("Ennemis tues : " + enemiesKilled);
        lines.add("Bonus : " + (bonusNames.isEmpty() ? "aucun" : String.join(", ", bonusNames)));
        return lines;
    }
}
