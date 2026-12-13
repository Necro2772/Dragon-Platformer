package io.github.dragonplatformer.Entity.Effect.AttackEffect.StaticAttack;

import com.badlogic.gdx.graphics.g2d.ParticleEffect;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Body;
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

public class WindAura extends StaticAttack {
    ParticleEffect effect;
    final float windForce;
    public WindAura(float radius, Vector2 offset, float windForce, EffectManager effectManager, AnimationManager animManager, Body body) {
        super(0, 0, 0.5f, radius * 2, radius * 2, AnimationKey.EFFECT_EMPTY,
            effectManager, animManager, body);
        init(radius, offset);
        this.windForce = windForce;
        effect = effectManager.obtainGlide();
        effect.scaleEffect(radius / 2f);
        effect.setPosition(body.getPosition().x, body.getPosition().y);
        effect.start();
    }

    public WindAura(Vector2 position, float radius, float lifetime, float windForce, EffectManager effectManager, AnimationManager animManager, World world) {
        super(position.x, position.y, 0, 0, lifetime, radius * 2, radius * 2,
            AnimationKey.EFFECT_EMPTY, effectManager, animManager, true, world);
        enableFriendlyFire();
        init(radius, new Vector2());
        this.windForce = windForce;
        effect = effectManager.obtainGlide();
        effect.scaleEffect(radius);
        effect.setPosition(position.x, position.y);
        effect.start();
    }

    @Override
    public void act(float delta) {
        effect.setPosition(getPosition().x, getPosition().y);
        super.act(delta);
    }

    @Override
    public boolean hit(Fixture contactFixture) {
        if (contactFixture.getUserData() instanceof Projectile || contactFixture.getUserData() instanceof Actor) {
            if (contactFixture.getUserData() instanceof WindBreathProjectile) return false;
            Entity<?> e = (Entity<?>) contactFixture.getUserData();
            float windMult = 1;
            if (e instanceof Projectile) windMult = 2 / ((Projectile) e).mass;
            e.applyWeightedImpulse(
                new Vector2(windForce * windMult, 0).setAngleDeg(e.getPosition().sub(getPosition()).angleDeg())
            );
        }
        return false;
    }

    @Override
    public void destroy() {
        effect.allowCompletion();
        super.destroy();

    }
}
