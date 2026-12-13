package io.github.dragonplatformer.Entity.Effect.AttackEffect.Projectile;

import com.badlogic.gdx.graphics.g2d.ParticleEffect;
import com.badlogic.gdx.physics.box2d.Fixture;
import com.badlogic.gdx.physics.box2d.World;
import io.github.dragonplatformer.Entity.AnimationKey;
import io.github.dragonplatformer.Entity.AnimationManager;
import io.github.dragonplatformer.Entity.EffectManager;
import io.github.dragonplatformer.Entity.MovementType;

public class Fireball extends Projectile {
    public Fireball(float damage, float knockback, float health, float x, float y, float radius,
                    float rotDeg, EffectManager effectManager, AnimationManager animManager, boolean isPlayer,
                    World world) {
        super(x, y, damage, knockback, health, 1.5f, radius, effectManager.obtainFireball(),
            AnimationKey.EFFECT_FIREBALL, effectManager, animManager, isPlayer, world);
        scaleEffect(radius / 0.3f);
//        setTargetPos(new Vector2(targetPos));
        setRotation(rotDeg);
        setAutoMove(true);
        setMovementType(MovementType.FORWARD);
        setSpeed(30);
        setAcceleration(0);
        init();
    }

    @Override
    public boolean hit(Fixture contactFixture) {
        boolean result = super.hit(contactFixture);
        if (result) {
            ParticleEffect hitEffect = effectManager.obtainFireballHit();
            hitEffect.setPosition(getPosition().x, getPosition().y);
            hitEffect.reset();
        }
        return result;
    }
}
