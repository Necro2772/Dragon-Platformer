package io.github.dragonplatformer.Entity.Effect.AttackEffect.StaticAttack;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Fixture;
import com.badlogic.gdx.physics.box2d.World;
import io.github.dragonplatformer.Entity.*;
import io.github.dragonplatformer.Entity.Actor.Actor;
import io.github.dragonplatformer.Entity.Effect.AttackEffect.Projectile.Projectile;
import io.github.dragonplatformer.Entity.Effect.AttackEffect.Projectile.WindBreathProjectile;

public class WindBlast extends Projectile {
    final Vector2 origin;
    final float windForce;

    public WindBlast(Vector2 position, Vector2 origin, float windForce, float radius,
                     EffectManager effectManager, AnimationManager animManager, World world) {
        super(position.x, position.y, 0, 0, 1f, 0.4f, radius, effectManager.obtainFlapWind(), AnimationKey.EFFECT_EMPTY, effectManager, animManager, true, world);
        this.windForce = windForce;
        this.origin = new Vector2(origin);
        setStunOnHit(false);
        setHitStun(0);
        setRotation(new Vector2(position).sub(origin).angleDeg());
        scaleEffect(radius);
        setSpeed(24f);
        setTargetPos(new Vector2(1, 0).setAngleDeg(getRotation()).add(getPosition()));
        setMovementType(MovementType.LINE);
        init();
    }

    @Override
    public boolean hit(Fixture contactFixture) {
        if (contactFixture.getUserData() instanceof Projectile || contactFixture.getUserData() instanceof Actor) {
            if (contactFixture.getUserData() instanceof WindBreathProjectile) return false;
            new WindAura(
                getPosition(), 3.0f, 0.4f, windForce, effectManager, animManager, getBody().getWorld()
            );
            hitEffect.hit();
            delayedDestroy();
            return false;
        }
        return false;
    }
}
