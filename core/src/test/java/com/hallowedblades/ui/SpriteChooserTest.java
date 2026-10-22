package com.hallowedblades.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.badlogic.gdx.math.Vector2;
import com.hallowedblades.entities.Direction;
import com.hallowedblades.entities.boss.PumpkinBoss;
import com.hallowedblades.entities.boss.SpiderBoss;
import com.hallowedblades.entities.enemies.ExplodingPumpkin;
import com.hallowedblades.entities.enemies.Ghost;
import com.hallowedblades.entities.enemies.GiantSpider;
import com.hallowedblades.entities.enemies.Skeleton;
import com.hallowedblades.entities.enemies.SmallSpider;
import com.hallowedblades.entities.enemies.Wolf;
import com.hallowedblades.entities.effects.StatusEffect;
import com.hallowedblades.entities.effects.StatusEffectType;
import com.hallowedblades.entities.player.Player;
import com.hallowedblades.entities.projectiles.CircleShuriken;
import com.hallowedblades.entities.projectiles.GhostBolt;
import com.hallowedblades.entities.projectiles.Shuriken;
import com.hallowedblades.skills.WhirlwindSkill;
import java.util.HashSet;
import com.hallowedblades.entities.player.PlayerClass;
import com.hallowedblades.entities.player.PlayerFactory;
import com.hallowedblades.world.Web;
import org.junit.jupiter.api.Test;

class SpriteChooserTest {

    private static final Vector2 STILL = new Vector2();

    @Test
    void playerStandingStillIsIdleWithItsClassName() {
        Player player = PlayerFactory.create(PlayerClass.ASSASSIN, 0, 0);

        SpriteChooser.Choice choice = SpriteChooser.choose(player, STILL);

        assertEquals("assassin", choice.character());
        assertEquals("idle", choice.animation());
        assertEquals(Direction.RIGHT, choice.direction());
        assertEquals(1f, choice.scale());
    }

    @Test
    void enemyStandingStillIsIdleAndFacesDown() {
        SpriteChooser.Choice choice = SpriteChooser.choose(new Skeleton(0, 0), STILL);

        assertEquals("skeleton", choice.character());
        assertEquals("idle", choice.animation());
        assertEquals(Direction.DOWN, choice.direction());
    }

    @Test
    void movingEnemyWalksTowardsItsMovement() {
        SpriteChooser.Choice choice = SpriteChooser.choose(new Wolf(0, 0), new Vector2(-1, 0.2f));

        assertEquals("wolf", choice.character());
        assertEquals("walk", choice.animation());
        assertEquals(Direction.LEFT, choice.direction());
    }

    @Test
    void tinyMovementIsStandingStill() {
        SpriteChooser.Choice choice = SpriteChooser.choose(new Ghost(0, 0), new Vector2(0.001f, 0));

        assertEquals("idle", choice.animation());
    }

    @Test
    void eachEnemyHasItsSprite() {
        assertEquals("ghost", SpriteChooser.choose(new Ghost(0, 0), STILL).character());
        assertEquals("pumpkin", SpriteChooser.choose(new ExplodingPumpkin(0, 0), STILL).character());
        assertEquals("giantspider", SpriteChooser.choose(new GiantSpider(0, 0), STILL).character());
        assertEquals("smallspider", SpriteChooser.choose(new SmallSpider(0, 0), STILL).character());
    }

    @Test
    void bossesUseBiggerSprites() {
        SpriteChooser.Choice spider = SpriteChooser.choose(new SpiderBoss(0, 0, 2), STILL);
        SpriteChooser.Choice pumpkin = SpriteChooser.choose(new PumpkinBoss(0, 0), STILL);

        assertEquals("giantspider", spider.character());
        assertEquals(SpriteChooser.SPIDER_BOSS_SCALE, spider.scale());
        assertEquals("pumpkinboss", pumpkin.character());
        assertNull(pumpkin.direction());
        assertEquals(SpriteChooser.PUMPKIN_BOSS_SCALE, pumpkin.scale());
    }

    @Test
    void smallSpiderIsDrawnSmaller() {
        assertEquals(SpriteChooser.SMALL_SPIDER_SCALE,
            SpriteChooser.choose(new SmallSpider(0, 0), STILL).scale());
    }

    @Test
    void entityWithoutSpriteGivesNull() {
        assertNull(SpriteChooser.choose(new Web(0, 0), STILL));
    }

    @Test
    void projectilesHaveTheirSprite() {
        Player owner = PlayerFactory.create(PlayerClass.ASSASSIN, 0, 0);
        Vector2 right = new Vector2(1, 0);

        assertEquals("shuriken", SpriteChooser.chooseProjectile(new Shuriken(0, 0, owner, right, 5f)).character());
        assertEquals("circleshuriken", SpriteChooser.chooseProjectile(
            new CircleShuriken(0, 0, owner, right, 48f, 5f, new HashSet<>(), new HashSet<>())).character());
        assertEquals("ghostbolt", SpriteChooser.chooseProjectile(new GhostBolt(0, 0, owner, right, 5f)).character());
        assertNull(SpriteChooser.chooseProjectile(new Skeleton(0, 0)));
    }

    @Test
    void chargeAuraOnlyDuringTheSpeedBoost() {
        Player warrior = PlayerFactory.create(PlayerClass.WARRIOR, 0, 0);
        assertNull(SpriteChooser.effectUnder(warrior));

        warrior.applyEffect(new StatusEffect(StatusEffectType.SPEED_BOOST, 0.5f, 2f));

        assertEquals("charge", SpriteChooser.effectUnder(warrior).character());
    }

    @Test
    void whirlwindSlashOnlyWhileSpinningAndAsBigAsItsArea() {
        Player warrior = PlayerFactory.create(PlayerClass.WARRIOR, 0, 0);
        assertNull(SpriteChooser.effectOver(warrior));

        warrior.useSecondarySkill();
        SpriteChooser.Choice slash = SpriteChooser.effectOver(warrior);

        assertEquals("whirlwind", slash.character());
        assertEquals(WhirlwindSkill.RADIUS * 2f, slash.scale() * SpriteChooser.WHIRLWIND_FRAME_SIZE, 0.001f);
    }

    @Test
    void assassinHasNoWhirlwind() {
        Player assassin = PlayerFactory.create(PlayerClass.ASSASSIN, 0, 0);

        assertNull(SpriteChooser.effectOver(assassin));
    }

    @Test
    void slashOnlyDuringTheBasicAttack() {
        Player warrior = PlayerFactory.create(PlayerClass.WARRIOR, 0, 0);
        assertNull(SpriteChooser.attackSlash(warrior));

        warrior.attack();

        assertEquals("slash", SpriteChooser.attackSlash(warrior).character());
    }

    @Test
    void slashTurnsWithThePlayer() {
        assertEquals(0f, SpriteChooser.slashRotation(new Vector2(0, -1)), 0.01f);
        assertEquals(90f, SpriteChooser.slashRotation(new Vector2(1, 0)), 0.01f);
        assertEquals(180f, SpriteChooser.slashRotation(new Vector2(0, 1)), 0.01f);
        assertEquals(270f, SpriteChooser.slashRotation(new Vector2(-1, 0)), 0.01f);
    }
}
