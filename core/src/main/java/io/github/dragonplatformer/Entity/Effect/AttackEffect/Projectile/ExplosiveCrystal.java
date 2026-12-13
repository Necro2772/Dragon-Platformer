package io.github.dragonplatformer.Entity.Effect.AttackEffect.Projectile;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.World;
import io.github.dragonplatformer.Entity.AnimationKey;
import io.github.dragonplatformer.Entity.AnimationManager;
import io.github.dragonplatformer.Entity.Effect.AttackEffect.StaticAttack.CrystalExplosion;
import io.github.dragonplatformer.Entity.EffectManager;
import io.github.dragonplatformer.Entity.MovementType;

public class ExplosiveCrystal extends Projectile {
    private final float damage;
    public ExplosiveCrystal(Vector2 position, Vector2 targetPos, float damage, float knockback, float health, float lifetime,
                            EffectManager effectManager, AnimationManager animManager, World world) {
        super(position.x, position.y, 0, knockback, health, lifetime, 1.5f, effectManager.obtainIceSpike(), AnimationKey.EFFECT_EMPTY, effectManager, animManager, true, world);
        setAutoMove(true);
        setMovementType(MovementType.LINE);
        setReflectOnStatic();
        setTargetPos(new Vector2(targetPos));
        setSpeed(30, 5);
        setAcceleration(0);
        init();
        this.damage = damage;
        damping().set(30, 30);
    }

    @Override
    public void destroy() {
        new CrystalExplosion(
            getPosition(), damage, getKnockback(), 0.3f, 4f, effectManager, animManager, getBody().getWorld()
        );
        super.destroy();
    }
}
