package io.github.dragonplatformer.Entity.Effect.AttackEffect.StaticAttack;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Body;
import com.badlogic.gdx.physics.box2d.Fixture;
import io.github.dragonplatformer.Entity.Actor.Actor;
import io.github.dragonplatformer.Entity.AnimationKey;
import io.github.dragonplatformer.Entity.AnimationManager;
import io.github.dragonplatformer.Entity.Effect.AttackEffect.AttackEffect;
import io.github.dragonplatformer.Entity.Effect.AttackEffect.Projectile.Projectile;
import io.github.dragonplatformer.Entity.Effect.AttackEffect.Projectile.WindBreathProjectile;
import io.github.dragonplatformer.Entity.EffectManager;
import io.github.dragonplatformer.Entity.Entity;

public class WingFlap extends StaticAttack {
    final float windForce;

    public WingFlap(Vector2 offset, float windForce, float radius,
                    EffectManager effectManager, AnimationManager animManager, Body body) {
        super(0, 0, 0.2f, radius * 2, radius * 2, AnimationKey.EFFECT_EMPTY, effectManager, animManager, body);
        this.windForce = windForce;
        setStunOnHit(false);
        setHitStun(0);
        enableFriendlyFire();
        init(radius, offset);
        setEffect(effectManager.obtainFlapWind());
        scaleEffect(radius);
        setRotation(offset.angleDeg());
    }

    @Override
    public boolean hit(Fixture contactFixture) {
        if (contactFixture.getUserData() instanceof Projectile || contactFixture.getUserData() instanceof Actor) {
            if (contactFixture.getUserData() instanceof WindBreathProjectile) return false;
            Entity<?> e = (Entity<?>) contactFixture.getUserData();
            if (e instanceof AttackEffect && !((AttackEffect) e).isPlayer) ((AttackEffect) e).enableFriendlyFire();
            float windMult = 1;
            if (e instanceof Projectile) windMult = 3 / ((Projectile) e).mass;
            e.applyTimedImpulse(
                new Vector2(windForce * windMult, 0).setAngleDeg(getRotation())
                    .mulAdd(e.getBody().getLinearVelocity(), -0.5f),
                0.1f
            );
            hitEffect.hit();
        }
        return false;
    }
}
