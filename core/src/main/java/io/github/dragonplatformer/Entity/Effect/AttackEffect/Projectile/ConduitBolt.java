package io.github.dragonplatformer.Entity.Effect.AttackEffect.Projectile;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.World;
import io.github.dragonplatformer.Entity.AnimationKey;
import io.github.dragonplatformer.Entity.AnimationManager;
import io.github.dragonplatformer.Entity.EffectManager;
import io.github.dragonplatformer.Entity.MovementType;

public class ConduitBolt extends Projectile {
    public ConduitBolt(float damage, float knockback, float health, Vector2 position, float radius, Vector2 targetPos,
                       EffectManager effectManager, AnimationManager animManager, World world) {
        super(damage, knockback, health, 1f, position.x, position.y, radius,
            effectManager.obtainLightningBreath(), AnimationKey.EFFECT_EMPTY, effectManager, animManager, true, world);
        setTargetPos(new Vector2(targetPos));
        setAutoMove(true);
        setMovementType(MovementType.LINE);
        setSpeed(100);
        setAcceleration(50);
        init();
    }

    @Override
    public void act(float delta) {
        super.act(delta);
        if (getTargetPos().dst2(getPosition()) < 4) delayedDestroy();
    }
}
