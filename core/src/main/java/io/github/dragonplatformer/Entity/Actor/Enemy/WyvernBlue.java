package io.github.dragonplatformer.Entity.Actor.Enemy;

import com.badlogic.gdx.graphics.g2d.ParticleEffect;
import com.badlogic.gdx.physics.box2d.World;
import io.github.dragonplatformer.Entity.*;
import io.github.dragonplatformer.Entity.Effect.AttackEffect.Projectile.AcceleratingFireball;
import io.github.dragonplatformer.GameScreen.GameScreen;

public class WyvernBlue extends Wyvern {
    public WyvernBlue(float x, float y, World world, GameScreen screen, EffectManager effectManager, AnimationManager animManager) {
        super(x, y, world, screen, effectManager, animManager, AnimationKey.ENEMY_WYVERN_BLUE);
        stats().setMaxHealth(3);
        stats().setAttackCD(2.5f);
    }

    @Override
    public ParticleEffect getProjectileChargeEffect() {
        return effectManager.obtainChargeFireBlue();
    }

    @Override
    public void attack() {
        // Accelerating, blue
        new AcceleratingFireball(
            1, 5, 1, getBody().getPosition().x,
            getBody().getPosition().y + getWidth() / 2f, 0.8f,
            stats().getPlayerPos(), stats().getPlayerVel(),
            effectManager, animManager, false, getBody().getWorld()
        );
    }
}
