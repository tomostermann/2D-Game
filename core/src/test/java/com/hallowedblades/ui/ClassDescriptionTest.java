package com.hallowedblades.ui;

import com.hallowedblades.entities.player.Assassin;
import com.hallowedblades.entities.player.PlayerClass;
import com.hallowedblades.entities.player.Warrior;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ClassDescriptionTest {

    @Test
    void warriorLinesComeFromItsStatsAndSkills() {
        List<String> lines = ClassDescription.lines(PlayerClass.WARRIOR);

        assertEquals(List.of("PV : 150", "Degats : 12", "Defense : 30", "Vitesse : 70", "Attaques / s : 1.2",
            "A : Charge", "E : Tournoiement"), lines);
    }

    @Test
    void assassinLinesComeFromItsStatsAndSkills() {
        List<String> lines = ClassDescription.lines(PlayerClass.ASSASSIN);

        assertEquals("PV : " + (int) Assassin.BASE_STATS.getMaxHealth(), lines.get(0));
        assertEquals("A : Shurikens", lines.get(5));
        assertEquals("E : Cercle de shurikens", lines.get(6));
    }

    @Test
    void changingTheStatsChangesTheText() {
        assertTrue(ClassDescription.lines(PlayerClass.WARRIOR).get(0)
            .endsWith(String.valueOf((int) Warrior.BASE_STATS.getMaxHealth())));
    }

    @Test
    void classesHaveAFrenchName() {
        assertEquals("Guerrier", PlayerClass.WARRIOR.getDisplayName());
        assertEquals("Assassin", PlayerClass.ASSASSIN.getDisplayName());
    }
}
