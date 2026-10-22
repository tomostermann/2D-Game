package com.hallowedblades.entities.enemies;
import com.badlogic.gdx.math.Vector2;
import com.hallowedblades.world.Web;

/**
 * Powers shared by the giant spider and the Spider boss: drop webs under the player and call small
 * spiders, while the player is seen.
 */
public class SpiderPowers {

    private float webInterval;
    private float spiderInterval;
    private int maxWebs;

    private float webTimer = 0f;
    private float spiderTimer = 0f;
    private int websDropped = 0;

    /**
     * Creates the powers.
     *
     * @param webInterval    time between two webs, in seconds
     * @param spiderInterval time between two small spiders, in seconds
     * @param maxWebs        maximum number of webs dropped
     */
    public SpiderPowers(float webInterval, float spiderInterval, int maxWebs) {
        this.webInterval = webInterval;
        this.spiderInterval = spiderInterval;
        this.maxWebs = maxWebs;
    }

    /**
     * Updates the timers and uses the powers when they are ready.
     *
     * @param owner spider that uses the powers
     * @param delta time since the last frame, in seconds
     */
    public void update(Enemy owner, float delta) {
        if (!owner.canSeeTarget()) {
            return;
        }
        webTimer += delta;
        spiderTimer += delta;

        if (webTimer >= webInterval && websDropped < maxWebs) {
            webTimer = 0f;
            websDropped++;
            Vector2 target = owner.getTarget().getPosition();
            owner.getWorld().addEntity(new Web(target.x, target.y));
        }
        if (spiderTimer >= spiderInterval) {
            spiderTimer = 0f;
            owner.getWorld().addEntity(new SmallSpider(owner.getPosition().x, owner.getPosition().y));
        }
    }

    /**
     * Returns the number of webs dropped.
     *
     * @return the number of webs
     */
    public int getWebsDropped() {
        return websDropped;
    }
}