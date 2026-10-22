package com.hallowedblades.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.hallowedblades.engine.GameAssets;
import com.hallowedblades.entities.Entity;
import com.hallowedblades.entities.GameCharacter;
import com.hallowedblades.entities.boss.Boss;
import com.hallowedblades.entities.boss.PumpkinBoss;
import com.hallowedblades.entities.effects.StatusEffectType;
import com.hallowedblades.entities.player.Player;
import com.hallowedblades.entities.projectiles.CircleShuriken;
import com.hallowedblades.entities.projectiles.Projectile;
import com.hallowedblades.entities.projectiles.Shuriken;
import com.hallowedblades.world.Web;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/**
 * Draws the entities of the stage with their sprites, and the effects of the skills (Charge aura,
 * Whirlwind slash, shurikens). The choice of the sprite is made by {@link SpriteChooser}; entities
 * without sprite (webs) are drawn with shapes.
 */
public class EntityRenderer {

    /** Duration of one animation frame, in seconds. */
    public static final float FRAME_DURATION = 0.15f;

    private static final Color WEB = new Color(0.85f, 0.85f, 0.9f, 0.8f);
    private static final Color WHIRLWIND = new Color(1f, 1f, 1f, 0.85f);
    private static final Color HIT = new Color(1f, 0.35f, 0.35f, 1f);
    /** Time a character stays red after being hit, in seconds. */
    private static final float HIT_FLASH_TIME = 0.12f;
    /** Spin speed of the shurikens, in degrees per second. */
    private static final float SHURIKEN_SPIN = 720f;
    private static final Color NO_SPRITE = new Color(1f, 0.2f, 0.2f, 1f);
    private static final Color PHASE_TWO = new Color(1f, 0.7f, 0.7f, 1f);
    private static final Color CHARGE_WARNING = new Color(1f, 0.35f, 0.35f, 1f);

    private final GameAssets assets;
    private final Map<String, Animation<TextureRegion>> animations = new HashMap<>();
    private Map<Entity, Vector2> lastPositions = new IdentityHashMap<>();
    private Map<Entity, Float> lastHealth = new IdentityHashMap<>();
    private final Map<Entity, Float> hitUntil = new IdentityHashMap<>();
    private boolean wasAttacking;
    private float attackStartedAt;
    private float time;

    /**
     * Creates the Entity renderer.
     *
     * @param assets loaded assets of the game
     */
    public EntityRenderer(GameAssets assets) {
        this.assets = assets;
    }

    /**
     * Draws every entity: webs on the ground, then characters from top to bottom of the screen
     * (the lowest one is in front) with the effects of the player, then projectiles.
     *
     * @param batch      batch used for the sprites
     * @param shapes     renderer used for webs and projectiles
     * @param projection camera matrix
     * @param entities   entities of the stage
     * @param delta      time since the last frame, in seconds
     */
    public void draw(SpriteBatch batch, ShapeRenderer shapes, Matrix4 projection, List<Entity> entities,
                     float delta) {
        time += delta;
        drawWebs(shapes, projection, entities);

        List<Entity> sorted = new ArrayList<>(entities);
        sorted.sort(Comparator.comparingDouble((Entity e) -> e.getPosition().y).reversed());
        List<Entity> withoutSprite = new ArrayList<>();
        Map<Entity, Vector2> positions = new IdentityHashMap<>();
        updateHits(entities);

        batch.setProjectionMatrix(projection);
        batch.begin();
        for (Entity entity : sorted) {
            if (entity instanceof Web || entity instanceof Projectile) {
                continue;
            }
            Vector2 position = entity.getPosition();
            Vector2 last = lastPositions.get(entity);
            Vector2 movement = last == null ? new Vector2() : new Vector2(position).sub(last);
            positions.put(entity, new Vector2(position));

            SpriteChooser.Choice choice = SpriteChooser.choose(entity, movement);
            if (choice == null) {
                withoutSprite.add(entity);
                continue;
            }
            if (entity instanceof Player player) {
                drawPlayer(batch, player, choice);
            } else {
                batch.setColor(tintOf(entity));
                drawFrame(batch, choice, position, 0f);
            }
        }
        batch.setColor(Color.WHITE);
        drawProjectiles(batch, entities, withoutSprite);
        batch.end();
        lastPositions = positions;

        drawShapes(shapes, projection, withoutSprite);
    }

    private void drawWebs(ShapeRenderer shapes, Matrix4 projection, List<Entity> entities) {
        shapes.setProjectionMatrix(projection);
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        shapes.setColor(WEB);
        for (Entity entity : entities) {
            if (entity instanceof Web) {
                Rectangle web = entity.getBounds();
                shapes.rect(web.x, web.y, web.width, web.height);
            }
        }
        shapes.end();
    }

    private void updateHits(List<Entity> entities) {
        Map<Entity, Float> health = new IdentityHashMap<>();
        for (Entity entity : entities) {
            if (entity instanceof GameCharacter character) {
                Float before = lastHealth.get(entity);
                if (before != null && character.getHealth() < before) {
                    hitUntil.put(entity, time + HIT_FLASH_TIME);
                }
                health.put(entity, character.getHealth());
            }
        }
        lastHealth = health;
        hitUntil.keySet().retainAll(health.keySet());
    }

    private void drawSlash(SpriteBatch batch, Player player) {
        SpriteChooser.Choice slash = SpriteChooser.attackSlash(player);
        if (slash == null) {
            wasAttacking = false;
            return;
        }
        if (!wasAttacking) {
            wasAttacking = true;
            attackStartedAt = time;
        }
        Object[] frames = animation(slash).getKeyFrames();
        float frameTime = Player.ATTACK_ANIMATION_TIME / frames.length;
        int index = Math.min(frames.length - 1, (int) ((time - attackStartedAt) / frameTime));
        TextureRegion frame = (TextureRegion) frames[index];
        Rectangle area = player.getAttackArea();
        float width = frame.getRegionWidth() * slash.scale();
        float height = frame.getRegionHeight() * slash.scale();
        float x = area.x + area.width / 2f - width / 2f;
        float y = area.y + area.height / 2f - height / 2f;
        batch.setColor(Color.WHITE);
        batch.draw(frame, x, y, width / 2f, height / 2f, width, height, 1f, 1f,
            SpriteChooser.slashRotation(player.getFacing()));
    }

    private void drawPlayer(SpriteBatch batch, Player player, SpriteChooser.Choice choice) {
        SpriteChooser.Choice under = SpriteChooser.effectUnder(player);
        if (under != null) {
            batch.setColor(Color.WHITE);
            drawFrame(batch, under, player.getPosition(), 0f);
        }
        batch.setColor(tintOf(player));
        drawFrame(batch, choice, player.getPosition(), 0f);
        SpriteChooser.Choice over = SpriteChooser.effectOver(player);
        if (over != null) {
            batch.setColor(WHIRLWIND);
            drawFrame(batch, over, player.getPosition(), 0f);
        }
        drawSlash(batch, player);
    }

    private void drawProjectiles(SpriteBatch batch, List<Entity> entities, List<Entity> withoutSprite) {
        for (Entity entity : entities) {
            if (!(entity instanceof Projectile)) {
                continue;
            }
            SpriteChooser.Choice choice = SpriteChooser.chooseProjectile(entity);
            if (choice == null) {
                withoutSprite.add(entity);
                continue;
            }
            boolean spins = entity instanceof Shuriken || entity instanceof CircleShuriken;
            drawFrame(batch, choice, entity.getPosition(), spins ? time * SHURIKEN_SPIN : 0f);
        }
    }

    private void drawShapes(ShapeRenderer shapes, Matrix4 projection, List<Entity> withoutSprite) {
        if (withoutSprite.isEmpty()) {
            return;
        }
        shapes.setProjectionMatrix(projection);
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        shapes.setColor(NO_SPRITE);
        for (Entity entity : withoutSprite) {
            Rectangle body = entity.getBounds();
            shapes.rect(body.x, body.y, body.width, body.height);
        }
        shapes.end();
    }

    private Color tintOf(Entity entity) {
        Float until = hitUntil.get(entity);
        if (until != null && time < until) {
            return HIT;
        }
        if (entity instanceof Player player && player.hasEffect(StatusEffectType.INVISIBLE)) {
            return new Color(1f, 1f, 1f, 0.35f);
        }
        if (entity instanceof PumpkinBoss pumpkin && pumpkin.isPreparingCharge() && time % 0.2f < 0.1f) {
            return CHARGE_WARNING;
        }
        if (entity instanceof Boss boss && boss.isPhaseTwo()) {
            return PHASE_TWO;
        }
        return Color.WHITE;
    }

    private void drawFrame(SpriteBatch batch, SpriteChooser.Choice choice, Vector2 position, float rotation) {
        TextureRegion frame = animation(choice).getKeyFrame(time);
        float width = frame.getRegionWidth() * choice.scale();
        float height = frame.getRegionHeight() * choice.scale();
        batch.draw(frame, position.x - width / 2f, position.y - height / 2f, width / 2f, height / 2f,
            width, height, 1f, 1f, rotation);
    }

    private Animation<TextureRegion> animation(SpriteChooser.Choice choice) {
        String key = GameAssets.regionName(choice.character(), choice.animation(), choice.direction());
        return animations.computeIfAbsent(key, k -> assets.getAnimation(choice.character(),
            choice.animation(), choice.direction(), FRAME_DURATION));
    }
}
