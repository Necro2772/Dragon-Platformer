package io.github.dragonplatformer.Entity.Effect.AttackEffect.Projectile;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.World;
import io.github.dragonplatformer.Entity.AnimationKey;
import io.github.dragonplatformer.Entity.AnimationManager;
import io.github.dragonplatformer.Entity.EffectManager;
import io.github.dragonplatformer.Entity.MovementType;

public class Meteor extends Projectile {
    public Meteor(Vector2 position, Vector2 targetPos, float rotDeg, float damage, float knockback, float health, float lifetime, float radius,
                  EffectManager effectManager, AnimationManager animManager, World world) {
        super(position.x, position.y, damage, knockback, health, lifetime, radius, effectManager.obtainFireballMedium(),
            AnimationKey.EFFECT_EMPTY, effectManager, animManager, true, world);
        setMovementType(MovementType.LINE);
        setTargetPos(new Vector2(targetPos));
        setRotation(rotDeg);
        setSpeed(30, 0);
        setAcceleration(60, 30);
        spawnPos().set(getPosition().add(new Vector2(10, 0).setAngleDeg(rotDeg)));
        init();
        applyWeightedImpulse(new Vector2(1, 0).setAngleDeg(getRotation()).scl(18));
    }
}
