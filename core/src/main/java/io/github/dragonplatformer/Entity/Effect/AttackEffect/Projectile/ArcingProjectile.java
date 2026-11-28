package io.github.dragonplatformer.Entity.Effect.AttackEffect.Projectile;

import com.badlogic.gdx.graphics.g2d.ParticleEffect;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.World;
import io.github.dragonplatformer.Entity.AnimationKey;
import io.github.dragonplatformer.Entity.AnimationManager;
import io.github.dragonplatformer.Entity.EffectManager;
import io.github.dragonplatformer.Entity.MovementType;

public class ArcingProjectile extends Projectile {
    private static final float START_SPEED = 15;

    public ArcingProjectile(float damage, float knockback, float health, float x, float y, float startAngle,
                            Vector2 targetPos, EffectManager effectManager, AnimationManager animManager, World world) {
        super(damage, knockback, health, 5f, x, y, 1.75f, effectManager.obtainFireGold(),
            AnimationKey.EFFECT_EMPTY, effectManager, animManager, false, world);
        scaleEffect(1.75f / 0.3f);
        Vector2 targetOffset = new Vector2(targetPos).sub(getPosition());
        if (startAngle > 0) {
            targetOffset.rotate90(1);
        } else {
            targetOffset.rotate90(-1);
        }
        targetOffset.setLength2(targetOffset.len2() + 9);
        setTargetPos(getPosition().add(targetOffset));
        setMovementType(MovementType.LINE);

        float startVelY = (float) (Math.abs(Math.sin(Math.toRadians(startAngle)) * START_SPEED)) * 2;
        float travelDst = targetOffset.len();
        float travelTime = travelDst / START_SPEED;
        float acc = startVelY * 1.5f / travelTime;
        setSpeed(200, -startVelY);
        setAcceleration(acc, 0);

        setPassThroughStatic();
        init();
        applyWeightedImpulse(new Vector2(targetPos).sub(getPosition()).setLength(START_SPEED));
    }
}
