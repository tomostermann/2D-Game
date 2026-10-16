package com.hallowedblades.entities.enemies;
import com.badlogic.gdx.math.Vector2;
import com.hallowedblades.world.Web;

public class SpiderPowers {

    private float webInterval;
    private float spiderInterval;
    private int maxWebs;

    private float webTimer = 0f;
    private float spiderTimer = 0f;
    private int websDropped = 0;

    public SpiderPowers(float webInterval, float spiderInterval, int maxWebs) {
        this.webInterval = webInterval;
        this.spiderInterval = spiderInterval;
        this.maxWebs = maxWebs;
    }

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

    public int getWebsDropped() {
        return websDropped;
    }
}