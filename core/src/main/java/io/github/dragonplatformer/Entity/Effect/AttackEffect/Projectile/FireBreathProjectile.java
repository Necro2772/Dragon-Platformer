package io.github.dragonplatformer.Entity.Effect.AttackEffect.Projectile;

import com.badlogic.gdx.graphics.g2d.ParticleEffect;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Fixture;
import com.badlogic.gdx.physics.box2d.World;
import io.github.dragonplatformer.Entity.AnimationKey;
import io.github.dragonplatformer.Entity.AnimationManager;
import io.github.dragonplatformer.Entity.Effect.AttackEffect.MeleeAttack.FireballExplosion;
import io.github.dragonplatformer.Entity.EffectManager;
import io.github.dragonplatformer.Entity.MovementType;

public class FireBreathProjectile extends Projectile {
    float explosionDamage;
    float explosionKnockback;

    public FireBreathProjectile(float damage, float knockback, float health, float lifetime, float x, float y, float diameter,
                                Vector2 targetPos, EffectManager effectManager, AnimationManager animationManager, World world) {
        super(damage, knockback, health, lifetime, x, y, diameter / 2 - 0.2f, effectManager.obtainFirespread(),
            AnimationKey.EFFECT_EMPTY, effectManager, animationManager, true, world);
//        this.explosionDamage = damage;
//        this.explosionKnockback = knockback;
        setTargetPos(new Vector2(targetPos));
        setAutoMove(true);
        setMovementType(MovementType.LINE);
        setSpeed(36);
        setAcceleration(100);
        init();
    }

    @Override
    public boolean hit(Fixture contactFixture) {
        boolean result = super.hit(contactFixture);
        if (result) {
            ParticleEffect destroyEffect = effectManager.obtainFireballHit();
            destroyEffect.setPosition(getPosition().x, getPosition().y);
            destroyEffect.start();
        }
        return result;
    }

    //    @Override
//    public boolean hit(Fixture contactFixture) {
//        new FireballExplosion(getBody().getPosition(), explosionDamage, explosionKnockback,
//            new Vector2(0, 0), effectManager, animManager, getIsPlayer(), getBody().getWorld());
//        return super.hit(contactFixture);
//    }
}
