package io.github.dragonplatformer.Entity.Actor.Enemy;

import com.badlogic.gdx.graphics.g2d.ParticleEffect;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.World;
import io.github.dragonplatformer.Entity.AnimationKey;
import io.github.dragonplatformer.Entity.AnimationManager;
import io.github.dragonplatformer.Entity.Effect.AttackEffect.Projectile.Fireball;
import io.github.dragonplatformer.Entity.EffectManager;
import io.github.dragonplatformer.GameScreen.GameScreen;

public class WyvernOrange extends Wyvern {
    public WyvernOrange(float x, float y, World world, GameScreen screen, EffectManager effectManager, AnimationManager animManager) {
        super(x, y, world, screen, effectManager, animManager, AnimationKey.ENEMY_WYVERN);
        stats().setMaxHealth(2);
        stats().setAttackCD(2f);
    }

    @Override
    public ParticleEffect getProjectileChargeEffect() {
        return effectManager.obtainChargeFire();
    }

    @Override
    public void attack() {
        // Linear, orange
        new Fireball(
            1, 5, 1, getBody().getPosition().x,
            getBody().getPosition().y + getWidth() / 2f, 0.8f,
            new Vector2(stats().getPlayerPos()).sub(getPosition()).angleDeg(),
            effectManager, animManager, false, getBody().getWorld()
        );
    }
}
