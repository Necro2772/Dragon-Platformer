package io.github.dragonplatformer.Entity.Effect.AttackEffect.Projectile;

import com.badlogic.gdx.graphics.g2d.ParticleEffect;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Fixture;
import com.badlogic.gdx.physics.box2d.World;
import io.github.dragonplatformer.Entity.AnimationKey;
import io.github.dragonplatformer.Entity.AnimationManager;
import io.github.dragonplatformer.Entity.EffectManager;
import io.github.dragonplatformer.Entity.MovementType;

public class AcceleratingFireball extends Projectile {
        public AcceleratingFireball(float damage, float knockback, float health, float x, float y, float radius,
                                    Vector2 targetPos, Vector2 targetVel, EffectManager effectManager, AnimationManager animManager,
                                    boolean isPlayer, World world) {
            super(damage, knockback, health, 2.5f, x, y, radius, effectManager.obtainFireBlue(),
                AnimationKey.EFFECT_FIREBALL, effectManager, animManager, isPlayer, world);
            scaleEffect(radius / 0.3f);
            setTargetPos(targetPos);
            setTargetVel(targetVel);
            setAutoMove(true);
            setMovementType(MovementType.APPROACH);
            setSpeed(80, 4);
            setAcceleration(50,  30);
            setPassThroughStatic();
            init();
        }

    @Override
    public void act(float delta) {
        super.act(delta);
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
