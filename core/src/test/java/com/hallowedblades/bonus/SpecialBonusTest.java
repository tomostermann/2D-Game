package com.hallowedblades.bonus;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import com.hallowedblades.entities.enemies.Enemy;
import com.hallowedblades.entities.enemies.EnemyFactory;
import com.hallowedblades.entities.enemies.EnemyType;
import com.hallowedblades.entities.player.Player;
import com.hallowedblades.entities.player.PlayerClass;
import com.hallowedblades.entities.player.PlayerFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class SpecialBonusTest {
    private Player player;
    private Enemy skeleton;

    @BeforeEach
    void setUp() {
        player = PlayerFactory.create(PlayerClass.WARRIOR, 0, 0);
        skeleton = EnemyFactory.create(EnemyType.SKELETON, 10, 0);
    }

    @Test
    void lifeStealHealsPlayer() {
        player.addBonus(new LifeSteal());
        player.takeDamage(50, null);
        float healthBefore = player.getHealth();

        player.dealDamage(skeleton, 20);

        assertTrue(player.getHealth() > healthBefore);
    }

    @Test
    void executionDoesNothingOnHealthyEnemy() {
        Execution execution = new Execution();
        assertEquals(10f, execution.modifyOutgoingDamage(player, skeleton, 10f), 0.01f);
    }

    @Test
    void executionAddsDamageOnWeakEnemy() {
        Execution execution = new Execution();
        skeleton.takeDamage(36, null);
        assertEquals(15f, execution.modifyOutgoingDamage(player, skeleton, 10f), 0.01f);
    }

    @Test
    void secondChanceSavesPlayerOnce() {
        player.addBonus(new SecondChance());

        player.takeDamage(10000, null);

        assertFalse(player.isDead());
        assertEquals(player.getMaxHealth() * 0.3f, player.getHealth(), 0.01f);
    }

    @Test
    void secondChanceWorksOnlyOnce() {
        player.addBonus(new SecondChance());

        player.takeDamage(10000, null);
        player.takeDamage(10000, null);

        assertTrue(player.isDead());
    }
}