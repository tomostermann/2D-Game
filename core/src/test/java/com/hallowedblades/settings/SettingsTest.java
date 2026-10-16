package com.hallowedblades.settings;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SettingsTest {

    private static final float EPSILON = 0.001f;

    private final Settings settings = new Settings();

    @Test
    void defaultVolumes() {
        assertEquals(1f, settings.getMasterVolume(), EPSILON);
        assertEquals(0.7f, settings.getMusicVolume(), EPSILON);
        assertEquals(0.8f, settings.getSoundVolume(), EPSILON);
    }

    @Test
    void volumesStayBetweenZeroAndOne() {
        settings.setMasterVolume(1.5f);
        settings.setMusicVolume(-0.2f);
        settings.setSoundVolume(0.4f);

        assertEquals(1f, settings.getMasterVolume(), EPSILON);
        assertEquals(0f, settings.getMusicVolume(), EPSILON);
        assertEquals(0.4f, settings.getSoundVolume(), EPSILON);
    }

    @Test
    void masterVolumeScalesMusicAndSounds() {
        settings.setMasterVolume(0.5f);
        settings.setMusicVolume(0.8f);
        settings.setSoundVolume(0.6f);

        assertEquals(0.4f, settings.getEffectiveMusicVolume(), EPSILON);
        assertEquals(0.3f, settings.getEffectiveSoundVolume(), EPSILON);
    }

    @Test
    void difficultyCanBeChanged() {
        settings.setDifficulty(Difficulty.HARD);

        assertEquals(Difficulty.HARD, settings.getDifficulty());
    }
}
