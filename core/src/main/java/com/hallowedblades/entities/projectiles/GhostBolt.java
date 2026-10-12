package com.hallowedblades.entities.projectiles;
import com.badlogic.gdx.math.Vector2;
import com.hallowedblades.entities.GameCharacter;

public class GhostBolt extends Projectile {

    public GhostBolt(float x, float y, GameCharacter owner, Vector2 velocity, float damage) {
        super(x, y, 6f, 6f, owner, velocity, damage);
    }

    @Override
    protected void onHit(GameCharacter target) {
        owner.dealDamage(target, damage);
        markForRemoval();}
}