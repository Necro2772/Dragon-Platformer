package io.github.dragonplatformer.Entity.Effect.AttackEffect.Projectile;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Fixture;
import com.badlogic.gdx.physics.box2d.World;
import io.github.dragonplatformer.Entity.*;
import io.github.dragonplatformer.Entity.Effect.AttackEffect.StaticAttack.WindCurrent;

public class WindBreathProjectile extends Projectile {
    private final float windCurrentInterval = 0.05f;
    private float windCurrentTimer = windCurrentInterval;
    private WindCurrent windCurrent;
    private final float effectDuration;
    private final float windForce;

    public WindBreathProjectile(float damage, float knockback, float windForce, float lifetime, float effectDuration,
                                float radius, Vector2 startPos, Vector2 targetPos, EffectManager effectManager,
                                AnimationManager animManager, World world) {
        super(damage, knockback, 1, lifetime, startPos.x, startPos.y, radius,
            effectManager.obtainWindVortex(), AnimationKey.EFFECT_EMPTY, effectManager, animManager, true, world);
        this.effectDuration = effectDuration;
        this.windForce = windForce;
        setPassThroughProjectiles();
        setPassThroughEnemies();
        setTargetPos(new Vector2(targetPos));
        setAutoMove(true);
        setMovementType(MovementType.LINE);
        setSpeed(36);
        setAcceleration(100);
        init();
    }

    @Override
    public void act(float delta) {
        if (enabled) {
            windCurrentTimer -= delta;
            if (windCurrentTimer <= 0) {
                windCurrentTimer = windCurrentInterval;
                if (windCurrent == null) {
                    windCurrent = new WindCurrent(
                        getPosition(), windForce, effectDuration, 2f,
                        getBody().getLinearVelocity().angleDeg(), effectManager, animManager, getBody().getWorld()
                    );
                } else {
                    windCurrent.addChain(getPosition());
                }
            }
        }
        super.act(delta);
    }

    @Override
    public boolean hit(Fixture contactFixture) {
        if (contactFixture.getUserData() instanceof Entity) {
            return false;
        }
        boolean result = super.hit(contactFixture);
        if (result) {

        }
        return result;
    }
}
