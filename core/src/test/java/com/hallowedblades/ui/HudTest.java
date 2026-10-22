package com.hallowedblades.ui;

import com.hallowedblades.bonus.LifeSteal;
import com.hallowedblades.bonus.RunState;
import com.hallowedblades.bonus.SecondChance;
import com.hallowedblades.entities.player.PlayerClass;
import com.hallowedblades.debug.DummyEnemy;
import com.hallowedblades.entities.player.Assassin;
import com.hallowedblades.entities.player.Player;
import com.hallowedblades.entities.player.Warrior;
import com.hallowedblades.events.BossKilledEvent;
import com.hallowedblades.events.CampClearedEvent;
import com.hallowedblades.events.EventBus;
import com.hallowedblades.input.Gamepad;
import com.hallowedblades.input.GamepadAxis;
import com.hallowedblades.input.GamepadButton;
import com.hallowedblades.input.GamepadController;
import com.hallowedblades.skills.ChargeSkill;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HudTest {

    private static final float EPSILON = 0.001f;

    private EventBus bus;
    private Player warrior;
    private Hud hud;

    @BeforeEach
    void setUp() {
        bus = new EventBus();
        warrior = new Warrior(0, 0);
        hud = new Hud(warrior, bus, 3);
    }

    @Test
    void healthFollowsThePlayer() {
        assertEquals(1f, hud.getHealthRatio(), EPSILON);
        assertEquals("PV 150 / 150", hud.getHealthText());

        warrior.takeDamage(65f, new DummyEnemy(0, 0));

        assertTrue(hud.getHealthRatio() < 1f);
        assertEquals(warrior.getHealth() / warrior.getMaxHealth(), hud.getHealthRatio(), EPSILON);
        assertEquals(String.format("PV %.0f / 150", warrior.getHealth()), hud.getHealthText());
    }

    @Test
    void campsLeftComeFromTheEvents() {
        assertEquals(3, hud.getCampsLeft());
        assertEquals("Camps restants : 3 / 3", hud.getCampsText());

        bus.publish(new CampClearedEvent(1, 3));
        assertEquals(2, hud.getCampsLeft());

        bus.publish(new CampClearedEvent(3, 3));
        assertEquals(0, hud.getCampsLeft());
        assertEquals("Camps restants : 0 / 3", hud.getCampsText());
    }

    @Test
    void skillTextShowsReadyThenTheCooldown() {
        assertEquals("[A] Charge  prete", Hud.skillText("A", warrior.getPrimarySkill()));
        assertEquals(1f, Hud.skillReadyRatio(warrior.getPrimarySkill()), EPSILON);

        warrior.usePrimarySkill();
        assertEquals("[A] Charge  3.0 s", Hud.skillText("A", warrior.getPrimarySkill()));
        assertEquals(0f, Hud.skillReadyRatio(warrior.getPrimarySkill()), EPSILON);

        warrior.update(ChargeSkill.COOLDOWN / 2f);
        assertEquals(0.5f, Hud.skillReadyRatio(warrior.getPrimarySkill()), EPSILON);
    }

    @Test
    void noSkillIsShownAsADash() {
        assertEquals("[E] -", Hud.skillText("E", null));
        assertEquals(1f, Hud.skillReadyRatio(null), EPSILON);
    }

    @Test
    void assassinSkillsAreShown() {
        Player assassin = new Assassin(0, 0);

        assertEquals("[A] Shurikens  prete", Hud.skillText("A", assassin.getPrimarySkill()));
        assertEquals("[E] Cercle de shurikens  prete", Hud.skillText("E", assassin.getSecondarySkill()));
    }

    @Test
    void activeBonusesAreListed() {
        assertTrue(hud.getBonusNames().isEmpty());

        warrior.addBonus(new LifeSteal());

        assertEquals(List.of("Vol de vie"), hud.getBonusNames());
    }

    @Test
    void bossBarIsHiddenUntilTheBossFight() {
        assertFalse(hud.isBossBarVisible());
        assertEquals(0f, hud.getBossHealthRatio(), EPSILON);
    }

    @Test
    void bossBarFollowsTheBossHealth() {
        DummyEnemy boss = new DummyEnemy(0, 0);
        hud.showBoss(boss, "Citrouille geante");

        assertTrue(hud.isBossBarVisible());
        assertEquals(1f, hud.getBossHealthRatio(), EPSILON);

        boss.takeDamage(25f, warrior);
        assertEquals(0.5f, hud.getBossHealthRatio(), EPSILON);
    }

    @Test
    void bossBarDisappearsWhenTheBossDies() {
        DummyEnemy boss = new DummyEnemy(0, 0);
        hud.showBoss(boss, "Citrouille geante");

        boss.takeDamage(1000f, warrior);

        assertFalse(hud.isBossBarVisible());
    }

    @Test
    void bossKilledEventHidesTheBar() {
        hud.showBoss(new DummyEnemy(0, 0), "Citrouille geante");

        bus.publish(new BossKilledEvent(1, false));

        assertFalse(hud.isBossBarVisible());
    }

    @Test
    void noMessageAtStart() {
        hud.update(0.1f);

        assertNull(hud.getMessage());
    }

    @Test
    void secondChanceShowsAMessageWhenItSavesThePlayer() {
        warrior.addBonus(new SecondChance());

        warrior.takeDamage(warrior.getMaxHealth() * 10, null);
        hud.update(0.1f);

        assertFalse(warrior.isDead());
        assertEquals(Hud.SECOND_CHANCE_MESSAGE, hud.getMessage());
        assertEquals(List.of("Seconde chance" + Hud.USED_SUFFIX), hud.getBonusNames());
    }

    @Test
    void messageDisappearsAfterItsTime() {
        hud.showMessage("Hello");

        hud.update(Hud.MESSAGE_TIME + 0.1f);

        assertNull(hud.getMessage());
    }

    @Test
    void secondChanceMessageIsShownOnlyOnce() {
        warrior.addBonus(new SecondChance());
        warrior.takeDamage(warrior.getMaxHealth() * 10, null);
        hud.update(0.1f);
        hud.update(Hud.MESSAGE_TIME + 0.1f);

        hud.update(0.1f);

        assertNull(hud.getMessage());
    }

    @Test
    void secondChanceStillWorksOnTheNextStage() {
        RunState run = new RunState(PlayerClass.WARRIOR);
        run.setPlayer(warrior);
        run.applyBonus(new SecondChance());

        run.nextStage();
        warrior.takeDamage(warrior.getMaxHealth() * 10, null);

        assertFalse(warrior.isDead());
        assertEquals(warrior.getMaxHealth() * SecondChance.HEALTH_RESTORED, warrior.getHealth(), 0.01f);
    }

    @Test
    void keyboardKeysByDefault() {
        assertFalse(hud.isUsingGamepad());
        assertEquals("A", hud.getPrimaryKey());
        assertEquals("E", hud.getSecondaryKey());
    }

    @Test
    void gamepadButtonsWithAGamepad() {
        warrior.setInput(new GamepadController(new Gamepad() {
            @Override
            public boolean isConnected() {
                return true;
            }

            @Override
            public boolean isPressed(GamepadButton button) {
                return false;
            }

            @Override
            public float getAxis(GamepadAxis axis) {
                return 0f;
            }
        }));

        assertTrue(hud.isUsingGamepad());
        assertEquals("LB", hud.getPrimaryKey());
        assertEquals("RB", hud.getSecondaryKey());
    }
}
