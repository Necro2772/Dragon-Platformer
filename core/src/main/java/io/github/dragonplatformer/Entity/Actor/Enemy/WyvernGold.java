package io.github.dragonplatformer.Entity.Actor.Enemy;

import com.badlogic.gdx.graphics.g2d.ParticleEffect;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.World;
import io.github.dragonplatformer.Entity.*;
import io.github.dragonplatformer.Entity.Effect.AttackEffect.Projectile.BouncingFireball;
import io.github.dragonplatformer.Screen.GameScreen;

public class WyvernGold extends Wyvern {
    public WyvernGold(float x, float y, World world, GameScreen screen, EffectManager effectManager, AnimationManager animManager) {
        super(x, y, world, screen, effectManager, animManager, AnimationKey.ENEMY_WYVERN_GOLD);
        stats().setAttackMaxCD(1.5f);
    }

    @Override
    public ParticleEffect getProjectileChargeEffect() {
        return effectManager.obtainChargeFireGold();
    }

    @Override
    public void attack() {
        // Reflective, yellow/white
        new BouncingFireball(
            1, 5, 1, getBody().getPosition().x,
            getBody().getPosition().y + getWidth() / 2f, 2,
            stats().getPlayerPos(),
            effectManager, animManager, false, getBody().getWorld()
        );
    }
}
