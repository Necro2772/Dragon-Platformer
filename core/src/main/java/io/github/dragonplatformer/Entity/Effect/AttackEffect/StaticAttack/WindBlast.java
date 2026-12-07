package io.github.dragonplatformer.Entity.Effect.AttackEffect.StaticAttack;

import com.badlogic.gdx.graphics.g2d.ParticleEffect;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Fixture;
import com.badlogic.gdx.physics.box2d.World;
import io.github.dragonplatformer.Entity.Actor.Actor;
import io.github.dragonplatformer.Entity.AnimationKey;
import io.github.dragonplatformer.Entity.AnimationManager;
import io.github.dragonplatformer.Entity.Effect.AttackEffect.AttackEffect;
import io.github.dragonplatformer.Entity.Effect.AttackEffect.Projectile.Projectile;
import io.github.dragonplatformer.Entity.Effect.AttackEffect.Projectile.WindBreathProjectile;
import io.github.dragonplatformer.Entity.EffectManager;
import io.github.dragonplatformer.Entity.Entity;
import io.github.dragonplatformer.Utils.Utils;

public class WindBlast extends StaticAttack {
    final Vector2 origin;
    final float windForce;
    final ParticleEffect effect;

    public WindBlast(Vector2 position, Vector2 origin, float windForce, float radius,
                     EffectManager effectManager, AnimationManager animManager, World world) {
        super(position.x, position.y, 0, 0, 0.2f, radius * 2, radius * 2, AnimationKey.EFFECT_EMPTY, effectManager, animManager, true, world);
        this.windForce = windForce;
        this.origin = new Vector2(origin);
        effect = effectManager.obtainFlapWind();
        effect.setPosition(getPosition().x, getPosition().y);
        setRotation(new Vector2(position).sub(origin).angleDeg());
        Utils.rotateParticleEffect(effect, getRotation(), radius);
        effect.start();
        init(radius, new Vector2());
    }

    @Override
    public void act(float delta) {
        super.act(delta);
        effect.setPosition(getPosition().x, getPosition().y);
    }

    @Override
    public boolean hit(Fixture contactFixture) {
        if (contactFixture.getUserData() instanceof Projectile || contactFixture.getUserData() instanceof Actor) {
            if (contactFixture.getUserData() instanceof WindBreathProjectile) return false;
            Entity<?> e = (Entity<?>) contactFixture.getUserData();
            if (e instanceof AttackEffect) ((AttackEffect) e).enableFriendlyFire();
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

    @Override
    public void destroy() {
        super.destroy();
        effect.allowCompletion();
    }
}
