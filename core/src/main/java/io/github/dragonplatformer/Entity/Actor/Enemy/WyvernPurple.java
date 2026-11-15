package io.github.dragonplatformer.Entity.Actor.Enemy;

import com.badlogic.gdx.graphics.g2d.ParticleEffect;
import com.badlogic.gdx.physics.box2d.World;
import io.github.dragonplatformer.Entity.*;
import io.github.dragonplatformer.Entity.Effect.AttackEffect.Projectile.PredictiveFireball;
import io.github.dragonplatformer.Screen.GameScreen;

public class WyvernPurple extends Wyvern {
    public WyvernPurple(float x, float y, World world, GameScreen screen, EffectManager effectManager, AnimationManager animManager) {
        super(x, y, world, screen, effectManager, animManager, AnimationKey.ENEMY_WYVERN_PURPLE);
        stats().setMaxHealth(4);
        stats().setAttackCD(4.5f);
    }

    @Override
    public ParticleEffect getProjectileChargeEffect() {
        return effectManager.obtainChargeFirePurple();
    }

    @Override
    public void attack() {
        // Predictive, purple
        new PredictiveFireball(
            1, 5, 1, getBody().getPosition().x,
            getBody().getPosition().y + getWidth() / 2f, 2f,
            stats().getPlayerPos(), stats().getPlayerVel(),
            effectManager, animManager, false, getBody().getWorld()
        );
    }
}
