package io.github.dragonplatformer.Entity.Effect.AttackEffect.Projectile;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.World;
import io.github.dragonplatformer.Entity.AnimationKey;
import io.github.dragonplatformer.Entity.AnimationManager;
import io.github.dragonplatformer.Entity.EffectManager;
import io.github.dragonplatformer.Entity.MovementType;

public class OrbitingCrystal extends Projectile {
    public OrbitingCrystal(Vector2 position, Vector2 targetPos, float speed, float rotation, float damage, float knockback, float health, float lifetime,
                           float radius, EffectManager effectManager, AnimationManager animManager, World world) {
        super(position.x, position.y, damage, knockback, health, lifetime, radius, effectManager.obtainIceSpike(),
            AnimationKey.EFFECT_EMPTY, effectManager, animManager, true, world);
        setRotation(rotation);
        setMovementType(MovementType.ORBIT);
        setTargetPos(targetPos);
        setOrbitRadius(2);
        setSpeed(speed);
        setAcceleration(80);
        init();
        applyWeightedImpulse(new Vector2(getSpeed(), 0).setAngleDeg(getRotation()).sub(getBody().getLinearVelocity()));
    }
}
