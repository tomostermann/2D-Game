package com.hallowedblades.world;

import com.hallowedblades.entities.player.PlayerClass;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RunResultTest {

    @Test
    void victoryAndDefeatHaveTheirTitle() {
        assertEquals("VICTOIRE !", new RunResult(true, PlayerClass.WARRIOR, "05:00", 30, List.of()).getTitle());
        assertEquals("GAME OVER", new RunResult(false, PlayerClass.WARRIOR, "05:00", 30, List.of()).getTitle());
    }

    @Test
    void summaryShowsClassTimeKillsAndBonuses() {
        RunResult result = new RunResult(false, PlayerClass.ASSASSIN, "03:12", 24, List.of("Force", "Vol de vie"));

        assertEquals(List.of("Classe : Assassin", "Temps : 03:12", "Ennemis tues : 24",
            "Bonus : Force, Vol de vie"), result.getSummaryLines());
    }

    @Test
    void noBonusIsWrittenAsNone() {
        RunResult result = new RunResult(true, PlayerClass.WARRIOR, "10:00", 50, List.of());

        assertEquals("Bonus : aucun", result.getSummaryLines().get(3));
    }

    @Test
    void resultDoesNotChangeWhenTheListChanges() {
        List<String> bonuses = new ArrayList<>(List.of("Force"));
        RunResult result = new RunResult(true, PlayerClass.WARRIOR, "10:00", 50, bonuses);

        bonuses.add("Armure");

        assertEquals(List.of("Force"), result.bonusNames());
    }
}
