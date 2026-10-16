package com.hallowedblades.ui;

import com.hallowedblades.entities.Stats;
import com.hallowedblades.entities.player.Player;
import com.hallowedblades.entities.player.PlayerClass;
import com.hallowedblades.entities.player.PlayerFactory;
import com.hallowedblades.skills.Skill;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Text shown for a class on the class choice screen. Nothing is written by hand: a player of
 * that class is created with the {@link PlayerFactory} and its {@link Stats} and skills are read,
 * so the screen always shows the real values.
 */
public final class ClassDescription {

    private ClassDescription() {
    }

    /**
     * Gives the lines shown on the card of a class.
     *
     * @param playerClass class to describe
     * @return one line per stat, then one line per skill
     */
    public static List<String> lines(PlayerClass playerClass) {
        Player player = PlayerFactory.create(playerClass, 0, 0);
        Stats stats = player.getStats();
        List<String> lines = new ArrayList<>();
        lines.add(format("PV : %.0f", stats.getMaxHealth()));
        lines.add(format("Degats : %.0f", stats.getDamage()));
        lines.add(format("Defense : %.0f", stats.getDefense()));
        lines.add(format("Vitesse : %.0f", stats.getMoveSpeed()));
        lines.add(format("Attaques / s : %.1f", stats.getAttackSpeed()));
        lines.add(skillLine("A", player.getPrimarySkill()));
        lines.add(skillLine("E", player.getSecondarySkill()));
        return lines;
    }

    private static String skillLine(String key, Skill skill) {
        return key + " : " + (skill == null ? "-" : skill.getName());
    }

    private static String format(String pattern, float value) {
        return String.format(Locale.ROOT, pattern, value);
    }
}
