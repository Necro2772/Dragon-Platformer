package io.github.dragonplatformer.Entity.Effect.AttackEffect.Projectile;

import com.badlogic.gdx.graphics.g2d.ParticleEffect;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Fixture;
import com.badlogic.gdx.physics.box2d.World;
import io.github.dragonplatformer.Entity.*;
import io.github.dragonplatformer.Entity.Actor.Actor;
import io.github.dragonplatformer.Entity.Actor.Player.Player;
import io.github.dragonplatformer.Entity.Effect.AttackEffect.StaticAttack.WindCurrent;

public class Tornado extends Projectile {
    final float windForce;
    public Tornado(float windForce, float lifetime, Vector2 position, float width,
                   EffectManager effectManager, AnimationManager animManager, World world) {
        super(0, 0, 1, lifetime, position.x, position.y, width, width * 2.0f,
            effectManager.obtainGlide(), AnimationKey.EFFECT_EMPTY, effectManager, animManager, true, world);
        this.windForce = windForce;
        setPassThroughProjectiles();
        setReflectOnStatic(0.6f);
        enableFriendlyFire();
        setHitTimer(0);
        setSpeed(0);
        setAcceleration(0);
        damping().set(10, 30);
        setAutoMove(false);
        setMovementType(MovementType.IDLE);
        effect.scaleEffect(width / 2);
        setMass(20);
        init();
    }

    @Override
    public void act(float delta) {
        super.act(delta);
        applyWeightedForce(getBody().getWorld().getGravity());
    }

    @Override
    public boolean hit(Fixture contactFixture) {
        if (contactFixture.getUserData() instanceof Projectile || contactFixture.getUserData() instanceof Actor) {
            if (contactFixture.getUserData() instanceof WindBreathProjectile) return false;
            Entity<?> e = (Entity<?>) contactFixture.getUserData();
            float windMult = 1;
            if (e instanceof Projectile) windMult = 5 / ((Projectile) e).mass;
            float horizontalMult = (float) -Math.sin(Math.acos((e.getPosition().x - getPosition().x) / getWidth()));
            if (e.getPosition().x < getPosition().x) horizontalMult *= -1;
            e.applyWeightedForce(
                new Vector2(windForce * windMult * horizontalMult, windForce * 0.25f)
            );
            if (contactFixture.getUserData() instanceof Player) {
                Player p = (Player) contactFixture.getUserData();
                p.stats().setGlideCharge(p.stats().glideChargeMax);
            }
        }
        return false;
    }
}
