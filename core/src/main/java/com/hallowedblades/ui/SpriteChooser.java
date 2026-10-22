package com.hallowedblades.ui;

import com.badlogic.gdx.math.Vector2;
import com.hallowedblades.ai.AttackState;
import com.hallowedblades.entities.Direction;
import com.hallowedblades.entities.Entity;
import com.hallowedblades.entities.boss.PumpkinBoss;
import com.hallowedblades.entities.boss.SpiderBoss;
import com.hallowedblades.entities.enemies.Enemy;
import com.hallowedblades.entities.enemies.ExplodingPumpkin;
import com.hallowedblades.entities.enemies.Ghost;
import com.hallowedblades.entities.enemies.GiantSpider;
import com.hallowedblades.entities.enemies.Skeleton;
import com.hallowedblades.entities.enemies.SmallSpider;
import com.hallowedblades.entities.enemies.Wolf;
import com.hallowedblades.entities.effects.StatusEffectType;
import com.hallowedblades.entities.player.Player;
import com.hallowedblades.entities.projectiles.CircleShuriken;
import com.hallowedblades.entities.projectiles.GhostBolt;
import com.hallowedblades.entities.projectiles.Shuriken;
import com.hallowedblades.skills.Skill;
import com.hallowedblades.skills.WhirlwindSkill;
import java.util.Locale;
import java.util.Set;

/**
 * Chooses which sprite to draw for an entity: the character in the atlas, the animation, the
 * direction and the size. No drawing here, so it can be tested; {@link EntityRenderer} draws.
 */
public final class SpriteChooser {

    /** Below this distance in one frame, the entity is standing still. */
    public static final float MOVE_EPSILON = 0.01f;
    /** Size of the Pumpkin boss sprite (50 pixels in the pack). */
    public static final float PUMPKIN_BOSS_SCALE = 0.7f;
    /** The Spider boss is a giant spider drawn twice as big. */
    public static final float SPIDER_BOSS_SCALE = 2f;
    /** Small spiders are smaller than the others. */
    public static final float SMALL_SPIDER_SCALE = 0.75f;
    /** Width of one frame of the whirlwind effect in the pack, in pixels. */
    public static final float WHIRLWIND_FRAME_SIZE = 54f;
    /** Size of the slash drawn on the basic attack. */
    public static final float SLASH_SCALE = 0.75f;
    /** The ghost bolt is drawn a bit smaller than its 16 pixels. */
    public static final float GHOST_BOLT_SCALE = 0.75f;

    private static final Set<String> WITH_ATTACK = Set.of("warrior", "assassin", "skeleton");

    /**
     * Sprite to draw.
     *
     * @param character name of the character in the atlas, for example {@code skeleton}
     * @param animation {@code idle}, {@code walk} or {@code attack}
     * @param direction facing direction, null for sprites without direction (Pumpkin boss)
     * @param scale     size of the sprite, 1 for 16 x 16 pixels
     */
    public record Choice(String character, String animation, Direction direction, float scale) {
    }

    private SpriteChooser() {
    }

    /**
     * Chooses the sprite of an entity.
     *
     * @param entity   entity to draw
     * @param movement distance moved since the last frame
     * @return the sprite, or null when the entity has no sprite (projectiles, webs...)
     */
    public static Choice choose(Entity entity, Vector2 movement) {
        if (entity instanceof Player player) {
            String name = player.getPlayerClass().name().toLowerCase(Locale.ROOT);
            String animation = player.isAttacking() ? "attack" : player.isMoving() ? "walk" : "idle";
            return new Choice(name, animation, Direction.fromVector(player.getFacing()), 1f);
        }
        if (entity instanceof PumpkinBoss) {
            return new Choice("pumpkinboss", "idle", null, PUMPKIN_BOSS_SCALE);
        }
        if (!(entity instanceof Enemy enemy)) {
            return null;
        }
        String name = characterOf(enemy);
        if (name == null) {
            return null;
        }
        boolean moving = !movement.isZero(MOVE_EPSILON);
        String animation = moving ? "walk" : "idle";
        if (WITH_ATTACK.contains(name) && enemy.getState() instanceof AttackState) {
            animation = "attack";
        }
        return new Choice(name, animation, directionOf(enemy, movement, moving), scaleOf(enemy));
    }

    /**
     * Chooses the sprite of a projectile.
     *
     * @param entity projectile to draw
     * @return the sprite, or null when the projectile has none
     */
    public static Choice chooseProjectile(Entity entity) {
        if (entity instanceof CircleShuriken) {
            return new Choice("circleshuriken", "fly", null, 1f);
        }
        if (entity instanceof Shuriken) {
            return new Choice("shuriken", "fly", null, 1f);
        }
        if (entity instanceof GhostBolt) {
            return new Choice("ghostbolt", "fly", null, GHOST_BOLT_SCALE);
        }
        return null;
    }

    /**
     * Effect drawn under the player: the aura of the Charge while its speed boost lasts.
     *
     * @param player player to draw
     * @return the effect, or null when there is none
     */
    public static Choice effectUnder(Player player) {
        if (player.hasEffect(StatusEffectType.SPEED_BOOST)) {
            return new Choice("charge", "aura", null, 1f);
        }
        return null;
    }

    /**
     * Effect drawn over the player: the circular slash of the Whirlwind while it spins, as big as
     * the area it hits.
     *
     * @param player player to draw
     * @return the effect, or null when there is none
     */
    public static Choice effectOver(Player player) {
        if (isSpinning(player.getPrimarySkill()) || isSpinning(player.getSecondarySkill())) {
            return new Choice("whirlwind", "spin", null, WhirlwindSkill.RADIUS * 2f / WHIRLWIND_FRAME_SIZE);
        }
        return null;
    }

    /**
     * Effect of the basic attack: a slash drawn on the area hit, while the attack plays.
     *
     * @param player player to draw
     * @return the slash, or null when the player is not attacking
     */
    public static Choice attackSlash(Player player) {
        if (player.isAttacking()) {
            return new Choice("slash", "hit", null, SLASH_SCALE);
        }
        return null;
    }

    /**
     * Rotation of the slash so that it faces the same way as the player. The slash of the pack
     * points down.
     *
     * @param facing direction the player looks at
     * @return the rotation, in degrees, counterclockwise
     */
    public static float slashRotation(Vector2 facing) {
        return (facing.angleDeg() + 90f) % 360f;
    }

    private static boolean isSpinning(Skill skill) {
        return skill instanceof WhirlwindSkill whirlwind && whirlwind.isSpinning();
    }

    private static String characterOf(Enemy enemy) {
        if (enemy instanceof SpiderBoss || enemy instanceof GiantSpider) {
            return "giantspider";
        }
        if (enemy instanceof Skeleton) {
            return "skeleton";
        }
        if (enemy instanceof Ghost) {
            return "ghost";
        }
        if (enemy instanceof Wolf) {
            return "wolf";
        }
        if (enemy instanceof ExplodingPumpkin) {
            return "pumpkin";
        }
        if (enemy instanceof SmallSpider) {
            return "smallspider";
        }
        return null;
    }

    private static float scaleOf(Enemy enemy) {
        if (enemy instanceof SpiderBoss) {
            return SPIDER_BOSS_SCALE;
        }
        if (enemy instanceof SmallSpider) {
            return SMALL_SPIDER_SCALE;
        }
        return 1f;
    }

    private static Direction directionOf(Enemy enemy, Vector2 movement, boolean moving) {
        if (moving) {
            return Direction.fromVector(movement);
        }
        if (enemy.canSeeTarget()) {
            Vector2 toTarget = new Vector2(enemy.getTarget().getPosition()).sub(enemy.getPosition());
            return Direction.fromVector(toTarget);
        }
        return Direction.DOWN;
    }
}
