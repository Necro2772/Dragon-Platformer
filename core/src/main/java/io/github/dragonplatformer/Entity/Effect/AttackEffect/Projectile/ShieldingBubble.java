package io.github.dragonplatformer.Entity.Effect.AttackEffect.Projectile;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.World;
import io.github.dragonplatformer.Entity.AnimationKey;
import io.github.dragonplatformer.Entity.AnimationManager;
import io.github.dragonplatformer.Entity.EffectManager;
import io.github.dragonplatformer.Entity.MovementType;

public class ShieldingBubble extends Projectile {
    public ShieldingBubble(Vector2 position, Vector2 targetPos, float damage, float knockback, float health, float lifetime,
                           float radius, EffectManager effectManager, AnimationManager animManager, World world) {
        super(position.x, position.y, damage, knockback, health, lifetime, radius, effectManager.obtainIceSpike(),
            AnimationKey.EFFECT_EMPTY, effectManager, animManager, true, world);
        scaleEffect(radius);
        setTargetPos(targetPos);
        setMovementType(MovementType.APPROACH);
        setSpeed(20);
        setAcceleration(100);
        init();
    }
}
